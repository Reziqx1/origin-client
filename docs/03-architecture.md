# 03 — Architecture

**Status:** target architecture before fork source audit. Module cuts will be adjusted to the real AntiGem codebase.

## 1. Strategy

Incremental fork of AntiGem v2 under GPLv3 (ADR-001). Keep the working agent runtime, Linux/terminal layer and data plumbing; replace the presentation layer, permissions, app identity and platform integrations. Every milestone keeps `main` buildable.

Product target is vivo/iQOO OriginOS only (ADR-003). A neutral fallback exists in debug builds for emulator/CI tests only. Survival is part of the architecture, not a service afterthought (ADR-009): the UI process is disposable and the engine process owns runs. The exact two-process cut is validated by R-15 before M3 freezes modules.

```
┌──────────────────────────────────────────────────────────┐
│ :app  (UI process)                                       │
│  navigation, Compose screens, DI, deep links              │
├──────────────────────────────────────────────────────────┤
│ :feature:work │ :feature:session │ :feature:review        │
│ :feature:terminal │ :feature:settings │ :feature:live    │
├──────────────────────────────────────────────────────────┤
│ :engine  (dedicated process, FGS host)                   │
│  run supervisor, PTY/agent workers, watchdog,             │
│  persisted event log, live-snapshot publisher            │
├──────────────────────────────────────────────────────────┤
│ :core:designsystem      :core:originos                   │
│  tokens, glass, motion   capability + live-surface bridge │
├──────────────────────────────────────────────────────────┤
│ :agent:runtime  ──  :agent:provider-*                    │
│  run state machine    Claude / Codex / OpenCode / ...    │
├──────────────────────────────────────────────────────────┤
│ :core:data  :core:security  :platform:termux  (fork)     │
│  sessions    keys/approval   Linux env, PTY, files        │
└──────────────────────────────────────────────────────────┘
```

## 2. Modules

| Module | Owns | Notes |
| --- | --- | --- |
| `:app` | Single activity, nav graph, DI, UI process, deep-link routing | No business logic, no active agent run ownership |
| `:engine` | Dedicated process: foreground service host, run supervisor, PTY/agent workers, watchdog, event persistence, live snapshot publisher | Authoritative owner of active runs; survives UI death |
| `:core:designsystem` | Color/type/shape/motion tokens, glass primitives, components, haptics wrapper | No Android UI outside Compose |
| `:core:originos` | Device capability detection, Island/live publisher, background guidance, OS-specific intents | Pure public APIs; graceful fallbacks |
| `:core:data` | Room DB, repositories, files, settings, export/import | Persistent store; `:engine` owns runtime state |
| `:core:security` | Keystore-backed secret store, redaction, approval policy engine | No secret logging |
| `:agent:runtime` | Run state machine, event stream, tool-call model, checkpoint orchestration | Provider-agnostic |
| `:agent:provider-*` | Adapters for Claude Code, Codex, OpenCode, Antigravity, MCP | One module per protocol family |
| `:feature:work` | Projects, session list, new session, active banner | |
| `:feature:session` | Timeline, composer, approval sheet, status header | |
| `:feature:review` | File tree, diff viewer, hunk actions, checkpoint UI | |
| `:feature:terminal` | Terminal tabs, saved commands, job list | Wraps fork's PTY |
| `:feature:live` | Notification publisher, widgets, Quick Settings tile, in-app capsule | Derives from run state |
| `:feature:settings` | Presets, appearance, workflow, providers, data | |
| `:platform:termux` | Linux env bootstrap, shell service, file providers from fork | Audit and slim permissions |

## 3. Single run state

`:engine` owns the authoritative state flow per session. UI and live surfaces observe it; the UI holds only a cache. Every event is persisted before the UI renders it, so a new UI process can replay to the same state.

```
Idle ──start──▶ Running ──needs approval──▶ WaitingApproval
                  │  ▲                          │
                  │  └────── resolved ─────────┘
                  ├──▶ Paused ──resume──▶ Running
                  ├──▶ Completed
                  ├──▶ Failed
                  └──▶ Cancelled
```

Each run exposes:

- `state`: Idle / Running / WaitingApproval / Paused / Completed / Failed / Cancelled
- `phase`: Thinking / Editing / RunningTool / Testing / WaitingInput
- `startedAt`, `elapsed`, `stepCount`, `changedFileCount`
- `pendingApproval` with risk level and safe summary
- `lastError` (local only; never sent to public live surfaces)
- `privacyMode` for what may leave the app in notifications, Island, widgets

Events from providers are normalised in `:agent:runtime`:

```
RunStarted, PlanUpdated, MessageDelta, ToolCallRequested, ToolCallStarted,
ToolCallFinished, ApprovalRequested, ApprovalResolved, DiffUpdated,
CheckpointCreated, RunFinished, RunFailed, RunCancelled
```

The notification/Island/widget publisher maps state to templates in one place. No feature writes notifications directly.

## 4. OriginOS integration facade

```
OriginCapabilities
  ├─ osFamily / osVersion / buildId
  ├─ islandSupport: Unknown | LiveUpdates | AtomicNotifications | None
  ├─ glassTier: High | Balanced | Solid
  └─ backgroundPolicyHints
LiveActivityPublisher
  ├─ publish(runId, LiveSnapshot, PrivacyMode)
  ├─ clear(runId)
  └─ channels: InAppCapsule, OngoingNotification, LiveUpdate, AtomicNotification
GlassRenderer (in :core:designsystem)
HapticsController
WidgetUpdater / QuickTileController
BackgroundGuard (FGS state, battery-optimization status, guidance UI)
```

Rules:

- Capability detection returns `Unknown` until probed at runtime; never assume Island from brand alone.
- Publish chain: Atomic Notification (only if approved/extras accepted) → Android live update (if verified) → standard ongoing notification. In-app capsule always on.
- Atomic Notification extras are built in one serializer with a redaction whitelist and unit tests.
- `com.spacesystem.materialsdk` is not linked. If vivo publishes a third-party SDK later, wrap it behind `GlassRenderer` and keep our renderer as fallback.
- No root, Shizuku, ADB pairing, accessibility or `WRITE_SECURE_SETTINGS` in core.

## 4a. Survival and recovery

Target behavior. Every mechanism needs on-device proof (R-07, R-13, R-14, R-15, R-17).

| Layer | Strategy |
| --- | --- |
| Engine isolation | `:engine` hosts runs, PTY workers and the foreground service. Activity finish, task swipe or UI-process death does not stop an active run. |
| Persistence | Append run events, tool calls, approvals and checkpoints to DB before exposing them. Keep a heartbeat/lease so restart knows the last confirmed step. |
| Foreground service | One FGS in `:engine` with the correct current Android type (`specialUse` until verified otherwise), honest ongoing notification, pause/stop actions, `START_STICKY` and `onTaskRemoved` handling. |
| Wake control | Hold partial wake lock only while actively running or streaming. Release on Pause, WaitingApproval, Done, Failed, Cancelled. |
| Battery exemption | Ask only when the user starts a long/background run, explain why, then open the public system dialog. Never auto-prompt at first launch. |
| OriginOS guidance | "Run protection" card checks notifications, battery setting, auto-start / high background power and lock-in-recents. Deep-link to verified OriginOS pages; fall back to app details. |
| Watchdog and replay | Heartbeat plus stale-lease check on next launch. If the system restarts the service, reconcile from the event log; otherwise mark `Interrupted` and offer Resume / Retry / View log. |
| No silent resume | After force-stop or reboot, ask first. Never auto-rerun a destructive tool. |
| Honest limit | User force-stop, extreme battery saver or OEM policy can still kill. UI never claims immunity. |

## 5. Agent runtime and providers

- Providers implement a small interface: start/continue/stop, stream normalised events, respond to approval, list models.
- Local CLI bridges (Claude Code, Codex, OpenCode, Antigravity) run inside the bundled Linux environment through the fork's PTY/process layer.
- Direct API providers can come later; local CLI first preserves the reference client's power.
- Remote runs use the same event stream over an authenticated transport; UI does not branch on local vs remote.
- Checkpoints snapshot working tree state via git worktree/diff index where available; chat and code restore are separate actions.
- Approval engine classifies actions: read, write inside workspace, shell safe, shell destructive, network, install, outside-workspace. Policy table decides ask/allow/deny. Deny always wins.
- Default policy asks for writes, shell and network. "Full-auto" requires an explicit warning and can be scoped per project.

## 6. Security and privacy

- API keys and tokens in Android Keystore-backed encrypted storage. Never in plain prefs, logs, crash reports or chat exports.
- Logging pipeline redacts known secret patterns and user paths. Diagnostics are opt-in and exportable.
- Live surfaces only receive `LiveSnapshot` with a safe label and counters. No paths, prompts, code, command lines or errors.
- Recents: set `FLAG_SECURE` on secret-entry screens only; offer a setting to hide session previews.
- Network: cleartext forbidden by default; TLS for remote providers; optional user-configured LAN host with explicit warning.
- File access via Storage Access Framework where possible; avoid `MANAGE_EXTERNAL_STORAGE` in core. Workspace roots live under app-scoped or user-granted trees.
- Terminal environment stays inside the bundled Linux prefix; do not request `WRITE_SECURE_SETTINGS`, device admin or accessibility.
- Dependency review and license inventory in CI before beta.
- Threat model required before beta (tokens, prompt injection through repo content, malicious dependencies, exported components, deep links, clipboard, backups).

## 7. Data and persistence

- Room for projects, sessions, messages, events, checkpoints and approvals.
- DataStore for settings and presets.
- Files for diffs, logs and terminal scrollback under app storage with retention limits.
- Export: settings JSON, session transcript Markdown/JSONL, patch file. Import validates schema and never auto-runs scripts.
- Uninstall clears local app data; workspace files in user-granted storage remain.

## 8. Performance budgets

| Metric | Budget on iQOO I2221 |
| --- | --- |
| Cold start to interactive | < 1.5 s |
| Warm resume | < 400 ms |
| Streaming UI | 60 fps sustained at 120 Hz display setting; no dropped frame during token stream |
| Scroll jank | < 1% over 10 s session timeline scroll |
| Idle memory | < 250 MB with env stopped |
| Glass | max 1 active blur layer per screen; auto-downgrade if frame budget exceeded |
| Terminal input latency | < 50 ms local echo |
| Background overhead | No wake lock or heartbeat polling while idle; engine heartbeat only during active runs |

Measure with Macrobenchmark and Perfetto on device before stable.

## 9. Testing and quality gates

- Unit: run state machine, approval policy, Island payload redaction, provider event parsing, settings migration.
- Integration: fake provider drives a full session; notification publisher snapshots; export/import round trip.
- UI: Compose tests for approval, review, settings; screenshot tests across dark/light, compact/comfortable, 100%/200% font, phone/tablet.
- Device: manual OriginOS matrix on iQOO I2221 each milestone; emulator/non-vivo debug fallback test only.
- Survival: 30-minute screen-off run, recents swipe, UI-process kill, engine-process kill, reboot, force-stop, battery saver. Verify correct resume prompt and no duplicate destructive actions.
- Security: checklist per release; dependency and license scan.
- Build gates: detekt/lint clean, tests green, no new dangerous permissions without ADR, APK size tracked.

## 10. Fork integration rules

- Rename package and authorities from `ai.antigem` before any distribution.
- Remove dead features cleanly rather than keeping hidden flags.
- Keep upstream license headers and add `NOTICE` with modifications.
- Track divergence from upstream in `docs/`; do not force-push public `main`.
- First publish alpha only after GPL source and notices are available at the same place as binaries.
