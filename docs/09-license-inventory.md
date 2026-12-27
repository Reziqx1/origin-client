# 09 — Third-party license inventory

Status: M1 inventory, 2026-12-27. Licenses were read from Maven POM metadata, upstream LICENSE files, or deps.dev for Go modules. The build environment here lacks Gradle/SDK/Go, so the resolved transitive dependency graph and Android packaging were not generated. Treat transitive entries as pending a pre-release `./gradlew :app:dependencies` audit.

## 1. Project and fork provenance

| Component | License | Source / note |
| --- | --- | --- |
| Origin Client (this repository) | GPL-3.0-or-later | Fork of AntiGem v2.0.9, commit `dad91faa` (tag `v2.0.9`, `github.com/antigem/antigem`). Keep source available; repo home pending OD-04. |
| Origin Client modifications | GPL-3.0-or-later | Identity/application IDs, dropped v1 features, no-Python scripts, targetSdk/CI changes. See `NOTICE`. |
| Project code, scripts, browser runtime, `google-flow` extension, mini-app docs/assets (legacy, disabled runtime) | GPL-3.0-or-later (inherited) | Derived from AntiGem v2.0.9. No separate third-party notices found in these files. |
| `scripts/render_bundle/` build inputs | Not bundled in APK | Downloads Mermaid (MIT), SmilesDrawer (MIT), function-plot (MIT), JSXGraph (MIT + LGPL), Matter.js (MIT), TikZJax (GPL-3.0+) and TeX packages (LPPL/GPL as noted by their upstreams). Re-verify before first bundle publication. |

## 2. Source/build submodules and bundled runtime assets

| Component | Version / pin | License | Source |
| --- | --- | --- | --- |
| `termux-terminal-emulator` (compiled `termux-terminal-emulator-build`, plus copied `com.termux.view` sources in app) | submodule `43317b78c920a48254f8846f5e14b5f873faa271` | GPL-3.0-only; `LICENSE.md` notes Apache-2.0 for Terminal Emulator for Android-derived `terminal-view` / `terminal-emulator` code and MIT exceptions in `termux-shared` (two constants files only; not linked here) | `github.com/termux/termux-app` |
| `termux-am` (`am.apk` asset) | submodule `fdc83ef1f3c70b04a19c04e5acd159609a7e5a1d` | Apache-2.0 | `github.com/termux/TermuxAm` |
| `am.apk` libraries | annotation 1.7.1; hiddenapibypass 4.3 | Apache-2.0 (both, from POM) | `termux-am-build/build.gradle.kts` |
| Eruda (`assets/eruda`) | 3.4.3 | MIT; full text in `assets/eruda/LICENSE` | `github.com/liriliri/eruda` |
| Glibc minimal runtime (`src/abi/arm64/assets/glibc-min-arm64.tar.xz`, `src/abi/x86_64/assets/glibc-min-x86_64.tar.xz`) | Exact glibc build version not recorded | LGPL-2.1-or-later (glibc) | GNU glibc; upstream AntiGem bundle. Record exact source/build before release (open). |
| `libantigem_sigsys.so` (inside x86_64 glibc bundle) | Built by `scripts/x86_64-glibc/build.sh` | Project code, GPL-3.0-or-later | `scripts/x86_64-glibc/antigem_sigsys.c` |
| ISRG Root X1 / X2 certificates (`res/raw/isrg_root_x1.pem`, `isrg_root_x2.pem`) | Public CA roots | Public certificates (ISRG / Let's Encrypt) | `letsencrypt.org/certificates` |
| `extension_docs/` (bundled as assets for developer docs) | repo snapshot | Project docs, GPL-3.0-or-later | No third-party license headers found. |
| `mini_app_docs/`, `assets/mini-apps/`, `assets/miniapp-sdk/` | repo snapshot | Project code/assets, GPL-3.0-or-later; runtime feature disabled/dropped in v1 but assets still built | Cleanup candidate; do not treat as active v1 feature. |
| `netcap/` | source only | Project code, GPL-3.0-or-later; feature dropped in v1, not built or packaged | Go module deps listed below for completeness. |

Native libraries built by Gradle: `libtermux.so` from the `termux-terminal-emulator` submodule (NDK 27.1.12297006).

## 3. Android/Gradle direct dependencies

Versions from `gradle/libs.versions.toml` and `app/build.gradle.kts`. License column verified from Maven/Google Maven POM metadata unless noted.

| Dependency | Version | License |
| --- | --- | --- |
| Android Gradle Plugin (build only) | 9.5.1 | Apache-2.0 |
| Kotlin Gradle plugin, Compose compiler plugin, serialization plugin (build only) | 2.3.20 | Apache-2.0 |
| Wire Gradle plugin (build only) | 7.0.4 | Apache-2.0 |
| `org.gradle.toolchains.foojay-resolver-convention` (build only) | 1.0.0 | Apache-2.0 (gradle/foojay-toolchains) |
| AndroidX Core KTX | 1.18.0 | Apache-2.0 |
| AndroidX Lifecycle (runtime-ktx, runtime-compose, viewmodel-compose, viewmodel-navigation3) | 2.10.0 | Apache-2.0 |
| AndroidX Activity Compose | 1.13.0 | Apache-2.0 |
| AndroidX Compose BOM + UI, Material3, Material Icons Extended, UI tooling, UI test | 2026.11.01 | Apache-2.0 |
| AndroidX SwipeRefreshLayout | 1.1.0 | Apache-2.0 |
| AndroidX WorkManager runtime-ktx | 2.10.5 | Apache-2.0 |
| AndroidX Glance appwidget, material3 | 1.2.0 | Apache-2.0 |
| AndroidX DataStore Preferences | 1.1.1 | Apache-2.0 |
| AndroidX WebKit | 1.17.1 | Apache-2.0 |
| AndroidX Navigation3 runtime, ui | 1.0.1 | Apache-2.0 |
| AndroidX Annotation | 1.7.1 | Apache-2.0 |
| AndroidX Test core, ext:junit, runner, espresso-core | 1.7.0 / 1.3.0 / 1.7.0 / 3.7.0 | Apache-2.0 (test only) |
| JUnit | 4.13.2 | EPL-1.0 (test only) |
| Kotlin stdlib / coroutines / coroutines-test | 2.3.20 / 1.10.2 / 1.10.2 | Apache-2.0 |
| kotlinx-serialization-json | 1.7.3 | Apache-2.0 |
| OkHttp, OkHttp SSE | 4.12.0 | Apache-2.0 |
| Wire runtime, wire-grpc-client | 7.0.4 | Apache-2.0 |
| Coil Compose, Coil SVG | 2.7.0 | Apache-2.0 |
| Guava listenablefuture | 1.0 | Apache-2.0 |
| Shizuku API, Shizuku provider | 13.1.5 | MIT (POM). Feature disabled in v1; dependency still declared — remove with remaining references before release. |
| Markwon ext-latex | 4.6.2 | Apache-2.0 |
| jlatexmath-android | 0.2.0 | GPL-2.0-or-later with linking exception (POM says GPL v2; upstream LICENSE adds "or any later version" and linking exception) |
| Bouncy Castle bcprov-jdk18on | 1.78.1 | Bouncy Castle License (MIT-style) |
| jsoup | 1.18.3 | MIT |
| Sora Editor editor, language-textmate, language-java | 0.23.6 | LGPL-2.1 (POM) |
| Apache Commons Compress | 1.26.1 | Apache-2.0 |
| XZ for Java (`org.tukaani:xz`) | 1.9 | Public Domain (POM) |
| Android desugar_jdk_libs_nio | 2.1.5 | GPL-2.0 with Classpath Exception (POM) |
| LiteRT-LM Android (`com.google.ai.edge.litertlm:litertlm-android`) | 0.18.1 | Apache-2.0 (Google Maven POM) |

Transitive Android/Java dependencies: not yet enumerated in this environment (no Gradle cache/SDK). Most AndroidX/Kotlin transitive libraries are Apache-2.0; known transitive libraries include JetBrains annotations (Apache-2.0), joni/jcodings (MIT/Apache-2.0 — confirm), and Kotlin stdlib (Apache-2.0). Run and archive a dependency license report before release.

## 4. Go modules

### `agy_ide_bridge` (compiled into APK as `agy_ide_bridge.xz`)

| Module | Version | License |
| --- | --- | --- |
| github.com/creack/pty | v1.1.24 | MIT |
| github.com/google/uuid | v1.6.0 | BSD-3-Clause |
| github.com/gorilla/websocket | v1.5.3 | BSD-2-Clause |
| github.com/klauspost/compress | v1.20.5 | BSD-3-Clause, Apache-2.0, MIT |
| golang.org/x/net | v0.65.0 | BSD-3-Clause |
| golang.org/x/sys | v0.51.0 | BSD-3-Clause |
| modernc.org/sqlite | v1.60.1 | BSD-3-Clause |
| github.com/dustin/go-humanize | v1.0.1 | MIT |
| github.com/mattn/go-isatty | v0.0.24 | MIT |
| github.com/ncruces/go-strftime | v1.0.0 | MIT |
| github.com/remyoudompheng/bigfft | v0.0.0-20230129092748-24d4a6f8daec | BSD-3-Clause |
| golang.org/x/text | v0.45.0 | BSD-3-Clause |
| modernc.org/libc | v1.77.1 | BSD-3-Clause |
| modernc.org/mathutil | v1.7.1 | BSD-3-Clause |
| modernc.org/memory | v1.12.1 | BSD-3-Clause |

### `netcap` (source only in v1; not built or shipped)

| Module | Version | License |
| --- | --- | --- |
| github.com/andybalholm/brotli | v1.3.0 | MIT, BSD-3-Clause |
| github.com/dop251/goja | v0.0.0-20261127213540-516d13cfa287 | MIT |
| github.com/goccy/go-yaml | v1.19.2 | MIT |
| github.com/gorilla/websocket | v1.5.3 | BSD-2-Clause |
| github.com/itchyny/gojq | v0.12.20 | MIT |
| github.com/klauspost/compress | v1.20.5 | BSD-3-Clause, Apache-2.0, MIT |
| golang.org/x/net | v0.65.0 | BSD-3-Clause |
| golang.org/x/sys | v0.51.0 | BSD-3-Clause |
| gvisor.dev/gvisor | v0.0.0-20260915211658-a6f909f08a72 | Apache-2.0, MIT, BSD-3-Clause |
| modernc.org/sqlite | v1.63.0 | BSD-3-Clause |
| github.com/dlclark/regexp2/v2 | v2.11.0 | MIT |
| github.com/dustin/go-humanize | v1.1.0 | MIT |
| github.com/go-sourcemap/sourcemap | v2.1.3+incompatible | BSD-2-Clause |
| github.com/google/btree | v1.1.2 | Apache-2.0 |
| github.com/google/pprof | v0.0.0-20261016150608-1facf8f91b50 | Apache-2.0, BSD-3-Clause |
| github.com/google/uuid | v1.6.0 | BSD-3-Clause |
| github.com/itchyny/timefmt-go | v0.1.9 | MIT |
| github.com/mattn/go-isatty | v0.0.24 | MIT |
| github.com/ncruces/go-strftime | v1.1.0 | MIT |
| github.com/remyoudompheng/bigfft | v0.0.0-20230129092748-24d4a6f8daec | BSD-3-Clause |
| golang.org/x/exp | v0.0.0-20250711185948-6ae5c78190dc | BSD-3-Clause |
| golang.org/x/text | v0.45.0 | BSD-3-Clause |
| golang.org/x/time | v0.15.0 | BSD-3-Clause |
| modernc.org/libc | v1.80.1 | BSD-3-Clause |
| modernc.org/mathutil | v1.7.1 | BSD-3-Clause |
| modernc.org/memory | v1.12.1 | BSD-3-Clause |

## 5. Runtime downloads (not bundled by default; present notices when used)

| Item | Source | License / action |
| --- | --- | --- |
| Render bundle (Mermaid, SmilesDrawer, function-plot, JSXGraph, Matter.js, TikZJax + TeX packages) | `scripts/render_bundle/build_render_bundle.sh` to a GitHub release | Mixed MIT / LGPL / GPL-3.0+ / LPPL. Include license files from the generated bundle in any hosted artifact and app notice. |
| Linux rootfs "bootrapz" | Hugging Face dataset / upstream AntiGem GitHub release (`LocalEnvironmentManager.kt`) | Contents include Termux/Linux packages with per-package licenses (GPL/LGPL/MIT/BSD etc). Verify archive provenance and licenses before shipping/redistribution; currently downloaded at runtime. |
| Termux bootstrap packages | `github.com/termux/termux-packages` GitHub release | Per-package licenses; downloaded at runtime. |
| LiteRT-LM native JNI library | Downloaded from Google Maven when feature enabled | Apache-2.0 (LiteRT-LM); confirm artifact license before enabling distribution. |

## 6. Compliance follow-ups before public release

1. Publish repository and put its URL in `NOTICE` / source offer (OD-04).
2. Run `./gradlew :app:dependencies` and archive full transitive license report; resolve any non-Apache transitives.
3. Remove Shizuku dependencies and dead dropped-feature code/assets once build can verify compilation.
4. Record exact glibc tarball provenance/version and include LGPL source offer.
5. Provide GPL/LGPL written source offer and in-app notices for Release APK; verify `NOTICE`/`LICENSE` pack into assets.
6. Confirm `google-flow` extension ownership/license; re-verify render bundle package contents before hosting.
