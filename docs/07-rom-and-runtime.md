# 07 — ROM, Runtime and Stack Decisions

**Status:** research synthesis. **Updated:** 2026-12-27

## 1. Device evidence

**Verified:** iQOO I2221 runs Android 17/Sdk 37, OriginOS 7, build `PD2352CF_EX_A_17.2.10.3.W30`, fingerprint `iQOO/I2221i/I2221:17/CP2A.260605.016_V000L1/261208173047:user/release-keys`, locale `en-US`, timezone `Asia/Kolkata`, ABI `arm64-v8a`, and 4096-byte pages. Probe command: adb `getprop` and `pm list packages`; evidence: `research/raw/originos-7/rom-package-check.txt`.

**Verified:** device packages include Play Store, Google Play services, Google Gemini/Bard, Google apps and vivo/iQOO account, cloud and AI packages. This proves a Google-enabled India/global-style runtime, not China ROM package policy.

**Reported:** vivo India launched OriginOS 7 on 2026-10-06, with Jovi 6, AI Recorder, Origin Island/Snap Go, Office Kit and rollout information. Source: vivo India Newsroom URL in press release; availability depends on model, software, region and carrier.

**Reported:** vivo global markets OriginOS 7 with Jovi, Office Kit and cross-device features. Source: `https://www.vivo.com/en/originos`.

**Reported:** vivo China markets OriginOS 7 with Xiao V/Blue Heart and system AI features. Source: `https://www.vivo.com.cn/originos`.

**Assumed:** exact China/global/India app and Google-services matrices differ by build variant and cannot be inferred only from this iQOO package list.

## 2. ROM target decision

**Accepted (ADR-003, OD-05):** Release target is vivo/iQOO devices running OriginOS 7 on Android 17. The verified iQOO I2221 runs the Google-enabled India/global-style build. China/global/India ROM variants are compatibility input; only OriginOS release behavior is supported. Non-vivo or non-OriginOS builds are debug/CI fallback only.

Core app behavior follows public Android APIs and public vivo settings. It must not depend on Jovi, Xiao V, Gemini, Google-only services or Atomic Notification approval.

## 3. Android 17 constraints

**Reported:** Sdk 37 apps face stricter foreground-service rules, local-network permission behavior and memory pressure. `ACCESS_LOCAL_NETWORK` belongs with nearby devices and is required for targetSdk 37 local-network access.

**Reported:** Android 17 memory limits apply to all apps, and `REASON_MEMORY_LIMITER` is available from API 37.2. RemoteViews and notification custom views have memory limits. Background audio is hardened.

**Verified (official Android 17 docs, fetched 2026-12-27):** targetSdk 37 apps are blocked from local-network traffic until the user grants the runtime `ACCESS_LOCAL_NETWORK` permission. It is in the `NEARBY_DEVICES` group and is needed for raw sockets to local addresses and framework APIs such as `NsdManager` discovery. Denial or revocation blocks traffic. System-mediated pickers (for example `DiscoveryRequest.FLAG_SHOW_PICKER`) avoid the permission for discovered services. Cross-profile loopback is blocked for all apps; same-profile loopback behavior is not stated in the fetched excerpts. Device probe 2026-12-28: same-uid loopback and the device's own wlan address remained reachable after revoking `ACCESS_LOCAL_NETWORK`; only remote LAN peers were blocked.

**Verified (official Android 17 docs, fetched 2026-12-27):** targetSdk 37 requires all native libraries loaded with `System.load()` to be marked read-only (Safer DCL); otherwise loading throws `UnsatisfiedLinkError`. This constrains jniLibs/PRoot packaging and is an R-19 gate.

**Verified (official Android 17 docs, fetched 2026-12-27):** `specialUse` foreground services need `FOREGROUND_SERVICE_SPECIAL_USE` and the manifest `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` property; the documented subtype has no runtime prerequisite and no `dataSync`/`mediaProcessing` time limit. `dataSync` and `mediaProcessing` are limited to 6 h and 24 h.

**Verified (ADB target `emulator-5554` properties report iQOO I2221, Android 17/Sdk 37, OriginOS 7, build `PD2352CF_EX_A_17.2.10.3.W30`):** public app-profile signals are only `Build.MANUFACTURER=vivo`, `Build.BRAND=iQOO` and `Build.VERSION.SDK_INT=37`; `ro.vivo.os.*` is not readable through public APIs, so release gating uses the public build fields (ADR-003) and debug builds keep a neutral fallback. Device identity as physical hardware remains unconfirmed.

**Verified (target device probes, 2026-12-27):** `com.iqoo.powersaving` exposes the exported action `com.iqoo.powersaving.battery.high.power.jump` (with `CATEGORY_DEFAULT`), resolving to `com.iqoo.powersaving/.BackgroundHighUsageActivity`; shell `am start -W` succeeded and the UI showed the per-app background power control. Explicit `ExcessivePowerManagerActivity` entries in `com.iqoo.powersaving` and `com.vivo.abe` require private permissions and are not public entry points. Autostart candidates in `com.android.settings` (`SelfStartListActivity` / `SelfStartSettingsActivity`) are non-exported; direct shell launch was denied, so the app falls back to app details. `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` with the package resolves to `com.android.settings/.fuelgauge.RequestIgnoreBatteryOptimizations`; `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` resolved unexpectedly to `.Settings$AppBatteryUsageActivity`; raw `APP_NOTIFICATION_SETTINGS` resolve returned no activity in one shell check, and the app guards that path with try/catch.

**Verified (device runtime, 2026-12-28, `f3f93d9` APK):** `ACCESS_LOCAL_NETWORK` runtime revocation by a targetSdk 37 app uid blocks TCP to remote LAN peers (connections time out) while loopback and the device's own wlan address still connect; granting restores immediate connect/refusal. `specialUse` FGS starts as `TermuxService` (`isForeground=true`, `foregroundId=1337`, `types=0x40000000`) with an ongoing notification titled "Origin Client Dev". Battery optimization request opens the system allow dialog, then `com.iqoo.powersaving` per-app background-power control; granting makes `PowerManager.isIgnoringBatteryOptimizations` true and adds `origin.dbg` to the device-idle whitelist. Evidence: `research/raw/origin-client/2026-12-28-m1-runtime-validation.txt`.

## 4. Runtime recommendation

Use Kotlin and Jetpack Compose for UI and Android services. Use Kotlin coroutines and Flow for provider streaming and process state. Use Room for session/event/checkpoint persistence and DataStore for settings.

Use a dedicated `:engine` process only after R-15 proves it survives UI and engine lifecycle pressure. The engine owns active runs, FGS state, wake locks and event persistence. The UI process is disposable.

Use a local Linux environment for local CLI providers. Android 17 targetSdk 37 requires PRoot/jniLibs or another public runtime strategy; targetSdk 28 fallback is rejected.

## 5. Provider strategy

Launch with OpenCode plus Codex or Claude Code. OpenCode SDK provides in-process sessions and events. Codex app-server provides JSON-RPC streaming and approval requests. Both require a provider-specific adapter and persisted replay.

Do not use direct provider APIs as the first runtime. Direct API support can come later, after token handling and process replay are stable.

## 6. Performance strategy

Use stable/immutable event models, keys and content types in LazyColumn, derivedStateOf for scroll-derived UI, and one blur layer per screen. Default to Solid reading surfaces. Auto-downgrade blur in battery saver or missed-frame states.

Add Baseline Profiles and Macrobenchmark journeys only after main flows exist. Baseline profile claims require on-device measurement.

## 7. Catalog gaps

No direct AAS catalog match was found for OriginOS FGS/process survival, the coding-agent harness state machine, Room/DataStore persistence, or Gradle release signing. Project decisions and on-device probes cover these gaps.

## 8. AAS stack

**Verified:** composed stack `origin-client-stack`, catalog digest `sha256-d5ee2f271ab5f794a991c890c84d9cb42347684009c952bbd0926d0fe5de508e`, manifest digest `sha256-3d48dbb4d22ca36fb5051be6dcd09b440a42085eeb83d356f0a2a285997372e4`.

Selected: Android, Compose, Kotlin, coroutines, native mobile, SQLite, mobile security, AI-agent guardrails, ADR, code review, AGENTS.md, constraints, bounded AI loop, GitHub Actions, CI/CD, Android UI journeys, accessibility, anti-slop design, harness fault injection, MCP security audit and agent observability.
