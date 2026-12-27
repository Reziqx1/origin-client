# 04 — Roadmap

Milestones are gates, not dates. Each one ends with something testable on the iQOO I2221.

## M0 — Research scaffold (done, 2026-12-26)

- New project repository and docs.
- AntiGem 2.0.9 static teardown.
- OriginOS 7 Island, glass and device baseline.
- Raw probe output saved.

**Exit met:** docs set, decisions logged, open research listed.

## M1 — Fork bootstrap

- Import AntiGem tag `v2.0.9` (`dad91faa`, ADR-010); complete third-party license inventory + `NOTICE`.
- New app identity: 10-character release/debug `applicationId` (OD-01 pending), label, icon placeholder, authorities, new local ports, no `sharedUserId`.
- Remove/disable voice/Jarvis, mini-apps, VPN capture, accessibility automation, device admin, Shizuku (ADR-008).
- Replace Python release scripts with shell/Gradle tasks (ADR-015, no Python).
- Raise targetSdk to current; fix FGS declarations (specialUse + explicit subtype).
- Probe R-19: jniLibs PRoot loader at targetSdk 37 on iQOO I2221 Android 17 (no targetSdk 28 fallback).
- Spike R-15: `:engine` two-process FGS + event persistence; recents swipe, UI kill, engine kill, rebind.

**Exit:** signed debug APK builds in CI; installs and launches on iQOO I2221; baseline tests pass; PRoot/modern-targetSdk result documented; engine split go/no-go.

**Risks:** host lacks Android SDK/Go/Gradle/kotlinc/ninja — CI or PC required for builds; source parity with 2.0.9 APK must be confirmed on import.

## M2 — Design system and app shell

- Add `:core:designsystem`: provisional tokens, typography, shapes, motion, haptics.
- Build our own glass renderer (High/Balanced/Solid) and benchmark on device.
- Implement root tabs (Work, Terminal, Settings) and session workspace shell with fake provider.
- Light/dark/system, accent and density switching.
- Capture and calibrate colours, radii and motion against OriginOS screenshots.
- First screenshot review on device.

**Exit:** shell feels native beside stock apps; 120 Hz scrolling clean; glass quality tiers work; screenshot set approved by user.

## M3 — Serious workflow MVP

- Project import/pick workspace; session create/resume.
- Wire at least two agent providers end-to-end (OpenCode + Codex proposed by ADR-013; add Claude Code only after protocol evidence).
- Streaming timeline, tool cards, approval sheet with policy engine.
- Integrated terminal for the active session.
- Changes view: file list, diff viewer, accept/reject actions where supported.
- Checkpoints: restore code, restore chat, fork session.
- Encrypted secret store and provider onboarding.

**Exit:** complete a real small coding task from iQOO I2221 without leaving the app; approval and diff flows pass UI tests.

## M4 — OriginOS live surfaces and survival

- `LiveActivityPublisher` fed by engine state.
- Dedicated `:engine` process hosting FGS; start/pause/stop; `onTaskRemoved`; stale-lease detection and replay.
- Partial wake lock scoped to active work; release while idle or waiting.
- "Run protection" card: notification permission, battery exemption request, verified OriginOS auto-start / high-background-power / lock-in-recents guidance, test background run.
- In-app status capsule and ongoing notification with actions.
- Probe and enable Android live-update path if it works on OriginOS 7.
- Stage vivo Atomic Notification extras; apply for official access if product is eligible. Never ship unapproved reliance in core.
- Quick Settings tile (pause/resume), Active Run widget, Projects widget if time allows.
- Recovery UX for UI-process death, engine death, force-stop, reboot and battery saver.

**Exit:** 30-minute screen-off run; approve from notification in one tap; recents swipe and UI-process kill do not stop an active run; engine kill or reboot restores correct state and asks before resuming; Island/live surfaces show no private data; fallback chain tested.

## M5 — Customisation, polish, accessibility

- Presets (Stock, Clear, Solid) and full settings groups from `docs/02-design.md`.
- Settings export/import.
- TalkBack labels, 200% font scale, contrast audit, reduced motion/transparency.
- Landscape, tablet/fold split view.
- Error, empty, offline and recovery states.
- Performance pass against budgets.

**Exit:** accessibility checklist and performance budgets met; no known blocker bugs.

## M6 — Alpha / Beta / Stable

- **Alpha:** internal build on device, feedback from user. Crash-free baseline.
- **Beta:** public pre-release; source + notices published together; migration path defined.
- **Stable:** security review done, no P0/P1 bugs, docs complete, store/listing metadata ready, support route defined.

## Risks and mitigations

| Risk | Impact | Mitigation |
| --- | --- | --- |
| vivo Atomic Notification access denied or slow | No official Island card | Public-API fallback ladder; in-app capsule and widgets always work |
| Android live updates not surfaced on OriginOS 7 | Weaker zero-approval Island story | Probe early in M4; design surfaces independent of one channel |
| Fork source diverges or builds poorly | Schedule slip | Verify in M1 before UI work; keep upstream reference |
| Glass hurts performance or battery | Jank, heat | Quality tiers, blur budget, Solid default option |
| OriginOS kills background agents | Lost runs | Dedicated engine + FGS, scoped wake lock, user-approved battery exemption, verified OriginOS guidance, persisted replay. Never promise immunity. |
| Legacy targetSdk code breaks on modern Android | Crashes | Raise SDK in M1, remove deprecated permissions/flows |
| GPL compliance missed | Legal issue | Publish source, notices, modifications with every binary |
| Feature sprawl returns | Weak focus | v1 scope in `docs/00-product-brief.md` is binding unless ADR changes it |
