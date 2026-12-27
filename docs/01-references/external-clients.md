# External coding-agent clients

**Probe date:** 2026-12-26 (GitHub snapshot `2026-12-26T12:29:47Z`)
**Method:** GitHub REST API via authenticated `gh api`, README and source inspection. No apps installed or run except the existing AntiGem 2.0.9 teardown.
**Raw output:** `research/raw/external-clients/github-snapshot.tsv`

> Star counts are a point-in-time signal, not quality. Scope excludes general assistants/gateways such as `openclaw/openclaw` (396,835 stars) and `NousResearch/hermes-agent` (276,344 stars). They are not coding-agent clients.
>
> **Companion scans:** [android-clients.md](android-clients.md) covers Android-native apps; [antigem-alternatives.md](antigem-alternatives.md) adds newer clients, deep dives and the fork ecosystem.

## 1. Most-starred coding-agent clients and harnesses

**Verified** from `repos/<owner>/<repo>` metadata on 2026-12-26.

| # | Repository | Stars | License | What it is |
| --- | --- | ---: | --- | --- |
| 1 | `deepseek-ai/deepseek-harness` | 300,566 | MIT | Plugin-everything agent harness with Web UI, profiles, append-only session log |
| 2 | `anomalyco/opencode` | 236,486 | MIT | Open-source coding agent; generated HTTP client and in-process SDK |
| 3 | `stablyai/orca` | 214,453 | MIT | Desktop/remote runtime plus iOS/Android companion, worktrees, bots |
| 4 | `anthropics/claude-code` | 160,520 | None (proprietary) | Claude Code CLI/docs; no OSS license |
| 5 | `openai/codex` | 140,118 | Apache-2.0 | Codex CLI; app-server protocol for GUI/mobile clients |
| 6 | `earendil-works/pi` | 129,768 | MIT | Terminal coding agent with RPC mode and TypeScript SDK |
| 7 | `google-gemini/gemini-cli` | 110,283 | Apache-2.0 | Gemini CLI; MCP, headless JSON, extensions |
| 8 | `OpenHands/OpenHands` | 96,414 | MIT | Agent platform, CLI and GUI |
| 9 | `cline/cline` | 72,370 | Apache-2.0 | IDE extension, CLI and SDK |
| 10 | `aaif-goose/goose` | 58,248 | Apache-2.0 | Extensible local agent; MCP/ACP |
| 11 | `Aider-AI/aider` | 50,610 | Apache-2.0 | Terminal pair-programming agent |

## 2. Most-starred phone-facing clients

**Verified** stars/licenses; platform and architecture details are **Reported** by each repo README/source unless noted.

| # | Client | Stars | License | Phone model | Why it matters |
| --- | --- | ---: | --- | --- | --- |
| 1 | [Orca](https://github.com/stablyai/orca) | 214,453 | MIT | Remote companion | Desktop/`orcad` runtime owns agents; phone pairs direct or via relay and receives push |
| 2 | [dsh-Go](https://github.com/ccch1mneyyy/dsh-Go) | 79,077 | AGPL-3.0 | Local + remote | Highest-starred phone-first client. Local Node runtime + Android FGS, live activity, vendor settings |
| 3 | [Paseo](https://github.com/getpaseo/paseo) | 28,948 | Apache-2.0* | Self-hosted daemon | Full workflow on mobile; typed WebSocket protocol, resumable timeline, optional E2E relay |
| 4 | [Happy](https://github.com/slopus/happy) | 25,201 | MIT | Relay sync | Native Android/iOS + relay; E2E encrypted sessions, push, multiplayer |
| 5 | [CodeNomad](https://github.com/NeuralNomadsAI/CodeNomad) | 2,737 | MIT | Remote client | Native Rust client for OpenCode; desktop/WebAssembly/Android/iOS reaches `codenomad-rs` |
| 6 | [Nimbalyst](https://github.com/nimbalyst/nimbalyst) | 2,246 | MIT | Remote iOS companion | Visual workspace, worktrees, kanban, diff review; desktop-first |
| 7 | [ColliePWA](https://github.com/AltanS/collie) | 1,789 | MIT | Self-hosted PWA | Phone-first PWA over Tailscale; push, voice, waiting-agent dashboard |
| 8 | [AntiGem](https://github.com/antigem/antigem) | 1,118 | GPL-3.0 | Local Android IDE | Fork base; wrappers for real agent CLIs + Linux + editor + terminal |

\* Paseo's `LICENSE` is Apache-2.0 with third-party exceptions; GitHub reports `NOASSERTION`.

**See also:** [android-clients.md](android-clients.md) for the Android-native ranking (Eta, Mobile-Harness, AndCode, AiCode, zafiro, AndroidHarness, opencode-mobile-next, cl0udly, pi-android, etc.), their manifests/Gradle baselines and survival patterns.

**Verified:** AntiGem upstream releases have moved past the installed 2.0.9 reference: latest tag observed is `v3.0.0-beta.7` (published 2026-12-25, repo pushed 2026-12-26). ADR-010 selects tag `v2.0.9` as fork baseline ([antigem-2.0.9.md](antigem-2.0.9.md) §7).

## 3. Patterns worth adopting

| Pattern | Evidence | Proposal for Origin Client |
| --- | --- | --- |
| Engine/UI split with typed protocol | Paseo daemon + WebSocket; Orca runtime/RPC; Codex app-server; OpenCode HTTP client/SDK | Make `:engine` RPC versioned and transport-neutral. Local Binder/socket and later remote host use the same events. |
| Durable event log and resumable views | DeepSeek Harness append-only `SessionEvent`; Paseo sequence cursors, tombstones, snapshot fallback | Persist events before render; add monotonic sequence, idempotent request IDs, gap detection and full snapshot fallback. |
| Approval is persisted state | Codex app-server replays pending approvals to reconnecting clients; dsh-Go live-activity Approve/Decline | Persist pending approval; replay it after reconnect; never auto-approve. Follow dsh-Go and require unlock before lock-screen approval actions. |
| Worktree and diff-first workflow | Orca, Paseo, CodeNomad, Nimbalyst use worktrees, diff review and session boards | Keep project/worktree awareness and focused diff review in v1. Skip visual editors, mission trees and swarm orchestration. |
| Remote companion with outbound relay | Orca and Paseo optional relay; Happy relay + push; Collie Tailscale PWA | Keep local-first. If remote lands (OD-06), use outbound TLS/E2E relay, no inbound port, redacted push, optional self-host. |
| Android promoted live notification | dsh-Go `LiveActivity.kt`: `POST_PROMOTED_NOTIFICATIONS`, promoted-ongoing extra, settings intent, 600 ms throttle | Test this path on OriginOS 7 as R-01. It fits our fallback chain without vivo Atomic Notification approval. Code comments claim OriginOS support; **not verified on our device**. |
| Vendor background guidance | dsh-Go `VendorSettings.kt` opens vivo high-background-power, autostart and popup pages with app-details fallback | Adopt the same public-intent + fallback idea; verify each component on OriginOS 7 build. |
| Demand-driven wake lock | dsh-Go holds partial wake lock only while work is active, with short idle grace | Keep our stricter rule: release on WaitingApproval and idle. |
| Structured provider surfaces | Codex app-server, OpenCode client/SDK, pi RPC/SDK, DeepSeek Harness plugins | Prefer protocol adapters where public and licensed. Keep CLI bridges for Claude Code and Antigravity because Claude Code has no OSS license. |

**Reported by dsh-Go source:** `VendorSettings.kt` states vivo cuts an app's network when it leaves screen unless "允许后台高耗电" is enabled (comment claims confirmed on OriginOS 16). Treat as a strong prior for R-13, not a verified fact for OriginOS 7.

## 4. Patterns to reject

- **Deceptive keep-alive:** dsh-Go optionally plays silent audio and uses approximate background location to resist background policy. Reject for trust, store-policy and battery reasons. Use honest FGS, user-approved exemption and vendor guidance.
- **Privileged automation in core:** accessibility, Shizuku, root, `WRITE_SECURE_SETTINGS`, overlays and virtual displays appear in dsh-Go and AntiGem. Already dropped by ADR-004/ADR-008.
- **AGPL code reuse:** dsh-Go is AGPL-3.0. Do not copy its code into a GPLv3 fork unless willing to accept AGPL network-source obligations. Reimplement patterns independently.
- **Scope sprawl:** voice, companions, social feeds, visual editors and mini-apps dominate several leaders. Keep the v1 loop project → run → approve → review → finish.
- **Remote-only assumption:** Happy/Orca need a host; a local-first phone client must still work without a PC. Our remote path is additive.
- **Naive notification taps:** Paseo documents cold-launch replay, duplicate responses and stale workspace hints. Build dedup and route-by-entity ID from the start.

## 5. Impact on our plan

- The existing `:engine` split, event persistence and honest recovery direction matches the strongest clients; R-15 remains the go/no-go spike.
- R-01 should test Android promoted live notification before vivo Atomic Notification extras. Add dsh-Go's explicit extra/permission/settings-intent handling as prior art.
- R-13 should test the vivo components dsh-Go uses, with app-details fallback.
- Add event sequence/replay semantics to the engine spike before M3 freezes the data model.
- AntiGem source baseline: resolved to tag `v2.0.9` (ADR-010); v3 beta cherry-picks stay deliberate.
