# AntiGem v2.0.9 teardown

**Probe date:** 2026-12-26
**Source:** installed app on the primary device (`pm path ai.antigem`)
**Method:** read-only copy of `base.apk`, `aapt dump badging`, `apktool d -s`, manifest and resource inspection, `strings` on DEX, static asset listing. No dynamic instrumentation, no account data read.
**Raw output:** `research/raw/antigem-2.0.9/`

> AntiGem is GPLv3 (`github.com/antigem/antigem`, reachable 2026-12-26). This note records behavior and architecture signals for the fork. It stores no AntiGem code or artwork.

## 1. Verified package facts

| Field | Value |
| --- | --- |
| Package | `ai.antigem` |
| Version | `2.0.9` (versionCode `169`) |
| Label | AntiGem |
| APK size | 22,787,722 bytes (base only) |
| minSdk / targetSdk / compileSdk | 24 / 28 / 37 |
| Native ABIs | `arm64-v8a`, `armeabi-v7a` |
| Native libs | `libtermux.so`, `libandroidx.graphics.path.so`, `libdatastore_shared_counter.so` |
| DEX | 3 files, ~27 MB total |
| App class-name strings | 428 `ai/antigem/*` names (undercounts obfuscated UI code) |
| Manifest components | ~75 activity/service/receiver/provider declarations |
| Resources | ~1,177 resource files, 63 base strings, 113 resource dirs |
| Theme | `Theme.Gemini` |
| Shared user id | `ai.antigem` |
| Backup | `allowBackup="false"`, `hasFragileUserData="true"` |

**Reported:** `assets/i18n/en.json` uses format `antigem-language`, version 1, with keys such as `common.jarvis`, `common.codex`, `common.antigravity`, `common.signIn`.

## 2. Permissions and platform posture

Requested permission groups:

- Network and storage: `INTERNET`, `ACCESS_NETWORK_STATE`, legacy external storage, `MANAGE_EXTERNAL_STORAGE`, `QUERY_ALL_PACKAGES`.
- Media and capture: `CAMERA`, `RECORD_AUDIO`, `MODIFY_AUDIO_SETTINGS`.
- Background and system: `SYSTEM_ALERT_WINDOW`, `WAKE_LOCK`, `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `FOREGROUND_SERVICE` + `SPECIAL_USE` + `MICROPHONE`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`, `WRITE_SECURE_SETTINGS`.
- Install and system controls: `REQUEST_INSTALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`, `USE_BIOMETRIC`, device admin binding.
- Automation: accessibility service binding, Shizuku API permission, custom signature permissions `RUN_COMMAND` and `API`.

Observations for our fork:

- `targetSdkVersion 28` is legacy. Our fork must target the current SDK and re-earn every exemption properly.
- `WRITE_SECURE_SETTINGS`, `QUERY_ALL_PACKAGES` and accessibility are not acceptable core requirements for a serious workflow client.
- `SYSTEM_ALERT_WINDOW` is only needed for the floating bubble feature. Keep it behind an optional toggle.
- Foreground service types must be declared for current Android. Update `specialUse` justification and microphone handling.

## 3. Components and capabilities

| Capability | Declared components (verified) | Fork note |
| --- | --- | --- |
| Main app | `MainActivity` (VIEW for `.antigem`, `.jsonl`, `.md`, text/markdown, share), `AntiGemApplication` | Keep file/share entry points. Replace Compose surface. |
| Terminal | `TerminalActivity`, `TermuxService`, `TermuxApiReceiver`, `TermuxOpenReceiver`, `TermuxOpenActivity`, launcher aliases | Core. Keep cron/API compatibility only if documented. |
| Linux env | `libtermux.so`, `assets/glibc-min-arm64.tar.xz`, `assets/bin/git_clone`, backup/restore scripts, `chrootctl.sh` | Core. Audit bootstrap size and update path. |
| Virtual screen | `VScreenActivity`, `VScreenBinderProvider`, `VScreenStopReceiver` | Research; not v1. |
| Network capture | `InterceptorActivity`, `NetcapVpnService`, `NetcapTileService`, `NetcapConsentActivity` | Drop from v1. High permission cost. |
| Floating chat | `FloatingChatActivity` (translucent, overlay) | Optional later. |
| Automations | `AutomationAccessibilityService` | Drop from v1. |
| Voice | `JarvisService`, `JarvisTileService`, `JarvisTalkActivity`, `AgyVoiceCallService`, `VoiceCallLaunchActivity`, `VoiceCallTileService` | Drop from v1. |
| Home screen | `ChatsWidget`, `ActionsWidget`, `ScriptsWidget`, `ScriptShortcutActivity`, `ScriptControlsService`, `HomeLaunchActivity`, `WidgetConfigActivity` | Good ideas; rebuild with our design system. |
| Mini-apps | `MiniAppsActivity`, `MiniAppStoreActivity`, `MiniApp*`, boot/alarm/notification receivers, `assets/miniapp-sdk`, `assets/mini-app-docs` | Drop from v1. Revisit as extensions only. |
| Auth / system | `ShizukuProvider`, `AdbPairingService`, `AntiGemDeviceAdminReceiver`, `ManageSpaceActivity`, `CrashActivity` | Drop Shizuku and device admin from core. Keep crash + storage UI. |
| Backup | `assets/bin/backup_*`, `restore_*` | Implement with standard Android backup or explicit export. |

## 4. Agent and data architecture signals

From class-name strings in DEX (verified strings, interpretation inferred):

- **Agent bridge cluster** (`157` names under `ai/antigem/data/agent/`): `AgentPreferences`, Claude bridge frames, control requests, sessions, models, quotas, MCP servers/tools, plugins, memory, providers, login, permissions, rewind, fork, history. Strong sign of a protocol bridge around a local Claude Code-style agent and multiple providers.
- **Remote cluster** (`128` names under `data/remote/`): remote host/session transport. Confirms local-vs-remote execution is already planned in the reference.
- **Domain model** (`19` names): `Conversation`, `ChatMessage`, `ChatAttachment`, `ToolCall`, `ArtifactSnapshot`, `Checkpoint`-like snapshots, `AiModel`, `TokenUsage`, `ModelQuota`, `McpServerSpec`, `ChoiceQuestionnaire`.
- **Teams, checkpoints, skills, local LLM, memory, attention, files, IDE** clusters exist. `ui/*` class strings are sparse, so UI is likely heavily shrunk/obfuscated or Compose runtime-generated.
- Assets confirm features beyond chat: browser runtime and extension host, mini-app runtime and docs, skill docs, MCP docs, i18n JSON, LaTeX fonts (`jlatexmath`), render guide, IDE bridge archive.

Resource strings confirm Jetpack Compose, Material 3, Glance (widgets), a code editor (`sora_editor_*`), and "AntiGem script" shortcuts.

## 5. What to reuse, replace, drop

### Reuse (after source audit)

- Session/tool-call domain model and streaming event handling.
- Agent bridge abstraction and provider configuration.
- Bundled Linux environment and terminal service.
- Checkpoint/rewind mechanics.
- Project management, file providers, share/open intents.
- Existing crash reporting and storage manager patterns.

### Replace

- Entire visual layer: theme, navigation, chat timeline, composer, settings, widgets.
- App identity: name, icon, package, authorities, permissions, deep links.
- OriginOS integration: Island, live notifications, haptics, widgets, Quick Settings, window behavior.
- Legacy `targetSdk 28` behaviors, permission flows, foreground service declarations.
- Any hard-coded colours, radii, fonts or layouts.

### Drop from v1

- Jarvis / voice call stack.
- Mini-app runtime and store.
- VPN network capture and interceptor.
- Accessibility automation.
- Shizuku and ADB pairing flows.
- Device admin.
- `WRITE_SECURE_SETTINGS` usage.

## 6. Gaps worth beating

1. **Workflow surface:** the reference reads as a broad feature bundle. Our edge is a tight project → run → review → merge loop.
2. **OriginOS fit:** no evidence of Origin Island or OriginOS material integration in the manifest/assets. This is our clearest differentiator.
3. **Customisation:** unknown, but generic theme controls are likely. We can make material depth, motion, haptics and live surfaces first-class.
4. **Trust:** a large permission set built for power users. We can offer a narrower default with explicit optional add-ons.
5. **Long-run clarity:** need a single status truth across in-app, notification, Island, widget and foreground service.
6. **Process survival:** verified manifest shows only `CrashActivity` declares a separate process. `TermuxService`, agent work and UI share the default process, so OriginOS can kill them together. A separate engine host, persisted run log and honest recovery are our edge.

## 7. Source baseline (verified 2026-12-26)

**Source:** shallow clone of tag `v2.0.9`, commit `dad91faa838c408434369e6fe1abc728629ce736` (temp, not imported). Raw: `research/raw/antigem-2.0.9/source-inventory.txt`.

- **Verified:** tag `v2.0.9` (published 2026-12-16) is GPL-3.0 "or any later version", `version.json` reports versionCode `169`, and its release APK asset is 22,787,722 bytes — same as the installed base APK. Tag is the matching source baseline for the teardown.
- **Verified:** upstream HEAD is now `v3.0.0-beta.7` (2026-12-25); v2.0.9 is its final v2 update. Fork decision: ADR-010.
- **Verified build requirements:** JDK 21; Android SDK API 37 (compileSdk 37 minor 1); NDK 27.1.12297006; Go 1.26.5+ (go.mod 1.26.12); Gradle 9.6.1; AGP 9.5.1; Kotlin 2.3.20. Modules: `:app`, `:termux-am` (submodule), `:termux-terminal-emulator` (submodule), separate `netcap` build.
- **Verified:** source has 1,470 tracked files (~51 MB clone), 57 JVM unit test files, 1 androidTest file, 43 Go test files; only explicit `android:process` in manifest is the crash activity.
- **Verified:** package name must be exactly 10 characters to keep Termux relocation working (`TermuxRelocation.kt`; upstream `docs/change-package-name-and-icon.md`). Both release (`ai.antigem`) and debug (`ai.antidev`) names are 10 chars. The current placeholder `io.github.reziqx1.originclient` would silently break Termux, `pkg`/`apt`, bridge and agents. **This constrains ADR-002/OD-01.**
- **Verified:** release build scripts (`scripts/build_all_apks.sh`, `.github/workflows/release.yml`) use `scripts/release_version.py`; other Python lives in proto/i18n/backup scripts. Gradle itself does not call Python. "No Python" rule means replacing these scripts when forking.
- **Verified:** fixed local ports collide with an installed AntiGem: release 1236/1237/8767, debug 1238/1239/8768 (bridge/hub/browser MCP). Submodule pins: termux-am `fdc83ef1`, termux-terminal-emulator `43317b78`.
- **Verified:** current host has JDK 21 but no Android SDK, Go or Gradle binary; baseline build requires a PC/CI with SDK 37 + NDK + Go.

## 8. Open questions for M1 bootstrap

- Import layout: upstream root Gradle project + our `docs/` and project AGENTS/README; resolve root collisions (README, AGENTS, .gitignore, LICENSE, .github) while keeping product docs.
- Replace Python release/version helpers and upstream release workflow; drop netcap and release keystore wiring; drop `sharedUserId` if no Termux add-on compatibility is kept.
- Pick a 10-character release and debug applicationId (OD-01) and unused bridge/hub/browser MCP ports.
- Where to cut source for the new design system; which capability clusters to disable first.
- Complete third-party license notice inventory (Termux submodules, bridge Go deps, bundled eruda/browser assets).
- Which features are dead code on modern Android; actual provider adapters and test coverage.
