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

**Progress 2026-12-27 (debug APK built and launched on ADB target; R-19/R-15 pending):**

- Imported AntiGem v2.0.9 (`dad91faa`) with pinned `termux-am` / `termux-terminal-emulator` submodules.
- New identity: `origin.clt` release / `origin.dbg` debug, "Origin Client" labels, own placeholder splash/icon, new local ports (1240/1241/8770; debug 1242/1243/8771), no `sharedUserId`; `namespace ai.antigem` kept per ADR-002. Dotless IDs were rejected by manifest merger; dotted 10-character IDs used instead. Onboarding and app-permission UI strings in `en.json` rebranded to Origin Client; other legacy UI copy still mentions AntiGem.
- Dropped v1 features disabled/removed: voice/Jarvis, mini-app runtime, Network Interceptor VPN capture, accessibility service, device admin, Shizuku/ADB Connect; manifest permissions and components removed, Shizuku's library-injected permission stripped with `tools:node="remove"`, UI/routes gated or removed. Compile-only code and legacy assets/dependencies (Shizuku libs, netcap source, mini-app assets) remain.
- Python removed: 18 tracked `.py` scripts deleted; release/backup/Python-dependent scripts rewritten in shell (Node only in legacy `docs/chat_fixes/phase0/gen_dsh.sh`). Backup/restore host self-test passed.
- Build config: `targetSdk = 37`, `compileSdk = 37`, `compileSdkMinor = 1`, NDK `27.1.12297006`, FGS `specialUse` with explicit subtype.
- Licensing: `NOTICE` added and full inventory in `docs/09-license-inventory.md`; LICENSE/NOTICE bundled via generated assets.
- CI: `.github/workflows/ci.yml` green in run `52139410168` (commit `50921ff`, 3m34s): debug build, 296 unit tests (9 fixture-less `CodexTranscriptTest` cases `@Ignore`d, 287 run), signature verify, artifact upload. Earlier failures fixed: `setup-android` v4, dotted IDs, missing Codex fixtures, bash-only dispatcher checked under `sh`.
- Debug APK Verified from CI artifact (`origin.dbg-debug-apk/originClient-debug.apk`, 69 MB): `apksigner` v2 Android Debug cert SHA-256 `e130bf2597c4c328dfc56d6881f101db401f4816f4d876518eaa3ecaec0f2f14`; `aapt`: package `origin.dbg`, versionCode 169, versionName 2.0.9, minSdk 24, targetSdk 37, label "Origin Client Dev".
- Device probe Verified on ADB target `emulator-5554` (properties: Android 17, SDK 37, `ro.product.model=I2221`, `ro.vivo.os.version=17.0`, build `PD2352CF_EX_A_17.2.10.3.W30`, fingerprint `iQOO/I2221i/I2221:17/CP2A.260605.016_V000L1/261208173047:user/release-keys`, serial `10BF3J10Z0001BX`, no `ro.kernel.qemu`, `ro.build.characteristics=default`): `adb install -r -t` succeeded; `am start -W` cold start 2743 ms; `origin.dbg/ai.antigem.MainActivity` resumed, PID alive, 0 `FATAL EXCEPTION` entries. Logged non-fatal startup errors: bridge connection refused on `127.0.0.1:1243`, browser-extension host missing Node.js. Evidence in `research/raw/origin-client/2026-12-27-m1-debug-apk-emulator.txt`.
- Identity gap found in that launch: onboarding screen still showed "Welcome to AntiGem" from `en.json`; fixed (with `tools:node="remove"` for Shizuku permission) awaiting next CI build and re-install.
- Native Android 17 / OriginOS 7 integration layer committed in `f3f93d9`: public-field device profile with debug-only neutral fallback; Run protection settings page and guarded `RunProtection` navigator (verified high-background-power action, battery request and app details; non-exported autostart falls back to app details); `ACCESS_LOCAL_NETWORK` manifest permission plus onboarding, Run protection and PC-picker prompts; three-argument `specialUse` foreground start; app-name notification title; new profile/status unit tests. CI run `52146544139` green on this commit (10m37s).
- Device runtime validation Verified on 2026-12-28 against the `f3f93d9` CI artifact (SHA-256 `1eeb1270601b1a9dd0e2f6e368f271bf663aafa691d44d136f734d9373b8b774`; installed base.apk hash matched): fresh onboarding prompt for `ACCESS_LOCAL_NETWORK` goes through the NEARBY_DEVICES dialog and deny/allow updates runtime state; Run protection shows all three rows, Battery optimization Allow reaches Unrestricted via the vivo dialog + `com.iqoo.powersaving` delegation and `deviceidle whitelist` contains `origin.dbg`, Background power Open reaches the exported list, Autostart falls back to app details, App info opens settings; 3 of 3 ready; `TermuxService` runs as `specialUse` FGS (`types=0x40000000`, notification title "Origin Client Dev", channel `antigem_termux_service_channel`) and is present in `dumpsys notification`. Local-network TCP probe under app uid: revocation drops remote LAN peers to 2 s timeouts while granted connections connect/refuse immediately; same-device loopback and own wlan address still connect when revoked. Evidence in `research/raw/origin-client/2026-12-28-m1-runtime-validation.txt`.
- CI run `52148134148` for `99a946b` green (docs/non-target notice/CI manifest gate; artifact SHA-256 `a78ed05859d58bdd9fec5ba3f6fc8375d7c48d1151a1f7b17f5c81abb8334945`). Installing it with `-r` over the `f3f93d9` APK failed (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) because each CI run generates a new debug signing key; debug upgrades currently need uninstall/reinstall. The Files row showed Allowed while `READ_EXTERNAL_STORAGE` was denied because `MANAGE_EXTERNAL_STORAGE` appop is allowed (all-files access), not because READ was granted.

- R-15 two-process probe Verified on device 2026-12-28 (`301c5a2`, debug-only `:engine` probe): conditional go; `:engine` `specialUse` FGS survived UI kill and recents swipe, sticky restart on engine kill (boot=2) with SQLite events preserved and UI auto-rebind <2 s; engine process PSS ~195 MiB extra, so production split needs lean engine init and 30-minute soak. Evidence `research/raw/origin-client/2026-12-28-r15-engine-probe.txt`.
- R-19 probe Verified on device 2026-12-28 (`3dcd360`, `d56c4e7` debug probes): targetSdk 37 app-data `execve` fails EACCES; PIE in `nativeLibraryDir` (debug `useLegacyPackaging=true`) executes; file IO, PTY with child `/system/bin/sh` work; anonymous RW->RX `mprotect` executes; file-backed `mmap(PROT_EXEC)` from app data succeeds. Evidence `research/raw/origin-client/2026-12-28-r19-native-probe.txt`. Debug keystore cache verified restoring across runs after initial bootstrap.
- Run protection added Reported lock-in-recents guidance (pull app card down in recents; no public settings intent); on-device lock check pending.

- Debug keystore cache Verified across runs `52275451428` -> `52276061307` -> `52277375078` (same cached key); `adb install -r` succeeded from the `d56c4e7` APK to the `3e2d282` APK without uninstall.

- R-19 glibc loader probe Verified (`6ddda18`): packaged `ld-linux-aarch64.so.1` as debug jniLib executes from `nativeLibraryDir` and loads/runs app-data `libc.so.6` (GNU libc 2.44-0, exit 0), while direct app-data `execve` still fails EACCES. Evidence appended in `research/raw/origin-client/2026-12-28-r19-native-probe.txt`.

**Still pending for M1 exit:** confirm hardware target identity (ADB serial is `emulator-5554` while props report I2221 hardware values) and repeat exit checks on the target iQOO; 30-minute FGS/background survival probe under OriginOS kill pressure (R-07/R-14); production Linux runtime migration to the verified loader strategy (including shell/bootstrap exec bridge, release `useLegacyPackaging`) and lean `:engine` split; OD-01/OD-04/OD-08 decisions; release signing/build.

**Exit:** signed debug APK builds in CI; installs and launches on iQOO I2221; baseline tests pass; PRoot/modern-targetSdk result documented; engine split go/no-go.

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
