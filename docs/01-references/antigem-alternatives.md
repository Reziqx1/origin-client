# AntiGem alternatives and fork ecosystem

**Probe date:** 2026-12-26 (UTC)
**Method:** GitHub API metadata, README, Gradle, manifest, tree and compare calls via authenticated `gh api`. No app installed or run in this scan.
**Raw output:** `research/raw/antigem-alternatives/new-repos.tsv` (46 repos), `github-forks.tsv` (266 fork rows), `source-notes.txt`, `snapshot-date.txt`

> **Verified** = metadata/source read here. **Reported** = author README/source comment. **Assumed** = inference. This scan extends [android-clients.md](android-clients.md): 14 notable clients and 15 fork families are new or newly detailed. Stars are a point-in-time signal, not quality.

## 1. Headline findings

- **New top tier appears outside the earlier 43-repo snapshot.** nanoMuse (4,995), DSHA (4,053), Zhou-Shilin/Aether (824), woaiys3 (791), Soodok (645), plus notable VantaCode/Aharou/shiyi/pipkin. AntiGem (1,118) is now mid-pack.
- **No client in this scan explicitly targets OriginOS.** Eta and its forks target ColorOS/HyperOS/Xiaomi features (流体云, Live Updates, LSPosed/root). Island/live-status prior art found here is ColorOS/HyperOS and generic Android live notifications, not OriginOS 7.
- **Modern-targetSdk PRoot has shipping source precedents.** DSHA targetSdk 37, Aharou 35 and shiyi 36 put PRoot in `jniLibs` (legacy packaging or loader `mmap`). targetSdk 28 remains common but is no longer required merely for PRoot. Not yet run on our device; see R-19.
- **Best survival mechanics:** explicit `specialUse` FGS + subtype, watchdog/restart, persisted recovery and bounded dataSync only for transfers. VantaCode/Aharou source comments cite the Android 15+ `dataSync` 6 h/24 h cap.
- **Best trust mechanics:** risk-tiered approvals (once/chat/always), fail-closed command policy, two-step delete tokens, SAF tree grants, local loopback token auth, user handoff for passwords/CAPTCHA/OTP.
- **No client in this scan isolates the whole agent runtime.** Helpers are isolated (`:inference`, `:python`, `:browser`, `:shizuku`, virtual-screen modules). Our `:engine` split remains a differentiator and an R-15 gate.
- **Fork ecosystem is mostly mirrors.** 266 available forks across 15 parents; only a few diverge materially: Eta (28 forks), AndCode (30), Mobile-Harness (21), AiCode (18), AndroidHarness (18). AntiGem's 27 forks include two real derivatives (Aura-NextGen-2, Kirino) and mostly standalone mirrors.

## 2. Primary Android clients (ranked)

Non-fork repos and independent lineages only. Forks are in §4. `min/target (compile)` is SDK level. Existing profiles remain in [android-clients.md](android-clients.md).

| Client | Stars | License | Last push | SDK | Engine and Android patterns |
| --- | ---: | --- | --- | --- | --- |
| [dsh-Go](https://github.com/ccch1mneyyy/dsh-Go) | 79,114 | AGPL-3.0 | 2026-12-24 | 26/28 | Flutter; local Node DSH + remote relay; FGS, promoted live notification, vendor settings intents. |
| [nanoMuse](https://github.com/nano-muse/nanoMuse) | 4,995 | GPL-3.0-or-later | 2026-12-26 | 26/35 (36) | Multi-device agent; Alpine PRoot + relay; jobs, `remoteMessaging` FGS, risk approvals. |
| [DSHA](https://github.com/DSH-APP/DSHA) | 4,053 | MIT | 2026-11-27 | 30/37 | Ubuntu 24.04 proot/proroot + DSH; Java + WebView; specialUse/dataSync FGS + watchdog; recovery DSH; live activities. |
| [Eta](https://github.com/Mangi-11/Eta) | 3,887 | GPL-3.0 | 2026-12-26 | 34/37 | Native runtime + PRoot Alpine/Debian; specialUse FGS, promoted notification, accessibility, root/LSPosed. |
| [Mobile-Harness](https://github.com/techjarves/Mobile-Harness) | 1,142 | MIT | 2026-11-30 | 28/28, 36 Play (36) | PRoot Ubuntu; CLI drivers; specialUse FGS + wake lock + recovery screen. |
| [AntiGem](https://github.com/antigem/antigem) | 1,118 | GPL-3.0 | 2026-12-26 | 24/28 (37) | Termux + Go bridge + CLIs; Compose IDE; default process; fork base (v2.0.9). |
| [Aether (扶摇)](https://github.com/Zhou-Shilin/Aether) | 824 | GPL-3.0 | 2026-12-26 | 26/28 (36) | Pi kernel + Alpine VM; iOS/Mac too; dataSync FGS; accessibility, Shizuku/Termux. |
| [deepseek-harness-android-app](https://github.com/woaiys3/deepseek-harness-android-app) | 791 | MIT | 2026-11-29 | 24/28 | Node 26 + DSH + WebView shell; non-Gradle build; dataSync FGS; `:browser`; token loopback services. |
| [Local-Android](https://github.com/Soodok/Deepseek-Harness-Local-Android) | 645 | MIT | 2026-12-20 | 26/28 (36) | `dsh_alpine` loader + Alpine/Ubuntu; EngineService specialUse; extension center; very broad permissions. |
| [AndCode](https://github.com/yuga-hashimoto/and-code) | 621 | MIT | 2026-12-26 | 26/35–36 (36) | PRoot + CLIs/Codex app-server; 3 specialUse FGS, wake renewal, notification approvals. |
| [AiCode](https://github.com/jieapi/AiCode) | 557 | GPL-3.0 | 2026-12-26 | 26/28 (36) | Alpine PRoot + editor; keepalive, notification approvals; optional Shizuku. |
| [sorsama/deepseek-harness-mobile](https://github.com/sorsama/deepseek-harness-mobile) | 449 | MIT | 2026-12-25 | n/a | LAN companion for DSH; not a local engine. |
| [zafiro](https://github.com/niki914/zafiro) | 449 | MIT | 2026-12-25 | 26/34 (37) | Native Okia loop + Python/termux; specialUse runtime, resident approvals, `:python`. |
| [AndroidHarness](https://github.com/Sanuu7/AndroidHarness) | 387 | MIT | 2026-12-22 | 26/36 (37) | Native loop + Termux; specialUse FGS, RemoteInput approvals; Shizuku/ADB. |
| [opencode-mobile-next](https://github.com/Eslamasabry/opencode-mobile-next) | 262 | MIT | 2026-12-23 | 26/36 (37.1) | Ubuntu + OpenCode 2/Claude/Codex; dataSync+shortService receipts, timeout pause; widgets. |
| [cl0udly-mobile](https://github.com/mistqkw/cl0udly-mobile) | 171 | GPL-3.0 | 2026-12-24 | 26/28 (37) | PRoot Ubuntu + OpenCode server; FGS, live card, lock-screen approval actions. |
| [aether](https://github.com/aether-aiagent/aether) | 68 | MIT | 2026-12-24 | 26/36 (37) | Standalone Android agent; native loop, Alpine/PRoot, Shizuku. Distinct from Aether 扶摇. |
| [Vega-Agent](https://github.com/Vegxz/Vega-Agent) | 68 | AGPL-3.0 | 2026-09-21 | 23/35 (35) | Native Kotlin BYOK loop, no PRoot; dataSync FGS + wake lock; Keystore. |
| [deepseek-harness-mobile (yukiykchen)](https://github.com/yukiykchen/deepseek-harness-mobile) | 59 | NOASSERTION (no licence file detected) | 2026-11-12 | n/a | Local DSH + remote DSH web client; Kotlin; do not reuse code. |
| [pi-android](https://github.com/heikeyangle-code/pi-android) | 56 | Proprietary | 2026-12-26 | 26/28 and 36 (37.1) | Pi SDK + Ubuntu/Termux; FGS, wake lease, crash recovery, OEM guidance. |
| [shiyi-agent](https://github.com/JIUSIS/shiyi-agent) | 49 | GPL-3.0 | 2026-10-15 | Flutter default/36 (36) | Flutter dual engine (local/DSH) + Alpine PRoot in jniLibs; dataSync FGS. |
| [AiVerse](https://github.com/yhdmgf/AiVerse) | 47 | GPL-3.0 | 2026-12-26 | 26/— (36) | Alpine + SSH; BYOK; subagents, browser, checkpoints. |
| [Aharou](https://github.com/520huxiangli/Aharou) | 41 | GPL-3.0 | 2026-12-26 | 26/35 (36) | AiCode-derived PRoot Alpine + shadow screen; 13 specialUse FGS; broad permissions. |
| [VantaCode](https://github.com/Hye-steam/VantaCode) | 37 | GPL-3.0 | 2026-12-26 | 26/28 (36) | AiCode-derived; PRoot in jniLibs; teams, plugins, skill market; 2 dataSync FGS. |
| [dsh-mobile](https://github.com/Thanksgiver233/dsh-mobile) | 36 | MIT | 2026-08-17 | 26/34 (34) | Claims bundled Node/DSH; dataSync FGS; one-day repo, unproven. |
| [dsharness-go](https://github.com/mionio233-collab/dsharness-go) | 30 | AGPL-3.0 | 2026-12-25 | 26/36 (36) | Android+iOS monorepo; local models, phone control; dataSync/mediaProjection FGS. |
| [deepcode-lab](https://github.com/deepcode-lab/deepseek-harness-mobile) | 30 | MIT | 2026-08-18 | — | Termux + PRoot Ubuntu; linker reroute patch; dated. |
| [pocket-pi](https://github.com/CelestialCreator/pocket-pi) | 28 | MIT file, NOASSERTION metadata | 2026-05-14 | 24/28 (34) | Pi RPC + Termux bootstrap + WebView; dataSync FGS; stale. |
| [Aroxagent](https://github.com/Ultra-Guru/Aroxagent) | 27 | Custom UGRL | 2026-12-19 | 26/28 (36) | PRoot Ubuntu + 313 tools; specialUse FGS; broad permissions; restricted licence. |
| [andmx](https://github.com/shiaho777/andmx) | 18 | Apache-2.0 | 2026-12-26 | 26/34 (34) | Native loop + Alpine/PTY; permission policy. |
| [pipkin](https://github.com/jeph/pipkin) | 17 | MIT | 2026-12-23 | 29/37 (37.2) | Compose frontend + Termux-hosted Pi; specialUse FGS, `:inference`; Play build. |
| [phonecode](https://github.com/dttdrv/phonecode) | 14 | Apache-2.0 | 2026-10-24 | 26/36 (37) | Native Zig runtime `libmisul.so`; PRoot debug; planned `:qemu`. |

**Tail (< 10 stars):** prior tail in [android-clients.md](android-clients.md) §1 remains. New notable tails: `muzhou07/DroidAgent` (8, MIT, native loop), `Demonic1594/and-code` (7, MIT fork), `ManiTheFerfri/OpenVibe` (6), `huliaiya/huliCode` (3, AiCode fork), `HaizhuAI/HaizhuCode` (3, opencode-mobile-next rebuild), `Akash420421/Aura-NextGen-2` (3, AntiGem fork), `primeASHURA/Ashura-Agent` (4), `xnylh502/AndroidAssistant` (3), `uamo11/yCodeIAs` (3, abandoned), `Qiyuanqiii/aah-studio` (2), `Unfayd/Embersmith` (2), `wrusbi/aether` (2), `Kyrope01/AndroidHarness-Remastered` (2), plus 0–1 star experiments and mirrors.

**Excluded as not coding-agent clients:** see §5.6.

## 3. New notable alternatives in depth

### 3.1 DSHA (4,053, MIT, Java)
- **Verified:** `minSdk 30 / targetSdk 37`, compileSdk 37, versionCode 357, versionName `0.2.2-20261111.0200-dsh0.2.2-rc.1`; `jniLibs.useLegacyPackaging = true` with `libproot.so` + `libprootloader.so`; 6,910 files.
- **Verified:** Bundles Ubuntu 24.04 arm64, Node 24, pnpm 10.34.5, DSH 0.2.2-rc.1, mobile Web UI; proot default, proroot optional; offline rootfs; `apt`, PTY, native modules.
- **Verified:** FGS types: 3 `specialUse`, 3 `dataSync`, 1 `connectedDevice`, 1 combined `specialUse|connectedDevice`; services include `AssistantService`, `TerminalRuntimeService`, `RecoveryService`, `DownloadService`, `DataProtectionService`, update services; only `:shizuku` is a separate process.
- **Verified:** 25 permissions including accessibility, `MANAGE_EXTERNAL_STORAGE`, `WRITE_SECURE_SETTINGS`, overlay, promoted notifications, install packages, boot, wake, location, mic; `allowBackup=true`, cleartext traffic allowed; several exported activities.
- **Reported:** Recovery features: watchdog restarts web process, slow-start hysteresis, per-component self-check/repair, independent recovery DSH, managed-update trial run/rollback.
- **Reported:** Security model: SAF per-tree grants with local write switches; two-step `rm` with 60 s token and >500-child precheck; fail-closed policy hooks for bash delete/opaque commands and overwrites; loopback token auth; known gap: upstream `apply_patch` not wrapped.
- **Take:** strong reference for recovery/self-check, SAF bridge, destructive-action tokens and live activities. Reject as fork base: Java/WebView monolith, huge permission/privilege surface (`:shizuku`, ADB, root, accessibility, virtual screen), backup/cleartext flags.

### 3.2 nanoMuse (4,995, GPL-3.0-or-later, Kotlin)
- **Verified:** `minSdk 26 / targetSdk 35`, compileSdk 36, versionCode 59 / 1.0.12; PRoot built by `deps/build_proot.sh`; Alpine minirootfs; asset extraction enabled.
- **Verified:** Repo contains Android, desktop, web, relay and harness; multi-device routing. **Reported:** Android app derives from OpenMinis 1.13 (GPL-3.0) and targets multi-device personal use.
- **Verified:** `allowBackup=false`; wide permission set (accessibility, notification listener, MANAGE_EXTERNAL_STORAGE, overlay, contacts/calendar/location/camera/mic, battery exemption, install packages, boot, exact alarm, promoted notifications).
- **Verified:** FGS types only `mediaPlayback` and `remoteMessaging` (HubService); jobs/receivers for goals, feed, check-ins, Hands pairing.
- **Reported:** "Asks first" risk approvals with once/chat/always memory; passwords and CAPTCHA handed to the user; "keeps going" goals/routines while app closed; 32 model providers plus relay allowance.
- **Take:** best public reference for human-in-the-loop approvals, credential handoff and scheduled/background goals. Reject scope: multi-platform relay, accessibility/notification-listener Hands, wide personal-data permissions, huge codebase. GPL-compatible but far from our fork.

### 3.3 Aether / 扶摇 (824, GPL-3.0, Kotlin)
- **Verified:** package `com.baimoqilin.aether`; `minSdk 26 / targetSdk 28` (comment: execve from app storage blocked at target ≥29), compileSdk 36, versionCode 12; Android + iOS/Mac shared tree.
- **Verified:** Built on Pi framework; bundled Alpine VM; extension system (MCP adapter, subagents, web access, native mods); SAF provider "Aether (Alpine)"; optional Shizuku and Termux.
- **Verified:** One `dataSync` FGS `AetherForegroundService`; accessibility service `PhoneUseAccessibilityService`; permissions include accessibility, boot, exact alarm, install packages, cross-user interaction; `allowBackup=true`, cleartext allowed.
- **Take:** study Pi extension model and SAF Alpine provider. Reject targetSdk 28 pin, accessibility/Shizuku surface, multi-platform scope. Do not confuse with 68-star `aether-aiagent/aether` (different repo), or `wrusbi/aether` (fork of the latter).

### 3.4 deepseek-harness-android-app (791, MIT, Java)
- **Verified:** package `com.deepseek.harness`, `minSdk 24 / targetSdk 28`, versionCode 58 / 2.0; **no Gradle**; `build.sh` uses aapt/javac/d8/zipalign/apksigner; `release.jks` excluded.
- **Verified:** Manifest permissions include all-files access, overlay, write settings, usage stats, install packages, battery exemption, notifications, Shizuku provider; one `dataSync` FGS.
- **Reported:** Payload = Node 26 bionic runtime + patched DSH; browser runs in separate `:browser` process; 4 loopback services require token auth; virtual-screen jar SHA-256 checked; `targetSdk` must stay 28 for node exec from filesDir; Shizuku/root optional with per-call approval; accessibility screen helper.
- **Take:** good patterns: separate browser process, loopback auth, evidence-style tool responses. Reject build system, targetSdk 28, broad privileged tooling, no-Gradle release pipeline.

### 3.5 Soodok Local-Android (645, MIT, Kotlin)
- **Verified:** `app.dsh.mobile`; `minSdk 26 / targetSdk 28` (W^X comment), compileSdk 36, versionCode 594 / `1.6.0-beta.219`; `libdsh_alpine.so` loader + rebuilt 16 KB-aligned `libtermux.so`.
- **Verified:** 142 KB manifest, 49 components, wide platform permissions (accessibility, MANAGE_EXTERNAL_STORAGE, overlay, WRITE_SECURE_SETTINGS, promoted notifications, query-all, install packages, boot, wake, camera/mic/location); `allowBackup=false`, legacy external storage; no custom process split.
- **Verified:** FGS: `EngineService` specialUse (explicit subtype), `PetOverlayService` specialUse, 3 dataSync download/update services; receivers for reminders, geofence, NFC, boot; accessibility service.
- **Reported:** Custom `dsh_alpine` loader claims 8–14× proot speed and ~30× file IO over proot; extension center with 20 toolchains incl. on-phone Java/Android builds; local llama.cpp; three privilege modes; accessibility memory v2.
- **Reported boundaries:** Linux is not a security sandbox; force-stop/battery/vendor/reboot can interrupt tasks; ungrantable permissions return `user_confirmation_required`.
- **Take:** study specialUse engine service, explicit subtype, runtime/extension packaging and candid limits. Reject targetSdk 28, broad permissions/privilege modes, pet overlay scope.

### 3.6 VantaCode (37, GPL-3.0, Kotlin)
- **Verified:** independent repo, modified fork of AiCode; package `com.vantacode`, `minSdk 26 / targetSdk 28`, compileSdk 36; PRoot now in `jniLibs` with `useLegacyPackaging = true`.
- **Verified source comment:** targetSdk 28 blockers are **not** PRoot: external workspace direct `/storage` access needs `MANAGE_EXTERNAL_STORAGE` on 29+, and `TerminalKeepaliveService` dataSync hits 24 h/6 h limit on 35; plan is `specialUse` with `onTimeout`.
- **Verified:** 2 `dataSync` FGS, `:crash`, `allowBackup=false`, cleartext allowed; permissions include audio, promoted notifications, install packages, battery exemption, overlay.
- **Reported:** Teams orchestration (`task(team=...)`), plugin manager, online skill market, parallel subagents, background terminal, optional Shizuku per-call approval; BUILD/PLAN/AUTO modes.
- **Take:** confirms our targetSdk upgrade plan; study teams/plugin UI only. Not fork base.

### 3.7 Aharou (41, GPL-3.0, Kotlin)
- **Verified:** independent repo, README says based on AiCode with NOTICE; `com.aharou.agent`, `minSdk 26 / targetSdk 35`, compileSdk 36; commit-count versionCode.
- **Verified source comment:** raised target 28→35 after PRoot moved to `jniLibs` (`nativeLibraryDir`); proot loader maps guest ELF with `mmap(PROT_EXEC)` so guest binaries avoid kernel execve/W^X; Android 15 dataSync cap handled by 13 `specialUse` FGS + `onTimeout`; no Play because `MANAGE_EXTERNAL_STORAGE`/`QUERY_ALL_PACKAGES`.
- **Verified:** FGS: 13 specialUse, 1 dataSync, 1 microphone; `:crash`; `allowBackup=false`, cleartext allowed; accessibility service; very broad permissions (SMS, call log, contacts, location, notification listener, VPN, camera, usage stats, overlay, write settings, install packages).
- **Reported:** shadow screen/live execution panel, shadow-screen activity, MCP/skills/subagents, remote SSH, config channel writes require approval/audit/revert.
- **Take:** key precedent for modern targetSdk + PRoot loader, `specialUse` migration and `onTimeout`. Reject permission/feature sprawl.

### 3.8 shiyi-agent (49, GPL-3.0, Dart/Flutter)
- **Verified:** `com.shiyi.agent`, compileSdk 36, `targetSdk 36`, versionCode 36 / 2.6.11; `jniLibs.useLegacyPackaging = true` so proot loader extracts to `nativeLibraryDir`; Alpine minirootfs ~3.9 MB; last push 2026-10-15 (quiet).
- **Verified:** one `dataSync` FGS; cleartext allowed; permissions: MANAGE_EXTERNAL_STORAGE, camera, read media, install packages, notifications; default `allowBackup`.
- **Reported:** dual engine (ShiYi local engine or DeepSeek Harness), long-term memory, skills, subagents, multi-agent group chat, Windows desktop, Apple-HIG-style glass UI; source comment says old targetSdk 27 workaround dropped after proot/Alpine + KernelSU sepolicy.
- **Take:** second modern-targetSdk precedent; stable UI ideas for glass/workbench. Not fork base (Flutter, GPL, stale, broad storage).

### 3.9 Vega-Agent (68, AGPL-3.0, Kotlin)
- **Verified:** `github.vega.agent`; `minSdk 23 / targetSdk 35`, compileSdk 35, versionCode 17 / 1.1.0; native views, no Jetpack; no PRoot/native runtime observed; 1 `dataSync` AgentService, wake lock, battery exemption, MANAGE_EXTERNAL_STORAGE; `allowBackup=false`, cleartext + legacy storage allowed.
- **Reported:** BYOK agent loop with key router (up to 50 keys), Keystore + AES-256-GCM, file tools, web search/browse, skills, Automatic/Planning/Accepting modes, Persian/English.
- **Take:** native-loop alternative and Keystore/execution modes reference. AGPL: no code reuse. Last push 2026-09-21; quiet.

### 3.10 Aroxagent (27, custom UGRL, Kotlin)
- **Verified:** `com.apex.agent` (namespace `com.arox.agent`); `minSdk 26 / targetSdk 28` (SELinux/W^X comment), compileSdk 36; PRoot binaries/rootfs in jniLibs; `allowBackup=true`; specialUse FGS; permissions include SMS, contacts, calendar, overlay, write settings, MANAGE_EXTERNAL_STORAGE, battery exemption, boot, wake.
- **Verified:** LICENSE is **Ultra-Guru Restricted License v1.0**, not OSI open source: personal learning/security research only; no redistribution, commercial use or derivatives; declares MITM/CA injection/SSL-pinning bypass/APK repackaging/Frida/LSPosed/root escalation. GitHub reports `NOASSERTION`.
- **Reported:** 313 static tools (79 core), PRoot Ubuntu 24.04, root→Shizuku→shell chain, MCP/skills/market/plugins, browser automation, semantic memory.
- **Take:** reject entirely for reuse; security-sensitive attack tooling and restrictive licence. No patterns needed.

### 3.11 pocket-pi (28, MIT file, Kotlin; stale)
- **Verified:** `com.zosma.pocketpi` namespace but `applicationId = "com.termux"` to reuse Termux bootstrap; `minSdk 24 / targetSdk 28`, compileSdk 34, versionCode 6 / 0.4.0; last push 2026-05-14.
- **Verified:** FGS dataSync/location/camera/microphone; accessibility + notification listener; wide permissions incl. camera, mic, location, read media, battery exemption, wake; `allowBackup=false`.
- **Reported:** Compose WebView + service supervising `pi --mode rpc` and dashboard Node server; bootstrap 3–5 min; local HTTP bridge `127.0.0.1:9998` with per-launch bearer token (0600 file); phone tools via bridge.
- **Take:** study per-launch local token, not app-id hijack or stale Termux runtime. Licence: LICENSE file reads MIT, GitHub metadata says NOASSERTION; resolve before any reuse.

### 3.12 dsharness-go (30, AGPL-3.0, Swift/Kotlin)
- **Verified:** `io.github.hakunm.deepseekharness`; `minSdk 26 / targetSdk 36`, compileSdk 36, versionCode 10012 / 1.0.12; Android + iOS Swift app + desktop pairing; `allowBackup=false`, cleartext allowed.
- **Verified:** FGS `dataSync` + `mediaProjection`; accessibility; INTERNET, network, notifications only.
- **Reported:** local language/image/vision models; phone control with passwords/OTP/payment blocked and handed back; 3-state floating "Control Island" capsule/card/edge ball; AGSL RuntimeShader glass on Android 13+, RenderEffect fallback; remote DSH task approval.
- **Take:** study glass rendering tiers, floating capsule and blocked-secret handoff. AGPL: no code reuse. Scope (phone control, local models, iOS) too wide.

### 3.13 dsh-mobile (36, MIT, Kotlin)
- **Verified:** `com.deepseek.dshmobile`; `minSdk 26 / targetSdk 34`, compileSdk 34, versionCode 1 / 0.1.0; created and last pushed 2026-08-17; one `dataSync` FGS; `allowBackup=true`, cleartext allowed.
- **Reported:** Kotlin + Compose + Hilt + Room, embedded Node arm64 + dsh CLI, plugin market, FGS engine keepalive.
- **Take:** 36 stars do not reflect maturity; 57 files, single-day repo. Treat as abandoned/unverified.

### 3.14 pipkin (17, MIT, Kotlin/TypeScript)
- **Verified:** `io.jeph.pipkin`; `minSdk 29 / targetSdk 37`, compileSdk 37.2, NDK 30.0.16248370, arm64-v8a/x86_64; Play + GitHub releases; `allowBackup=false`.
- **Verified:** `AgentService` `specialUse` FGS with explicit `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`; `InferenceService` in dedicated `:inference` process; `REQUEST_DELETE_PACKAGES`, wake lock, battery exemption, notifications; optional OpenCL native library.
- **Reported:** Requires Termux installed (F-Droid/Play); agent, files, git, terminals live in Termux; TypeScript host bundle injected; Pi ecosystem; native Compose UI (no WebView), tree-sitter, diff viewer, split panes; background completion/answer notification.
- **Take:** strong modern baseline and `specialUse` subtype wording; `:inference` is good helper isolation precedent. Not standalone (Termux dependency), so not a fork base.

## 4. Fork ecosystem

### 4.1 Families (15 parents, 266 available forks)

| Parent | Forks | Real divergence and active forks |
| --- | ---: | --- |
| yuga-hashimoto/and-code | 30 | **Demonic1594/and-code** (7 stars, 471 ahead/76 behind, active 2026-12-25; docs/FEATURES.md, UI/voice/git/browser devtools); TariffiaCode (older); rest mirrors. |
| Mangi-11/Eta | 28 | **y2485871697/Eta 代鱼** (71, 1430 ahead/410 behind, last 2026-10-15, minSdk 34); **Oo0520/Eta-por** (49, 283 ahead, last 2026-11-09, ColorOS 流体云/悬浮胶囊, virtual-screen floating window, parallel subagents); **mariusarva/Eta** (16, CI fork release); **Sam-Fic/EtaExpressive** (15, 2459 ahead/410 behind, M3 Expressive UI, MCP auto-config, local skills, active 2026-12-25); **Time-IU/Eta** (10); **Z1og/Eta2** (5, stability/memory/context fixes, reverse skills); **icexxl/EtaX** (2, Stellar Shizuku virtual screen `:vscreen-core`, OpenClaw `:openclaw-core`, FCM wake, Miuix glass, Live Updates/流体云); many 1-star personal forks. |
| antigem/antigem | 27 | **Akash420421/Aura-NextGen-2** (3, 190 ahead/30 behind, package `com.aura.ai`, Aura Frost glass, call/video/media features, v2.4.57 active 2026-12-25); **Megu-Xm1kah/kirino-moe** (1, 970 ahead/232 behind, trimmed fork, cross-agent MCP orchestration, Teams workspace, CLI updater, active 2026-12-26); rest mostly standalone-branch mirrors. |
| Eslamasabry/opencode-mobile-next | 27 | No noted divergent GitHub fork; off-GitHub rebuild **HaizhuAI/HaizhuCode** (3, MIT, ~1.9 GB repo, security/CTF kernel + 6 agents + skill packs/MCP, active 2026-12-06). Rest mirrors. |
| sorsama/deepseek-harness-mobile | 24 | Remote-companion mirrors only; 1-star forks. |
| techjarves/Mobile-Harness | 21 | **taezeem14/Mobile-Harness** (2, 5 ahead/104 behind); **tiendk195/MT-Dev-Kit** (1, 65 ahead; personal rebrand `com.mt.devkit`, Vietnamese UI, theme library, voice input); **SleepinDevil/Mobile-Harness-Qwen-Code** (1, 32 ahead/24 behind; Qwen Code fourth driver + checksum runtime bundles); rest mirrors. |
| mistqkw/cl0udly-mobile | 20 | **spartaque12/opencode-mobile** (1, 28 ahead; active 2026-12-25; "full OpenCode server inside phone", skills/phone tools; README inherited cl0udly); rest mirrors. |
| jieapi/AiCode | 18 | **huliaiya/huliCode** (3, GitHub fork, 165 ahead/46 behind, active 2026-12-26, `com.hulicode`, targetSdk 28 still, AI group chat, plugins preview, MCP, push notifications, Shizuku backend); Rely-xcy/AiCove (1); plus off-GitHub derivatives VantaCode/Aharou. |
| Sanuu7/AndroidHarness | 18 | **Kyrope01/AndroidHarness-Remastered** (2, 72 ahead/32 behind, chat sync, unified chat/code workspaces); 1-star mirrors. |
| niki914/zafiro | 15 | **zuher5/zafiro5** (1; M3E, Shizuku, root optional); agentic-nexus/Zafar/etc mirrors. |
| yhdmgf/AiVerse | 13 | 1-star forks (SayOK520, fuad-ibrahimzade). |
| heikeyangle-code/pi-android | 11 | **fuad-ibrahimzade/pi-android** (1, description says MIT; parent is proprietary personal-use → do not treat as MIT). |
| aether-aiagent/aether | 10 | **wrusbi/aether** (2, GPL-3.0, no common git ancestor with parent; active 2 days only). |
| shiaho777/andmx | 3 | Mirrors. |
| deepcode-lab/deepseek-harness-mobile | 1 | Mirror. |

Four fork names returned API 404/private and are not in `github-forks.tsv`: `BLACK-BIRTHDAY/Eta`, `memoiswhyk-hub/aether`, `yooma1/Eta666`, `zzChumo/deepseek-harness-connect`.

### 4.2 Starred forks and rebuilds (≥2 stars)

| Fork | Stars | Licence | Parent | Delta vs parent |
| --- | ---: | --- | --- | --- |
| y2485871697/Eta (代鱼) | 71 | NOASSERTION | Eta | 1430 ahead / 410 behind; ColorOS/HyperOS assistant integrations, own model config, Linux/Alpine, GUI agent; last push 2026-10-15. |
| Oo0520/Eta-por | 49 | NOASSERTION | Eta | 283 ahead; ColorOS 流体云/floating capsule, virtual screen floating window, parallel subagents, cascade gestures; last 2026-11-09. |
| mariusarva/Eta | 16 | GPL-3.0 | Eta | 345 ahead; fork release CI, UI tweaks; active 2026-12-24. |
| Sam-Fic/EtaExpressive | 15 | GPL-3.0 | Eta | 2459 ahead; full M3 Expressive redesign, MCP auto-config, local skill install, proactive scheduler; active 2026-12-25. |
| Time-IU/Eta | 10 | GPL-3.0 | Eta | Starred fork; last push 2026-12-07; not deeply inspected. |
| Demonic1594/and-code | 7 | MIT | AndCode | 471 ahead; fork-specific features/docs, active 2026-12-25. |
| Z1og/Eta2 | 5 | NOASSERTION | Eta | 145 ahead; stability, memory/context size, reverse-agent skills; last 2026-10-24. |
| huliaiya/huliCode | 3 | GPL-3.0 | AiCode | 165 ahead; AI group chat, plugin preview, MCP, push channels, SSH, Shizuku; active 2026-12-26. |
| HaizhuAI/HaizhuCode | 3 | MIT | opencode-mobile-next (rebuilt; not a GitHub fork) | Security/CTF workbench, six agents, skill packs, MCP registry, Claude-like theme; last 2026-12-06. |
| Akash420421/Aura-NextGen-2 | 3 | GPL-3.0 | AntiGem | 190 ahead; Aura rebrand, glass UI, call/video/media features; active 2026-12-25. |
| icexxl/EtaX | 2 | GPL-3.0 | Eta | 47 ahead / 48 behind; Stellar Shizuku virtual screen, OpenClaw, FCM wake, Miuix glass; last 2026-12-19. |
| wrusbi/aether | 2 | GPL-3.0 | aether-aiagent/aether | No common git ancestor; brief active Nov 2026. |
| taezeem14/Mobile-Harness | 2 | MIT | Mobile-Harness | 5 ahead / 104 behind; mirror-like. |
| Kyrope01/AndroidHarness-Remastered | 2 | MIT | AndroidHarness | 72 ahead; chat sync, unified conversation/workspace model. |
| shan978/antigem | 2 | GPL-3.0 | AntiGem | Standalone mirror; last 2026-11-22. |
| Zmin2003/antigem | 2 | GPL-3.0 | AntiGem | Standalone mirror; last 2026-12-01. |
| sunbiz1024/fuck-andes | 2 | NOASSERTION | Eta | Personal fork; last 2026-03-28. |

Off-GitHub derivatives also matter: **VantaCode** (37) and **Aharou** (41) are AiCode-based independent repos; **QyroCode** (1, `iammayush-dev/QyroCode`, GPL-3.0) is a non-fork AntiGem derivative with LiteRT-LM; **TealForge** and **humanitysahil0-ai/antigem** (1 star each) are low-star AntiGem clones whose descriptions add DeepSeek Harness.

### 4.3 AntiGem fork verdict

- **Aura-NextGen-2** is the strongest AntiGem derivative: active, custom glass UI, own package `com.aura.ai`, 190 commits ahead. But it adds consumer call/media features and keeps the upstream README; it does not target OriginOS, and its diff is not a clean base for our fork. **Do not switch fork base.**
- **Kirino-moe** is a trimmed AntiGem fork with useful ideas (team workspace, cross-agent MCP, CLI updater). It is 1-star and 970 commits ahead with a custom branch; cherry-pick ideas only after v2.0.9 import review.
- **QyroCode** (local LiteRT-LM) and **TealForge** (DeepSeek Harness) are small experiments; no production signals.
- **Most AntiGem forks are standalone-branch mirrors.** Our ADR-010 baseline `v2.0.9` is unaffected.

## 5. Cross-cutting findings

### 5.1 Target SDK and PRoot

- **Verified (source):** targetSdk 28 remains common: dsh-Go, pi-android default variant, cl0udly-mobile, VantaCode, huliCode, Soodok, pocket-pi, Aroxagent, Zhou-Shilin/Aether, woaiys3, AntiGem, Mobile-Harness default build. Source comments/READMEs cite app-data exec/W^X, Node from filesDir and Termux/PRoot.
- **Verified (source) modern counterexamples:** DSHA targetSdk 37 with `useLegacyPackaging` + `libprootloader`; Aharou 35 with PRoot loader in jniLibs (`mmap(PROT_EXEC)` avoids guest execve); shiyi 36 with legacy packaging extracting proot loader; pipkin 37 (Play build); nanoMuse 35; Eta 37; AndCode 35/36; dsharness-go 36; AndroidHarness 36; opencode-mobile-next 36; aether-aiagent 36; zafiro 34; Vega 35.
- **Verified (source comments):** VantaCode/huliCode say PRoot is no longer the targetSdk blocker; remaining blockers are external storage semantics and `dataSync` FGS limits. Aharou says Android 15 `dataSync` cap forced `specialUse`/`onTimeout`.
- **Assumed:** a targetSdk 37 fork can keep a Linux runtime on Android 17 via jniLibs loader, but must verify on iQOO I2221 and OriginOS 7 (R-19).

### 5.2 Survival and background

- **Verified (source) FGS use:** `specialUse` carries long-running engine/agent services in DSHA, Aharou (13 services), Soodok (`EngineService` with explicit subtype), pipkin (`AgentService` subtype), Eta, Mobile-Harness, AndCode, zafiro, AndroidHarness and phonecode. `dataSync` appears for downloads/transfers and legacy keepalive (VantaCode, shiyi, Aether, Vega, dsharness-go, woaiys3, DSHA downloads). VantaCode comments that its dataSync keepalive hits the Android 15 6 h/24 h cap and plans `specialUse` + `onTimeout`.
- **Verified process isolation is for helpers:** pipkin `:inference`, woaiys3 `:browser`, DSHA `:shizuku`, zafiro `:python`, phonecode planned `:qemu`, opencode-mobile-next isolated PDF, EtaX `:openclaw-core`/`:vscreen-core`.
- **Verified recovery/keepalive:** DSHA watchdog + self-check + recovery DSH + managed-update trial; nanoMuse scheduled jobs/goals; pipkin explicit FGS subtype; opencode-mobile-next start receipts + save-pause; AndCode/AiCode bounded wake renewal; pi-android bounded crash recovery.
- **Reject:** silent-audio/background-location tricks (dsh-Go), unapproved overlays, unbounded restart loops, `dataSync` for hours-long agent runs.

### 5.3 Approval, trust and security

- **Adopt patterns:** risk-tier approvals remembered once/chat/always (nanoMuse); fail-closed policy + two-step destructive tokens + SAF directory grants (DSHA); blocked password/OTP/payment handoff (dsharness-go); per-launch loopback bearer tokens (pocket-pi, woaiys3); explicit `user_confirmation_required` instead of pretending success (Soodok); native confirmation cards for extension UI (pipkin); BUILD/PLAN/AUTO modes with per-call Shizuku approval (AiCode/VantaCode/Aharou/huliCode).
- **Reject patterns:** accessibility/Shizuku/root/ADB as default or advertised core (DSHA, nanoMuse, Aharou, Soodok, Aroxagent, Eta family); `allowBackup=true` on sensitive sessions (DSHA, Aether, Aroxagent, dsh-mobile); cleartext traffic (DSHA, Aether, VantaCode, Aharou, shiyi, Vega, dsharness-go, dsh-mobile); lock-screen approval actions (cl0udly); auto-approve defaults.
- **Verified security red flags:** Aroxagent ships MITM/Frida/SSL-bypass/repackaging and a no-redistribution licence. Soodok warns its Linux is not a security sandbox. DSHA warns same-UID code is not isolated and `apply_patch` sits outside its guard.

### 5.4 UI, glass and Island prior art

- **Verified (source/README):** Eta family uses Miuix glass components; EtaX and Oo0520 add 流体云/floating capsule/live updates (ColorOS/HyperOS-oriented); Sam-Fic does M3 Expressive; Aura does "Aura Frost" glass; shiyi uses Apple-HIG-style glass; dsharness-go implements AGSL RuntimeShader glass tiers + 3-state floating Control Island; DSHA advertises task status on the island/live activities; dsh-Go uses promoted ongoing live notification + vivo settings intents.
- **Assumed:** none of these explicitly integrates with OriginOS 7 Island or uses vivo-only surfaces. Our OriginOS-exclusive Island/glass direction remains open ground; validate generic Android live-update path in R-01, do not assume ColorOS/HyperOS hooks work on OriginOS.

### 5.5 Licensing and provenance

- **GPL-3.0 / GPL-3.0-or-later:** AntiGem, Eta (upstream), AiCode, cl0udly-mobile, AiVerse, nanoMuse, Zhou-Shilin/Aether, shiyi-agent, VantaCode, Aharou, huliCode, Aura-NextGen-2, etc. Code can be reused in our GPLv3 fork only with notices/source compliance.
- **MIT:** DSHA, woaiys3, Soodok Local-Android, AndCode, zafiro, AndroidHarness, opencode-mobile-next, aether-aiagent/aether, pipkin, dsh-mobile, HaizhuCode, MT-Dev-Kit, Qwen-Code fork, Demonic1594 fork, etc. Reuse with copyright/licence notice.
- **AGPL-3.0 (no code copy without network-source obligations):** dsh-Go, Vega-Agent, dsharness-go.
- **Custom / unclear:** Aroxagent UGRL (no redistribution/derivatives/commercial); pi-android proprietary personal-use (its "MIT" fork is not credible); y248/Oo0520/Z1og Eta forks report NOASSERTION despite GPL-3.0 upstream; pocket-pi LICENSE file is MIT but GitHub metadata reports NOASSERTION; wrusbi/aether reports GPL-3.0 against MIT parent and has no common git ancestor; yukiykchen/deepseek-harness-mobile reports NOASSERTION with no licence file detected in the prior scan.
- **Verified hygiene warning:** VantaCode README documents a closed-source commercial app reusing its GPL code/assets without notices. Keep our NOTICE/source publication exact.

### 5.6 Scope exclusions (adjacent, not on-device coding clients)

| Repo | Stars | Reason excluded |
| --- | ---: | --- |
| AAswordman/Operit | 10,442 | General Android AI agent/chat, not coding-agent client; NOASSERTION. |
| yetone/alma | 5,815 | GUI client for `herdr` across desktop/mobile, created 2026-12-24; MIT but not a local coding engine. |
| aidanpark/openclaw-android | 1,841 | Runs OpenClaw on Android, MIT; general assistant runtime, not coding IDE. |
| SimonSchubert/omalauncher | 1,724 | Agentic launcher / Arch without root; NOASSERTION. |
| JMAN730/opendroid | 1,383 | General accessibility-driven screen agent; NOASSERTION. |
| OrchestratorInc/agent-orchestrator | 16,209 | Desktop orchestrator with phone companions; Apache-2.0. |
| Yhoanes/deepseek-android | 14 | Python/native ARM64 DSH APK, no Gradle/PRoot; NOASSERTION; interesting but unverified experiment. |
| rabee-elkholy/android-agent-harness | 8 | Developer workflow harness for Android projects; Python CLI, not a client app. |

## 6. Implications for Origin Client

- **Keep ADR-010 baseline: AntiGem v2.0.9.** No new client beats it as a fork base for an OriginOS-exclusive coding workspace: newer leaders are multi-platform or WebView monoliths, tied to DeepSeek/Pi/Eta runtimes, or carry broad privilege/permission surfaces.
- **Fold modern targetSdk PRoot into M1/R-19.** Test `jniLibs` PRoot loader with `useLegacyPackaging` / `mmap(PROT_EXEC)` at targetSdk 37 on Android 17/OriginOS 7; do not pin targetSdk 28.
- **Use `specialUse` FGS with explicit subtype for long runs; use `dataSync` only for bounded transfers.** Add `onTimeout` handling and persisted pause reason. R-14 still decides the exact production type.
- **Keep `:engine` separate; add helper-process isolation only where useful.** Prior art isolates inference/browser/Python/Shizuku/virtual-screen helpers, not the full loop. Test the split in R-15.
- **Add trust patterns to v1 policy:** risk tiers (once/chat/always), unlock-required approvals, two-step destructive confirmation token, SAF folder grants instead of `MANAGE_EXTERNAL_STORAGE`, local token auth, blocked secret/OTP handoff.
- **Adopt recovery UX:** watchdog + per-component self-check + independent recovery mode + copyable diagnostics; never auto-replay uncertain side effects.
- **Reject:** targetSdk 28, accessibility/Shizuku/root/ADB core, `allowBackup`/cleartext defaults, consumer/media/voice sprawl, attack tooling, AGPL/UGRL code reuse.
- **Island/glass:** study AGSL/glass tiers and live-status strings from dsharness-go/DSHA, but keep reliance on our own Compose renderer and R-01 fallback chain. No competitor has OriginOS-specific live surface integration.

## 7. Raw files and open question

- `research/raw/antigem-alternatives/new-repos.tsv`: 46 repos with stars/forks/licence/language/created/pushed/size/fork/parent/branch/description.
- `research/raw/antigem-alternatives/github-forks.tsv`: 266 available forks of 15 parent repos.
- `research/raw/antigem-alternatives/source-notes.txt`: path/line observations and fork divergence counts.
- R-19 added in [research backlog](../06-research-backlog.md): verify modern-targetSdk PRoot loader on iQOO I2221.
