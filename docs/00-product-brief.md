# 00 — Product brief

**Date:** 2026-12-26
**Status:** draft
**Working title:** Origin Client
**Primary target:** vivo / iQOO devices running OriginOS 7 (development device: iQOO I2221, Android 17)

## 1. Source request

From the user's note shown in the screenshot:

> Create a OriginOS Based Client
>
> Reference to such coding agent clients like AntiGem v2 (final version), and other clients. I'd make a client especially for OriginOS, with perfect integration with the OS stock skin and for VIVO/iQOO Devices.
> Will have better customisation, and looks and within a serious workflow on the only particular device brand, will take full advantage of the device and will full OriginOS support, such as Origin Island, and Origin Liquid Glass-style UI.
> Also better strategies to not get killed and a perfect OriginOS(VIVO/iQOO) exclusive.

Clarification captured 2026-12-26: the note was extended with the final line. Survival across OriginOS background killing and vivo/iQOO exclusivity are first-class requirements, not nice-to-haves.

## 2. Problem

Coding agents moved onto phones by wrapping chat UIs and terminals in generic Android shells. On OriginOS this leaves four gaps:

1. **Visual mismatch.** Material 3 components, generic blur and stock icons sit awkwardly beside OriginOS typography, radii, haptics and glass materials.
2. **Workflow mismatch.** A phone is not a desktop. Runs start and stop, approvals arrive while the user is away, and code review happens in short sessions. Most clients hide this behind a chat log and a plain notification.
3. **Platform mismatch.** OriginOS has live status surfaces (Origin Island / atomic notifications), widgets, Quick Settings tiles, multi-window and specific power rules. Generic clients use none of them well, or abuse them.
4. **Fragile runs.** Long agent runs die when the screen goes off, the task is swiped away, memory is tight or the OS freezes the app. A serious mobile client must survive normal OriginOS pressure and recover cleanly when the OS still wins.

## 3. Target user

A developer who uses a vivo/iQOO phone as their primary or secondary machine for real coding work:

- Runs coding agents locally in a Linux environment or remotely on a workstation.
- Wants to check progress, approve tool calls and review diffs in short bursts on the phone.
- Values a calm, precise, "serious tool" feel over playful chat branding.
- Cares how the app looks beside stock OriginOS apps and wants meaningful personalisation.
- Leaves long runs in the background and expects them to still be there when they return.

## 4. Product pillars

### 4.1 Serious workflow

The session is a work unit, not a chat. Each session has a project, branch/worktree, goal, current plan, changed files, command history, approvals, checkpoints and a final result. The user can leave mid-run and return to an accurate state.

### 4.2 OriginOS-native and exclusive

Default theme follows stock OriginOS look: layout rhythm, large titles, tile geometry, glass layers, haptics, motion and typography scale. The app should feel at home on the home screen, in recent apps and in the notification shade. Product decisions target vivo/iQOO OriginOS only; non-vivo builds are for debug and CI tests, not supported releases.

### 4.3 Purposeful customisation

Users can tune material depth, accent, density, motion, haptics, start page and what live surfaces show. Presets first; fine controls second. Every option changes something visible and survives backup/restore.

### 4.4 Full device advantage

Use the hardware and OS where it helps the work:

- Origin Island / atomic notifications for active runs and approvals.
- Home screen widgets for sessions, quick actions and recent projects.
- Quick Settings tile to pause/cancel a run or start a new one.
- Split screen, multi-window and predictive back.
- Haptics for approvals, test results and destructive actions.
- Long-running foreground service that survives OriginOS background restrictions and explains battery use honestly.

### 4.5 Trust and calm

- Keys encrypted at rest; secrets never shown on lock screen, widgets or Island.
- Risk-based approvals: safe reads vs edits vs shell vs network vs install.
- Clear state at all times: running, waiting for approval, stalled, done, failed.
- Notifications are quiet by default and become loud only when a decision is needed.

### 4.6 Stay alive, recover honestly

Long runs survive screen-off, task swipe, memory pressure and recoverable process restarts on OriginOS. The UI is disposable; the engine owns the run. When the OS force-stops or reboots, the app restores state and asks before resuming. It never hides its ongoing notification or fights the user's explicit stop.

## 5. Scope

### In for v1

- Projects and workspaces (local Linux environment and remote host).
- Agent sessions with streaming output, tool calls, approvals and cancel/retry.
- Provider adapters for Claude Code, Codex, OpenCode and Antigravity (at minimum two on launch; see open decisions).
- Integrated terminal.
- Diff review with per-file and per-hunk accept/reject where the underlying agent supports it.
- Checkpoints / rewind.
- Background run with foreground service, persistent status and approval notifications.
- Dedicated engine host separate from the UI process, with persisted run events and recovery.
- OriginOS background survival flow: battery exemption request, OEM settings guidance and diagnostics.
- OriginOS design system and runtime theme.
- Origin Island live status for active runs via public notification channels, with in-app capsule fallback.
- Customisation: light/dark/system, accent, glass depth, density, motion, haptics, Island content level, start page.
- Home screen widgets: Active run, Projects, Quick actions (pick one or two for v1).
- Quick Settings tile for run control.

### Out for v1

- Voice assistant / Jarvis-style wake flows.
- Mini-app store and third-party mini-app runtime.
- VPN packet capture / network interceptor.
- Built-in VPN, device admin, accessibility automation.
- Social or community feed.
- iOS / non-Android clients.
- Supporting non-vivo/non-OriginOS devices in release builds.
- Root, Shizuku or LSPosed dependent features.
- Restarting a run silently after force-stop or reboot; recovery always asks first.

Dropped features may return later only if they serve the serious workflow. Non-vivo support is not a dropped feature; it is outside product scope.

### Later candidates

- Team sessions and shared runs.
- Desktop companion / sync.
- Plugin marketplace for agent skills and MCP servers.
- Multi-device handoff (phone to tablet or PC).

## 6. Differentiation

| Area | Typical mobile agent client | Origin Client |
| --- | --- | --- |
| Look | Generic Material / dark chat | OriginOS 7 stock skin and Liquid Glass layers |
| Status | In-app spinner plus plain notification | Origin Island / live notification + in-app capsule + widget |
| Unit of work | Chat thread | Session with plan, changes, checks, approvals and result |
| Review | Read diff in chat | Focused change review with file tree and actions |
| Customisation | Theme colour only | Material, density, motion, haptics, accent, live surfaces |
| Background | Best effort, unclear state | Dedicated engine process, foreground service, persisted events, OriginOS guidance, honest recovery |
| Platform | Lowest common denominator | OriginOS / vivo-iQOO exclusive, built into public OS surfaces |

## 7. Success criteria

- **First run:** a new user connects a provider and starts a session in under 3 minutes.
- **Approval latency:** approval notification to actionable screen in one tap.
- **Reliability:** a 30-minute background run survives screen-off, recents swipe and UI-process death, and returns the correct final state. Forced stop or reboot restores state and offers resume.
- **Survival UX:** user sees why background protection matters, what is enabled, and one-tap paths to the relevant OriginOS settings.
- **Readability:** code and diffs stay on opaque surfaces; body text meets WCAG AA contrast in both themes.
- **Feel:** 120 Hz scrolling with no dropped frames on the primary device during a streaming run.
- **Trust:** no secret appears in notifications, widgets, recents thumbnails or logs.
- **Licensing:** every public build ships source and notices required by GPLv3.

## 8. Non-goals for the brand

- Do not imply official vivo/iQOO affiliation. Describing compatibility is fine; stock logos and trademarks are not.
- Do not use "Origin" in a way that pretends to be a vivo system app. Final name must be cleared by the user.
