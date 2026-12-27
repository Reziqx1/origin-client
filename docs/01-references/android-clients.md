# Android-native coding-agent clients

**Probe date:** 2026-12-26 (snapshot `2026-12-26T12:48:39Z`)
**Method:** GitHub API repo metadata, README, manifest, Gradle and selected source files read via authenticated `gh api`. No app installed or run except the prior AntiGem 2.0.9 teardown.
**Raw output:** `research/raw/android-clients/github-snapshot.tsv`, `source-notes.txt`

> Stars are a point-in-time signal, not quality. **Verified** = metadata or source read here. **Reported** = author README/source comment. **Assumed** = inference. This note covers Android-native/phone-first local clients. General harnesses and remote companions are in [external-clients.md](external-clients.md). A later scan adds 46 repos, 14 deep dives and 266 forks in [antigem-alternatives.md](antigem-alternatives.md); it supersedes the ranking below where star counts differ.

## 1. Primary Android-native clients

**Verified** metadata; build levels and architecture from Gradle/manifests/source unless marked Reported.

| # | Client | Stars | License | Min / target SDK | Engine model and Android patterns |
| --- | --- | ---: | --- | --- | --- |
| 1 | [dsh-Go](https://github.com/ccch1mneyyy/dsh-Go) | 79,114 | AGPL-3.0 | 26 / 28 | Flutter/Dart. Local Node DSH runtime + remote relay; Android FGS, promoted live notification, vendor settings intents. Already profiled in external-clients.md. |
| 2 | [Eta](https://github.com/Mangi-11/Eta) | 3,887 | GPL-3.0 | 34 / 37 | Hybrid system agent: native runtime + PRoot Alpine/Debian (chroot with root). Messenger run registry, specialUse FGS, promoted notification permission, optional screen-bright wake lock; accessibility, notification listener, virtual display, LSPosed module. |
| 3 | [Mobile-Harness](https://github.com/techjarves/Mobile-Harness) | 1,142 | MIT | 28 / 28 (36 Play flag) | PRoot Ubuntu 20.04 via C++ JNI bridge; no root/Termux. specialUse FGS + bounded partial wake lock + Wi-Fi lock, result notification, setup service, recovery screen. |
| 4 | [AntiGem](https://github.com/antigem/antigem) | 1,118 | GPL-3.0 | 24 / 28 | Fork base. Termux Linux + Go bridge + CLI wrappers; Compose IDE, terminal, widgets. Whole app in default process except crash activity. |
| 5 | [AndCode](https://github.com/yuga-hashimoto/and-code) | 621 | MIT | 26 / 35 (36 variant) | PRoot Alpine + Debian rootfs for Antigravity; official CLIs kept unmodified; Codex app-server JSON-RPC. Three specialUse FGS; wake-lock renewal loop + Wi-Fi lock; notification approval actions; boot/timezone schedule reschedule; widget; opt-in accessibility/virtual display. |
| 6 | [AiCode](https://github.com/jieapi/AiCode) | 557 | GPL-3.0 | 26 / 28 | Alpine PRoot + terminal + editor; optional Shizuku; checkpoint rollback. RunKeepalive partial wake lock renewal; live/approval notifications with allow/reject/plan actions; suppresses approval notification while foreground. |
| 7 | [zafiro](https://github.com/niki914/zafiro) | 449 | MIT | 26 / 34 | Native BYOK agent loop (Okia) + Python/SSH/termux; multi-module. specialUse runtime service with resident approve/decline/stop notification; Python isolated in `:python`; root/LSPosed/Shizuku/accessibility. |
| 8 | [sorsama/deepseek-harness-mobile](https://github.com/sorsama/deepseek-harness-mobile) | 449 | MIT | n/a | Remote LAN companion for DSH (chat, goals, approvals). Not a local engine. |
| 9 | [AndroidHarness](https://github.com/Sanuu7/AndroidHarness) | 387 | MIT | 26 / 36 | Native agent loop + Termux toolchain; Shizuku/Wireless ADB/optional root shell. specialUse FGS START_STICKY, promoted ongoing card, answerable prompt notifications incl. RemoteInput, stale-tap guards. Very wide scope: voice, Telegram, local models, browser, 12 search providers. |
| 10 | [opencode-mobile-next](https://github.com/Eslamasabry/opencode-mobile-next) | 262 | MIT | 26 / 36 | Kotlin rewrite of a Flutter app. In-app Ubuntu runs OpenCode 2/Claude Code/Codex; LAN/Tailscale pairing. dataSync+shortService shell with start receipts, 6 h timeout handling and saved pause; widgets/tiles with action leases; notification approvals; isolated PDF process; Robolectric tests across API 26–37. |
| 11 | [cl0udly-mobile](https://github.com/mistqkw/cl0udly-mobile) | 171 | GPL-3.0 | 26 / 28 | PRoot Ubuntu 24.04 + OpenCode server (`libproot.so` in jniLibs). FGS START_STICKY, optional wake-lock toggle; live card with Stop; separate lock-screen Allow/Always/Deny notification; per-file keep/undo; AlarmManager schedules; widgets. |
| 12 | [aether](https://github.com/aether-aiagent/aether) | 68 | MIT | 26 / 36 | AndroidHarness-like Compose agent; bash/file/MCP tools, subagents, Alpine/PRoot, optional Shizuku. |
| 13 | [yukiykchen/deepseek-harness-mobile](https://github.com/yukiykchen/deepseek-harness-mobile) | 59 | No license | n/a | Local DSH + remote DSH web client. No license file detected; do not reuse. |
| 14 | [pi-android](https://github.com/heikeyangle-code/pi-android) | 56 | Proprietary, personal non-commercial | 26 / 28 default or 36 | Official Pi SDK over typed JSONL frames (seq/epoch/backpressure); Ubuntu 24.04 + native Termux (targetSdk 28 only). Always-on FGS + 2 h wake-lock lease; bounded crash recovery; OEM background guidance incl. Vivo. Shizuku/root anti-kill scripts. |
| 15 | [AiVerse](https://github.com/yhdmgf/AiVerse) | 47 | GPL-3.0 | 26 / — | Alpine Linux + SSH; BYOK OpenAI/Anthropic/Gemini protocols; subagents, browser, checkpoint/rollback. |
| 16 | [deepcode-lab/deepseek-harness-mobile](https://github.com/deepcode-lab/deepseek-harness-mobile) | 30 | MIT | — | Termux runtime snapshot + PRoot Ubuntu + WebView; SAF bridge; layered keep-alive; linker64 exec reroute + `_Unwind_Resume` patch; manifest-driven runtime updates. |
| 17 | [andmx](https://github.com/shiaho777/andmx) | 18 | Apache-2.0 | 26 / 34 | Native agent loop: permission policy, tool registry, model adapters (OpenAI Chat/Responses, Anthropic), Alpine/PTY. New tasks default to full access; opt-in accessibility Android Use. |
| 18 | [phonecode](https://github.com/dttdrv/phonecode) | 14 | Apache-2.0 | 26 / 36 | Native Zig runtime `libmisul.so` via C ABI; Kotlin is platform adapter only. PRoot Alpine debug-only; planned QEMU TCG VM in `:qemu` process; Keystore; durable todos/checkpoints; PRODUCT/DESIGN/MOBILE_BACKEND docs. |

**Tail (< 10 stars, primarily forks or fresh experiments):** `muzhou07/DroidAgent` (8, MIT, native loop/Termux), `ManiTheFerfri/OpenVibe` (6, Apache-2.0), `primeASHURA/Ashura-Agent` (4, no license), `xnylh502/AndroidAssistant` (3, MIT, Termux RUN_COMMAND), `uamo11/yCodeIAs` (3, MIT, abandoned), `Qiyuanqiii/aah-studio` (2, MIT), `Unfayd/Embersmith` (2, Apache-2.0), `chessyuan/Andex` (1, no license, Codex app-server), `Konprostart/TariffiaCode` (1, MIT, AndCode fork), `iammayush-dev/QyroCode` (1, GPL-3.0, AntiGem fork + LiteRT-LM), `niooom/antigem` (1, GPL-3.0, AntiGem fork), plus 0-star experiments/forks (`Fe-LipeWriter/KeepOnGo`, `rykeyjohnson-creator/Aisha`, `Konprostart/CODIFFIA-HARNESS`, `Myth-Devv/aetheria`, `rodfin009/AndroidHarness`, `deoviron3d/cl0udly-mobile`, `a2137190676/AiVerse`, `yhjedward-coder/Nox`, `Oxai666/Zai-Code`, `Turtlecute33/Automa`, `Cysarnujon/IB-CODER`, `mufadda42421/OpenPhone`, `rovandev/ungravity`). Fork chains are visible: AndroidHarness → Aetheria; AndCode → TariffiaCode; AntiGem → QyroCode/Aisha; cl0udly → fork.

**Excluded from Android-native ranking:** `OrchestratorInc/agent-orchestrator` (16,209, Apache-2.0) is a desktop orchestrator with phone companions. Orca, Paseo, Happy and CodeNomad are remote-first; see external-clients.md.

## 2. Architecture classes

### A. CLI wrapper in PRoot / Termux Linux (majority)
Mobile-Harness, AntiGem, AndCode, AiCode, cl0udly-mobile, opencode-mobile-next, aether, pi-android, AiVerse, deepcode-lab and dsh-Go all install or bundle a Linux userland and run official agent CLIs. **Verified** common traits:
- Rootfs download/unpack + Termux-derived PRoot; Compose UI over SSE/JSON-RPC/terminal streams.
- Build split forced by Android 10+ W^X: several pin `targetSdk 28` (AntiGem, AiCode, cl0udly, dsh-Go, pi-android default, Mobile-Harness default) because executing files from app data is blocked from API 29. AiCode moved PRoot into `jniLibs`/`nativeLibraryDir`; pi-android and Mobile-Harness ship `modern36`/Play variants alongside `targetSdk 28` sideload builds.
- **Reported:** PRoot is not a VM or security boundary (Mobile-Harness, AndCode, phonecode docs say so explicitly).
- Costs: large runtime payload, first-run network/setup, phantom-process kills on child processes, CLI license/OAuth handling, less structured approvals.

### B. Native agent loop / SDK host
zafiro, AndroidHarness, andmx, phonecode, sorsama (remote client) and Eta (hybrid) run the loop in Kotlin/native code. **Verified:** these keep structured UI, approvals and diffs without parsing terminal output; shell tools still need PRoot/Termux/Shizuku. **Reported:** native path avoids rootfs weight but must reimplement tools, compaction, MCP and provider quirks. Best middle ground observed: keep an upstream agent runtime over a typed protocol (Codex app-server in AndCode, Pi JSONL frames in pi-android, Misul C ABI in phonecode).

### C. Remote companion (out of scope for local engine)
sorsama/deepseek-harness-mobile, Orca, Paseo, Happy, CodeNomad. Relevant only if remote sync lands (OD-06).

## 3. Build and platform baseline

**Verified** from Gradle files:

| Client | minSdk | targetSdk | compileSdk | Notes |
| --- | ---: | ---: | ---: | --- |
| Eta | 34 | 37 | structured | Most aggressive API baseline in set |
| AndroidHarness | 26 | 36 | 37 | JDK 17 |
| phonecode | 26 | 36 | 37 | JDK 17 |
| opencode-mobile-next | 26 | 36 | 37.1 | JDK 17; Robolectric matrix 26–37 |
| aether | 26 | 36 | 37 | JDK 17 |
| pi-android | 26 | 28 default / 36 | 37.1 | Native Termux only on 28 |
| Mobile-Harness | 28 | 28 default / 36 | 36 | JDK 17, NDK 28.2 |
| AndCode | 26 | 35 (36 variant) | 36 | JDK 17 |
| zafiro | 26 | 34 | 37 | JDK 17 |
| andmx | 26 | 34 | 34 | JDK 17 |
| AiCode | 26 | 28 | 36 | proot now in jniLibs |
| cl0udly-mobile | 26 | 28 | 37 | Java 21 |
| dsh-Go | 26 | 28 | Flutter | Non-Play build |
| AntiGem 2.0.9 | 24 | 28 | 37 | Fork baseline |

Common timeouts/limits behind these choices: `POST_NOTIFICATIONS` everywhere modern; `POST_PROMOTED_NOTIFICATIONS` in dsh-Go, Eta, AiCode, AndroidHarness, opencode-mobile-next, phonecode; `specialUse` FGS with `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` justification in Eta, Mobile-Harness, AndCode, zafiro, AndroidHarness, phonecode; `dataSync` for transfers/connections (Android 15+ has a 6 h/24 h budget; opencode-mobile-next handles `onTimeout` explicitly).

## 4. Patterns worth adopting

| Pattern | Evidence | Proposal for Origin Client |
| --- | --- | --- |
| Honest FGS type + timeout handling | AndCode/Mobile-Harness `specialUse` + subtype; opencode-mobile-next dataSync 6 h budget, saves pause in `onTimeout`; AndroidHarness `START_STICKY`, others `START_NOT_STICKY` | Pick FGS type from R-14. Persist pause/stop reason on timeout instead of restart loops. Record start refusal (opencode-mobile-next receipt reasons). |
| Scoped partial wake lock | AndCode/AiCode renewal loops with bounded leases; Mobile-Harness `MAX_WAKE_LOCK_MS`; pi-android 2 h lease + 90 m renew; AndroidHarness acquire/release intents per active task | Partial only, short lease, renew only while Running, release on WaitingApproval/idle/stop. No screen-bright lock (Eta). |
| Pending approval as keyed state | AndroidHarness request actions + RemoteInput + stale-tap no-op; AndCode `goAsync` 8 s timeout; AiCode action PendingIntent data carries request id; zafiro resident approve/decline; opencode-mobile-next widget action leases/policy | Persist pending prompt with id/kind/choices; every notification action carries id in Intent data; one shared resolution path; stale taps no-op; foreground suppression; require unlock for sensitive approvals (reject cl0udly public lock-screen Allow). |
| Actionable/question notifications | AndroidHarness `RemoteInput` free-text answers; AiCode permission/question/plan kinds; AndCode exception-contained broadcast handling | Add approve/deny/always + quick-answer reply for questions. Never let an action receiver throw into the process. |
| Bounded crash recovery | pi-android `EngineCrashRecovery` (max 1 auto-restart, 800 ms, then user card; config errors never restart); Eta run registry/drained results; opencode-mobile-next receipts | Cap automatic engine restarts at 1 per consecutive crash; otherwise show recovery card with reason and explicit resume/cancel. Never auto-replay uncertain side effects. |
| Typed runtime protocol | Codex app-server (AndCode); Pi JSONL frames with seq/epoch/backpressure (pi-android); OpenCode HTTP/SSE; DSH | Keep engine RPC versioned and transport-neutral; include sequence, epoch, backpressure and snapshot fallback. |
| Isolate risky executors | zafiro `:python` worker; phonecode `:qemu`; opencode-mobile-next `isolatedProcess` PDF parser | Useful for helpers (parsers, preview servers, Linux runtime). Full agent in a separate process is still rare — see §6. |
| Schedule resilience (if added) | AndCode reschedules on BOOT_COMPLETED/MY_PACKAGE_REPLACED/TIMEZONE_CHANGED and retries refused FGS start; cl0udly `setAndAllowWhileIdle` | Adopt boot/timezone reschedule + retry policy; respect exact-alarm limits. Not v1 unless scope changes. |
| Recovery UX | Mobile-Harness `RecoveryScreen` (retry, move chats, hide chats, copy details); phonecode `SessionRecoveryUiTest`; pi-android card | Recovery screen with plain reason, copy diagnostics, resume vs abandon, no silent destructive retry. |
| Security hygiene | Android Keystore/encrypted credentials (AndCode, phonecode); no telemetry claim (phonecode); PRoot disclosure (Mobile-Harness/AndCode/phonecode) | Keystore only, SAF folder grants instead of MANAGE_EXTERNAL_STORAGE, honest PRoot disclosure if Linux runtime ships. |

## 5. Patterns to reject

- **Legacy `targetSdk 28` pins.** Half the PRoot clients rely on them for app-data exec. Not acceptable for our Android 17 baseline; solve runtime placement or avoid app-data exec (M1/R-14).
- **Privileged survival.** pi-android changes `max_phantom_processes`, device_config, Doze whitelist and appops through Shizuku/root; sets `oom_score_adj -1000`. Eta uses screen-bright wake lock, root/LSPosed and virtual displays. AndroidHarness and zafiro add Shizuku/ADB/root pathways. Violates ADR-004. Do not reopen for core.
- **Privileged automation defaults.** Accessibility, notification-listener, virtual display, Xposed JIT patching (zafiro), Android Use (andmx), agent browser automation. Dropped by ADR-008.
- **Lock-screen approvals without unlock.** cl0udly posts `VISIBILITY_PUBLIC` Allow/Always/Deny actions from lock screen. Security regression for command/file approvals.
- **Bypass-permission launch modes.** Mobile-Harness launches Antigravity with `--dangerously-skip-permissions`; andmx defaults new tasks to full access; AntiGem/AndCode offer full-access toggles. Our policy defaults to ask/deny and requires explicit trust.
- **Binary/linker patching.** deepcode-lab reroutes `linker64` and patches `_Unwind_Resume`; manifest-driven runtime updates. Fragile on Android 17/OriginOS and unverifiable.
- **Exporting runtime IPC.** zafiro marks `AgentRuntimeService` exported with an intent-filter and caller UID/package checks. Use non-exported bound services or authenticated local sockets instead.
- **Scope sprawl.** Eta (voice assistant, image gen, tavern companions, LSPosed), AndroidHarness (TTS/STT, Telegram bot, 12 search providers, local models, browser, goals), AndCode (voice/wake word, digital assistant, overlay), zafiro (Xposed, phone control). Keep the v1 loop tight.
- **Remote-first core.** A thin companion over a PC fails the local-first requirement unless the PC exists.

## 6. Implications for Origin Client

- **No competing client targets OriginOS.** Eta's integrations are ColorOS/HyperOS/OnePlus/Xiaomi/LSPosed; dsh-Go only uses generic promoted notifications and vivo settings intents. Our OriginOS exclusivity (Island, glass, haptics, run-protection guidance) has no direct prior art beyond dsh-Go; R-01, R-13 and R-14 stay essential.
- **Whole-agent process split is uncommon.** Eta, AntiGem, AndroidHarness, zafiro and opencode-mobile-next host the agent runtime in the default process; only helpers get separate processes (Python worker, QEMU, PDF parser). Our `:engine` design is a genuine differentiator, but unproven. R-15 must test process lifetime and rebind cost on OriginOS; fall back to engine hosted inside an FGS in the same process if the split loses.
- **Adopt the survival mechanics that do exist:** opencode-mobile-next start receipts + dataSync timeout pause, pi-android bounded restart + user recovery card, AndCode/AiCode bounded wake-lock renewal, AndroidHarness/AndCode/AiCode persisted prompt actions. These directly shape M4 and R-14/R-15/R-17.
- **Notification approval pipeline is table stakes.** AndroidHarness, AndCode, AiCode, zafiro and cl0udly all answer approvals from notifications. We need parity plus our security rule (unlock required, redacted preview) and firmware-level polish.
- **Provider strategy:** prefer typed runtime protocols (Codex app-server, Pi SDK, OpenCode HTTP/SSE) over terminal scraping; keep CLI wrappers for Claude Code/Antigravity. Final provider list still open.
- **Linux runtime choice is a real fork decision.** Modern-targetSdk PRoot exists in AiCode/Mobile-Harness/pi-android modern builds but still needs verification on Android 17. A native loop + optional Linux toolchain avoids the targetSdk 28 trap; the AntiGem fork carries the Linux-first architecture, so M1 must test its exec path and targetSdk migration before freezing modules.
- **Licensing guardrails:** dsh-Go is AGPL-3.0 (no code copying); pi-android is proprietary personal-use only (ideas only, no code); GPL-3.0 clients compatible with our fork only with source/notice compliance; MIT/Apache patterns easiest to reuse with attribution.

## 7. Open questions

- R-14: which FGS type survives long runs on Android 17/OriginOS without timeout, and does `specialUse` need Play-style subtype justification outside Play?
- R-15: does a dedicated `:engine` process survive recents swipe and UI death better than default-process runtimes seen here?
- How does AntiGem's Linux runtime exec behave once targetSdk rises from 28? Modern PRoot-on-jniLibs precedents exist (Aharou target 35, shiyi 36, DSHA 37); verify on iQOO I2221 (R-19, [antigem-alternatives.md](antigem-alternatives.md) §5.1).
- Does promoted ongoing notification / live update surface on OriginOS 7? (R-01)
- Which vivo settings intents from dsh-Go and pi-android-style OEM helpers resolve on OriginOS 7? (R-13)
