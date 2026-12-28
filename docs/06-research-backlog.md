# 06 — Research backlog

Each item ends with a written finding and raw evidence. Mark findings Verified / Reported / Assumed.

## Priority probes

| ID | Question | Method | Done when | Priority |
| --- | --- | --- | --- | --- |
| R-01 | Do Android 16+ live-update ongoing notifications surface on OriginOS 7 Island without special approval? | Minimal probe app posting promoted ongoing notification; observe status bar, Island, lock screen. Prior art: dsh-Go `LiveActivity.kt` claims QPR1+ OriginOS support | Result documented with screenshots + API flags | P0 (before M4) |
| R-02 | What exactly happens when a normal app posts `notification.superx.*` extras without vivo grant? | Probe notification with extras on test package; observe log/notification | Behavior documented, no production reliance | P1 |
| R-03 | Is `com.spacesystem.materialsdk` available to third-party apps, or only system/boot classpath? | Check public SDK/HIG docs first; optional compile probe | Yes/no with source reference | P1 |
| R-04 | Capture OriginOS 7 stock design tokens | Screenshots light/dark of Settings, Control Centre, notifications; sample colours; inspect system anim durations/resources for reference only | Token table in design doc updated from "provisional" | P1 |
| R-05 | AntiGem source vs 2.0.9 APK | Done 2026-12-26: cloned tag `v2.0.9` (`dad91faa`, versionCode 169, APK size match), inventory in `antigem-2.0.9.md` §7. Remaining: import, license notice audit, baseline build | Notes + build baseline in M1 | P0 (M1) |
| R-06 | Reference review: other coding-agent clients | Done 2026-12-26: snapshot top 11 agent harnesses + 8 phone-facing clients; inspect README, architecture and Android source of Orca, dsh-Go, Paseo, Happy | [external-clients.md](01-references/external-clients.md) | Done |
| R-07 | OriginOS background limits and run survival | Test FGS 30 min screen-off, battery modes, recents swipe, UI-process kill, engine kill, reboot, force-stop | Reliability matrix + guidance copy | P0 (M1 spike, M4) |
| R-08 | Official vivo HIG and OriginOS design guidance | Read `developers.vivo.com/hig` sections on materials, color, motion, typography, Island | Findings with URLs, no copied assets | P2 |
| R-09 | Glass rendering budget in Compose on iQOO I2221 | Prototype blur/tint/rim; measure frame time and battery | Quality tiers validated in M2 | P1 |
| R-10 | Security threat model | STRIDE-ish pass on secrets, terminal, providers, notifications, deep links, exported components | Threat table + mitigations before beta | P1 |
| R-11 | OriginOS 7 Island docs for third-party test/approval | Confirm whether self-distributed/alpha builds can ever receive Atomic Notifications or only listed store apps | Answer documented | P1 |
| R-12 | Haptics and motion behavior on stock apps | Compare haptic feedback types and transitions on device | Haptics table in design | P2 |
| R-13 | OriginOS 7 run-protection settings and deep links | Map labels/paths for auto-start, high background power, lock in recents, battery optimization; test public intents from dsh-Go `VendorSettings.kt` with app-details fallback | Verified checklist actions, no hidden writes | P0 (M1/M4) — Run protection actions verified end-to-end on device 2026-12-28: battery request -> vivo dialog -> powersaving page -> Unrestricted/whitelisted; high-power list; autostart fallback; local-network revoke/grant TCP enforcement verified; same-device loopback/own-IP unaffected. Lock-in-recents has no public settings entry: Reported vivo instructions map it to pulling the app card down in recents; guidance row added in Run protection, on-device lock verification pending |
| R-14 | Android 17 FGS rules on OriginOS 7 | Check allowed foreground service types, timeouts, background-start limits, notification dismissal behavior for long agent runs. Prior art: opencode-mobile-next dataSync timeout/pause receipts; AndCode/Mobile-Harness specialUse subtype | Chosen FGS type + constraints documented | P0 (M1) — docs checked; `specialUse` FGS started and notification observed on device 2026-12-28 (`types=0x40000000`, id 1337); 30-minute survival and background-start limits still pending |
| R-15 | Two-process engine pilot | Build minimal `:engine` FGS + UI binding + event DB; test recents swipe, UI kill, engine kill, rebind speed, SQLite/PTY safety, memory cost. Prior art: opencode-mobile-next receipts, pi-android crash recovery, Eta run registry (all default-process) | Go/no-go on two-process split | P0 (M1) — **Conditional go** verified on device 2026-12-28 (`301c5a2`, probe only): `:engine` specialUse FGS survived UI kill and recents swipe; engine kill restarted sticky (boot=2) with SQLite events preserved and UI auto-rebind <2 s; engine process PSS ~195 MiB extra, so lean engine init required before production split |
| R-16 | Device gating policy | Detect `ro.vivo.os.name` / brand / OS version; decide release block vs unsupported warning (OD-08) | Gating behavior documented and tested | P1 (M1) — runtime has no public OS-version read; profile uses Build fields; OD-08 still open |
| R-17 | Recovery after ugly death | Force-stop, reboot, battery saver, engine crash during tool call; verify no duplicate destructive action. Prior art: pi-android bounded restart + card; Mobile-Harness RecoveryScreen | Recovery UX verified on device | P0 (M4) |
| R-18 | Android-native client review | Done 2026-12-26: snapshot 43 repos; manifest, Gradle and source spot-checks across the key local-engine clients | [android-clients.md](01-references/android-clients.md) | Done |
| R-19 | Linux runtime on modern targetSdk | Build minimal targetSdk 37 probe with jniLibs PRoot loader (`useLegacyPackaging` or `mmap(PROT_EXEC)` loader); exec, PTY, file IO on iQOO I2221 Android 17. Prior art: Aharou target 35, shiyi 36, DSHA 37, pipkin 37 | Loader strategy + targetSdk documented; no targetSdk 28 fallback | P0 (M1) — **Verified on device 2026-12-28 (`3dcd360`, `d56c4e7`, `6ddda18` debug probes):** app-data ELF exec fails EACCES under `untrusted_app`; PIE executable in `nativeLibraryDir` via debug `useLegacyPackaging=true` executes, file IO and `/dev/ptmx` PTY with child `/system/bin/sh` work; anon RW->RX `mprotect` succeeds and executes (`CALL_RESULT=123`); file-backed `mmap(PROT_EXEC)` of app-data ELF succeeds while `execve` fails; packaged glibc loader in `nativeLibraryDir` (`libglibc_ld.so`) runs and loads an app-data glibc ELF (`libc.so.6`) successfully. Loader strategy verified: package loader as native lib, keep glibc target/libs in app data, invoke through loader; shell/bootstrap exec bridge and release packaging remain |

## Findings log

### 2026-12-28 (R-19 nativeLibraryDir probe on device)

- **Reported (prior art, `docs/01-references/antigem-alternatives.md`):** Aharou (target 35) maps guest ELF with `mmap(PROT_EXEC)` to avoid execve/W^X; shiyi (36) and DSHA (37) extract a proot loader to `nativeLibraryDir` with `useLegacyPackaging=true`.
- **Verified (device `emulator-5554`, properties report iQOO I2221, Android 17/Sdk 37, OriginOS 7; commit `3dcd360` debug probe):** executing an app-data ELF (mode 700, `canExecute=true`) fails `EACCES` under `untrusted_app` (`r19_copy`). A PIE executable packaged as `lib/arm64-v8a/libR19Probe.so`, extracted with debug-only `useLegacyPackaging=true` (`extractNativeLibs=true`, label `apk_data_file`, mode 755) executes as uid 10323 with SELinux `u:r:untrusted_app:s0`; file write/read, `/dev/ptmx` + `/dev/pts/2` PTY allocation, child `/system/bin/sh` on the PTY and direct `/system/bin/sh` all succeed (`PTY_CHILD_EXIT=0`). Evidence: `research/raw/origin-client/2026-12-28-r19-native-probe.txt`.
- **Verified (same device, commit `d56c4e7`, debug probe):** anonymous `mmap(RW)` -> `mprotect(RX)` succeeds and the mapped aarch64 stub executes (`CALL_RESULT=123`); file-backed `mmap(PROT_READ|PROT_EXEC)` of the app-data ELF copy succeeds (`size=9952 result=ok`) while `execve` of the same file fails EACCES. Probe ran on secondary virtual display 12 (`am start --display 12`), primary display untouched. Evidence: same raw file.
- **Implication:** at targetSdk 37, an in-process ELF loader mapping guest code from app data with PROT_EXEC is viable (Aharou-style); `nativeLibraryDir` exec is also viable (legacy packaging). Production PRoot loader not yet implemented.
- **Verified (same device, commit `6ddda18`, debug probe):** `ld-linux-aarch64.so.1` packaged as jniLib `libglibc_ld.so` and extracted to `nativeLibraryDir` executes, and through it an app-data `libc.so.6` runs and prints GNU libc 2.44-0 (exit 0) though direct `execve` of that file fails EACCES. Evidence: same raw file.

### 2026-12-28 (R-15 two-process probe on device)

- **Verified (device `emulator-5554`, properties report iQOO I2221, Android 17/Sdk 37, OriginOS 7; commit `301c5a2` debug probe):** UI process (default) bindService over Binder/Messenger to `EngineProbeService` in `origin.dbg:engine` with `specialUse` FGS (`foregroundId=1338`, `types=0x40000000`). Baseline UI/engine PIDs `19937`/`20026`, boot=1, ticks=5.
- **Verified:** killing only the UI process (`run-as origin.dbg kill -9 19937`) left engine PID `20026` foreground and ticking; relaunch gave new UI PID `21013`, same engine PID/startedAt, boot=1, ticks 5→17, SQLite events 9→23.
- **Verified:** recents swipe removed the task and logged `onTaskRemoved` ("task removed; staying alive"); engine PID `20026` stayed foreground. Relaunch gave ticks=39, events=47, same startedAt.
- **Verified:** killing engine PID `20026` triggered START_STICKY restart as PID `22369`, boot=2, FGS/notification restored; SQLite events persisted (59); UI reconnected automatically in <2 s, same UI PID.
- **Verified:** `am force-stop origin.dbg` stopped both processes/notification and sticky did not restart (expected; no kill-immunity claim).
- **Measured:** `dumpsys meminfo` per-process PSS/RSS: engine 199870/297112 KB, UI 264646/395508 KB (includes shared pages and full app init in both). Production split needs lean engine initialization. PTY held across UI death was not exercised in this probe (PTY allocation on targetSdk 37 verified by R-19). Evidence: `research/raw/origin-client/2026-12-28-r15-engine-probe.txt`.
- **Findings:** two-process survival mechanism is viable (conditional go); production `TermuxService` remains in default process and must not move until engine init cost and 30-minute soak are checked.

### 2026-12-28 (M1 runtime validation on device)

- **Verified (device `emulator-5554`, properties report iQOO I2221, Android 17/Sdk 37, OriginOS 7; `f3f93d9` APK):** onboarding `ACCESS_LOCAL_NETWORK` prompt uses the NEARBY_DEVICES dialog; deny gives `granted=false` (result=6), allow gives `granted=true` (result=4). Local network plus `POST_NOTIFICATIONS` granted; Files row Allowed because `MANAGE_EXTERNAL_STORAGE` appop is allow (`READ_EXTERNAL_STORAGE` denied).
- **Verified (same device/build):** Run protection reached 3 of 3 ready. Battery Allow opens the system "Allow the app to always run in the background?" dialog; `Set now` reaches `com.iqoo.powersaving` per-app background-power control; enabling "Allow background power usage" yields Battery optimization Unrestricted and `deviceidle whitelist` entry `user,origin.dbg,10320`. Background power Open resolves to the exported `com.iqoo.powersaving.battery.high.power.jump` list. Autostart falls back to app details. App info opens app details. Target profile detected; no fallback notice shown.
- **Verified (same device/build):** `origin.dbg/.app.TermuxService` runs foreground (`isForeground=true`, `foregroundId=1337`, `types=0x40000000` = specialUse) with ongoing notification channel `antigem_termux_service_channel`, title "Origin Client Dev", text "0 sessions".
- **Verified (same device/build, app uid 10320 via `run-as` + `toybox nc`):** with `ACCESS_LOCAL_NETWORK` granted, TCP to LAN peers connects/refuses immediately (81-107 ms); after `pm revoke` the same remote LAN peers time out (~2 s; packets dropped), while `127.0.0.1` and the device's own wlan address still connect. Same-device behavior is recorded as observed; docs do not state it.
- **Verified (CI):** run `52148134148` on `99a946b` green. Installing its APK over `f3f93d9` failed with `INSTALL_FAILED_UPDATE_INCOMPATIBLE` because CI generates a fresh debug key each run. `99a946b` differs from `f3f93d9` only in non-target notice text/vendor-section gating, docs and CI checks.
- **Still open:** lock-in-recents guidance, 30-minute FGS survival/kill matrix, physical hardware identity, production `:engine` split, R-19 PRoot loader at targetSdk 37, release signing and OD decisions.

### 2026-12-27 (Android 17 requirements and OriginOS 7 device probes)

- **Verified (official Android 17 docs):** targetSdk 37 local network is blocked until the user grants runtime `ACCESS_LOCAL_NETWORK` (group `NEARBY_DEVICES`); covers raw local-network sockets and framework APIs such as `NsdManager`; system pickers can avoid the permission for discovery; cross-profile loopback is blocked; same-profile loopback remains unprobed.
- **Verified (official Android 17 docs):** Safer DCL read-only rule applies to native libraries loaded via `System.load()`; `specialUse` FGS declares the permission and manifest subtype with no runtime prerequisite or dataSync timeout.
- **Verified (device `emulator-5554`, properties report iQOO I2221, Android 17/Sdk 37, OriginOS 7, build `PD2352CF_EX_A_17.2.10.3.W30`):** installed vivo packages include `com.iqoo.powersaving`, `com.vivo.abe`, `com.vivo.appfilter`, `com.vivo.imanager`, `com.vivo.pem`, `com.vivo.devicepower`; `com.vivo.permissionmanager` and `com.iqoo.secure` are absent.
- **Verified (device intents):** `com.iqoo.powersaving.battery.high.power.jump` + `CATEGORY_DEFAULT` launches `BackgroundHighUsageActivity` with per-app background power controls. Explicit `ExcessivePowerManagerActivity` activities are permission-protected and fail with `SecurityException`. `com.android.settings` self-start activities are non-exported, so autostart has no public direct entry and uses the app-details fallback. Battery request resolves to `RequestIgnoreBatteryOptimizations`; plain battery-settings action resolves to `AppBatteryUsageActivity`; raw `APP_NOTIFICATION_SETTINGS` resolve returned nothing (app keeps guarded fallback).
- **Implementation (not yet device-verified):** public-field device profile, guarded `RunProtection` launcher, Run protection settings page, Android 17 local-network prompt in permissions/Pc-connect, three-argument `specialUse` foreground start, app-name notification title. See commit `f3f93d9` and new unit tests. Physical iQOO identity, loopback behavior under the local-network grant, R-14 FGS runtime behavior, R-15 engine split and R-19 native loader remain open.

### 2026-12-26 (AntiGem source baseline)

- **Verified:** tag `v2.0.9` = commit `dad91faa`, GPL-3.0-or-later, versionCode 169, release APK size matches installed reference. ADR-010 selects it over v3 beta.
- **Verified:** build stack JDK 21 / Android SDK 37.1 / NDK 27.1.12297006 / Go 1.26.12 / Gradle 9.6.1 / AGP 9.5.1; submodules termux-am and termux-terminal-emulator pinned. Current host lacks Android SDK and Go, so baseline build needs PC/CI.
- **Verified:** release/debug `applicationId` must be exactly 10 chars for Termux relocation; old placeholder invalid (ADR-002 revised). Fixed bridge/hub/browser ports and `sharedUserId` also collide with installed AntiGem and need new identity.
- **Verified:** upstream release scripts call Python (`scripts/release_version.py`, `changelog_history.py`); Gradle does not. "No Python" rule requires replacing those scripts during fork import.

### 2026-12-26 (Android-native clients)

- **Verified:** Kotlin/Compose dominates Android-native clients; two engine camps: PRoot/Termux CLI wrappers (Mobile-Harness, AntiGem, AndCode, AiCode, cl0udly, opencode-mobile-next) and native loops/SDK hosts (zafiro, AndroidHarness, andmx, phonecode). Eta is hybrid.
- **Verified:** legacy `targetSdk 28` is common in PRoot clients to keep app-data exec; newer clients split `sideload28` vs `modern36` builds or move proot into `jniLibs`. Our Android 17 fork cannot ship targetSdk 28.
- **Verified:** `POST_PROMOTED_NOTIFICATIONS`, `specialUse` FGS with subtype justification, partial wake-lock renewal loops and notification approval actions are standard patterns. `dataSync` timeout handling is rare; opencode-mobile-next handles it explicitly.
- **Verified:** pi-android is proprietary personal-use only, not MIT; dsh-Go is AGPL-3.0. Neither code may be copied into our GPLv3 fork.
- **Verified:** almost no client puts the whole agent runtime in a dedicated process; only helper tasks are isolated (Python worker, QEMU, PDF parser). Our `:engine` split is unproven prior art and stays an R-15 gate.
- **Reported:** pi-android anti-kill and Eta/zafiro/AndroidHarness privileged paths (Shizuku, root, LSPosed, accessibility, virtual displays) conflict with ADR-004/008; reject from core.
- **Assumed:** no client except dsh-Go touches OriginOS-specific integrations; exclusivity remains open ground, gated on R-01/R-13/R-14.

### 2026-12-26 (external clients)

- **Verified:** most-starred coding-agent repos at snapshot: DeepSeek Harness (300,566), OpenCode (236,486), Orca (214,453), Claude Code (160,520), Codex (140,118). Most-starred phone-first client is dsh-Go (79,077); Paseo (28,948) and Happy (25,201) follow.
- **Verified:** AntiGem upstream is now on `v3.0.0-beta.7`, while our installed reference is 2.0.9. M1 must pick the baseline tag deliberately.
- **Reported:** dsh-Go uses Android promoted ongoing notification for live/Island status and vivo vendor settings intents; source comment claims OriginOS cuts background network without "允许后台高耗电". Must verify on our device (R-01, R-13).
- **Rejected:** silent-audio/background-location keep-alive, AGPL code copying, privileged automation and scope sprawl seen in leaders.

### 2026-12-26 (ROM/runtime synthesis)

- **Verified:** iQOO I2221 has Android 17/Sdk 37, OriginOS 7, `PD2352CF_EX_A_17.2.10.3.W30`, `en-US`, India timezone and Google/vivo packages. Evidence is in `research/raw/originos-7/rom-package-check.txt`.
- **Reported:** vivo India and global pages promote Jovi and Origin Island features; vivo China promotes Xiao V/Blue Heart and system AI. The exact ROM package matrix remains unverified.
- **Decision:** ADR-011 proposes global/India as the primary ROM target; China remains compatibility work.
- **Decision:** ADR-012 proposes Kotlin/Compose, Room/DataStore and a dedicated engine process pending R-15/R-19 evidence.
- **Decision:** ADR-013 proposes OpenCode + Codex adapters with provider-neutral event replay.

### 2026-12-26 (note revision)

- **User clarified:** add "better strategies to not get killed" and "perfect OriginOS(VIVO/iQOO) exclusive".
- **Decision:** ADR-003 revised to exclusive target; ADR-009 adds survival subsystem with dedicated engine process, FGS, persisted replay and OriginOS run-protection guidance.
- **Assumed:** a separate `:engine` process survives UI/task death on OriginOS 7 while FGS remains active. R-15 must prove it before module freeze.

### 2026-12-26

- **Verified:** OriginOS 7 exposes the documented `notification.superx.*` / `island.superx.*` key family inside system framework/SystemUI, and contains an internal Liquid Glass shader and `com.spacesystem.materialsdk` hooks.
- **Reported:** vivo Atomic Notification access requires an app-store listing, email application, UI review and provisioning (7–10 working days initial review).
- **Reported:** OriginOS 7 markets a Liquid Glass-like "Premium Texture" engine with Realistic / Natural / Soft styles.
- **Assumed:** Android 16 live updates may appear on Origin Island; needs R-01.
- **Verified:** AntiGem 2.0.9 is a broad super-app: terminal, agent bridges, widgets, mini-apps, voice, VPN capture, automation. Fork should trim to core workflow in v1.

### 2026-12-26 (alternatives and fork ecosystem)

- **Verified:** GitHub metadata snapshot adds 46 repos and 266 available forks across 15 parent repos. New high-star clients: nanoMuse (4,995), DSHA (4,053), Zhou-Shilin/Aether (824), woaiys3 deepseek-harness-android-app (791), Soodok Local-Android (645). AntiGem (1,118) is mid-pack.
- **Verified:** No repo in this scan explicitly targets OriginOS. Eta forks implement ColorOS/HyperOS live surfaces, LSPosed/root and Shizuku virtual screens; dsh-Go remains the only vivo-settings prior art.
- **Verified (source):** Modern-targetSdk PRoot precedents: DSHA targetSdk 37 (`jniLibs`, legacy packaging), Aharou 35 (PRoot loader `mmap(PROT_EXEC)` in jniLibs), shiyi 36 (legacy packaging extracts loader). VantaCode/huliCode comments say PRoot is no longer the targetSdk blocker; external storage semantics and `dataSync` FGS limits remain.
- **Reported:** VantaCode/Aharou cite Android 15 dataSync 6 h/24 h cap; Aharou moved keepalive to `specialUse` + `onTimeout`. DSHA/nanoMuse/pipkin expose approval, credential-handoff and recovery patterns worth adopting within ADR-004/ADR-009.
- **Verified licensing traps:** Aroxagent uses non-OSI UGRL (no derivatives); pi-android is proprietary personal-use, so its "MIT" fork is not credible; pocket-pi LICENSE text is MIT but metadata says NOASSERTION; y248/Oo0520/Z1og Eta forks report NOASSERTION; wrusbi/aether reports GPL-3.0 against its MIT parent with no git ancestry. AGPL-3.0: dsh-Go, Vega-Agent, dsharness-go.
- **Verified:** AntiGem's best fork derivative is Akash420421/Aura-NextGen-2 (3 stars, 190 commits ahead, custom glass/call/media, `com.aura.ai`); it is not an OriginOS base. Keep ADR-010 v2.0.9 baseline.
- **Assumed:** targetSdk 37 + jniLibs PRoot will run on Android 17/OriginOS 7; R-19 must prove it. `specialUse` FGS subtype and `:engine` split still need R-14/R-15.
- **Details:** [antigem-alternatives.md](01-references/antigem-alternatives.md), raw in `research/raw/antigem-alternatives/`.
