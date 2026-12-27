# 05 — Decisions

Format: ADR-lite. New decisions append at the bottom. Superseding a decision updates its status.

## ADR-001 — Incremental fork of AntiGem v2

**Status:** accepted (2026-12-25, carried from project memory)
**Context:** Need own coding-agent client with OriginOS focus. Clean-room rewrite risks losing mature agent bridge and Linux environment.
**Decision:** Start as an incremental fork of AntiGem (`github.com/antigem/antigem`, GPLv3). Replace modules one at a time. Keep `main` buildable. Publish alpha/beta early, stable after quality gates.
**Consequences:** Must keep GPLv3 compliance, new name/icon/package, source availability. Clean-room rewrite remains optional later.

## ADR-002 — Separate identity from AntiGem

**Status:** accepted; revised 2026-12-27 after CI run `52112031244` rejected dotless `applicationId` in manifest merger
**Decision:** New package, label, icon, authorities and deep links before any build leaves the device. Working label: Origin Client. Both the release and debug `applicationId` must be **exactly 10 characters** if we keep AntiGem's Termux relocation (verified in upstream `docs/change-package-name-and-icon.md`; byte-for-byte rewrite of `/data/data/com.termux`). Android manifest merger also requires a `.` in the package name, so the IDs are `origin.clt` (release) and `origin.dbg` (debug). The earlier placeholder `io.github.reziqx1.originclient` violates the length rule, and dotless `originclnt`/`originclnd` fail manifest merging; both are withdrawn for build identities. `namespace` can stay `ai.antigem` initially.
**Consequences:** No `ai.antigem` package or authority strings remain in our app identity. GPL notices preserved. Final `applicationId` needs OD-01 but any candidate over 10 characters requires rebuilding/renaming the Termux bootstrap (out of scope); any candidate must contain at least one dot.

## ADR-003 — OriginOS / vivo-iQOO exclusive

**Status:** accepted; revised 2026-12-26 after user clarified "perfect OriginOS(VIVO/iQOO) exclusive"
**Context:** Primary device is iQOO I2221 on OriginOS 7. The user wants an exclusive client for vivo/iQOO, not a generic Android app with an OriginOS theme.
**Decision:** Release product supports vivo/iQOO devices running OriginOS only. A neutral fallback may remain in debug builds for emulator/CI tests. Feature design assumes OriginOS 7 and public vivo/Android APIs; non-vivo behavior is not a product requirement.
**Consequences:** No investment in Pixel/Samsung/other OEM styling or guarantees. Island/glass calls still need runtime capability checks because OriginOS versions and models differ. Whether release builds hard-block non-vivo devices stays open (OD-08).

## ADR-004 — Public APIs only for core workflow

**Status:** accepted
**Context:** Reference app uses privileged-looking capabilities (accessibility, Shizuku, VPN, device admin, legacy targetSdk 28). Our product should be trustworthy and installable normally.
**Decision:** Core workflow uses public Android/vivo APIs. No root, Shizuku, ADB pairing, LSPosed, accessibility automation, device admin or `WRITE_SECURE_SETTINGS`. `com.spacesystem.materialsdk` and other hidden framework APIs are not dependencies.
**Consequences:** Some effects need our own renderer or official approval. Root-module tricks are out of scope.

## ADR-005 — Live status works through a fallback chain

**Status:** accepted
**Context:** Origin Island exposes public Atomic Notification extras only after vivo approval; Android 16 live updates may also surface there on OriginOS 7, but that is unverified.
**Decision:** Derive all live surfaces from one run-state publisher. Always implement in-app capsule + standard ongoing notification + widget/tile. Add Android live update if device probe confirms. Add vivo Atomic Notification extras only behind capability/approval checks. Never make core status depend on Island.
**Consequences:** Extra adapter work, but no blocked launch if approval is denied. Need redaction tests for every payload.

## ADR-006 — In-house glass renderer, no proprietary assets

**Status:** accepted
**Decision:** Build Liquid Glass-style materials in Compose with quality tiers. Do not bundle Vivo shaders, fonts, diagrams, JSON or system resources. Study stock for calibration only.
**Consequences:** More design-system work; full control over performance and licensing.

## ADR-007 — Docs-first research scaffold before app code

**Status:** accepted (2026-12-26)
**Decision:** Start the project with research, product, design and architecture docs plus raw probe evidence. App module starts in M1 after fork bootstrap.
**Consequences:** Clear scope and evidence trail before touching the fork.

## ADR-008 — Drop non-core reference features from v1

**Status:** accepted
**Context:** AntiGem 2.0.9 includes voice/Jarvis, mini-app runtime/store, VPN capture, accessibility automation, device admin and Shizuku.
**Decision:** Exclude them from v1. Revisit only with an ADR tied to serious workflow value.
**Consequences:** Smaller permission surface, faster build, clearer product story.

## ADR-009 — Survival is a first-class subsystem

**Status:** accepted (2026-12-26)
**Context:** User added "better strategies to not get killed". Reference components share the default app process; UI/task death and OriginOS power policy can end long runs.
**Decision:** Run engine lives in a dedicated `:engine` process that hosts the foreground service and owns active runs. Persist events before render; derive all surfaces from engine state. Use public survival ladder: FGS → user-approved battery exemption → verified OriginOS guidance → stale-lease recovery. Release wake locks when idle. Recovery after force-stop or reboot asks before resuming.
**Consequences:** IPC boundary, replay logic and lifecycle tests required. No root/Shizuku. Cannot guarantee survival against user force-stop or extreme OS policy; UX states this honestly.

## ADR-010 — Fork baseline is AntiGem v2.0.9

**Status:** accepted (2026-12-26)
**Context:** Upstream HEAD is on `v3.0.0-beta.7` (2026-12-25), while the installed reference and APK teardown are 2.0.9. Tag `v2.0.9` (commit `dad91faa`, 2026-12-16) matches versionCode 169 and the 22,787,722-byte release APK; it is also the final v2 update.
**Decision:** Import and fork tag `v2.0.9`. Do not track the v3 beta line; review v3 commits later only for GPL-compatible cherry-picks (e.g. UI work or bug fixes).
**Consequences:** Stable source baseline matches the teardown and skill assumptions. v3's Eta-inspired UI redesign is not inherited. Upstream fixes after 2.0.9 must be ported deliberately.

## ADR-011 — ROM target (withdrawn)

**Status:** withdrawn (2026-12-26), superseded by ADR-003
**Reason:** AGENTS.md requires vivo/iQOO OriginOS as the only release target; global/India/China ROMs are debug/CI fallback only. No separate global-first product.

## ADR-012 — Kotlin Compose and dedicated engine runtime

**Status:** accepted (2026-12-26)
**Context:** The repo needs native Android lifecycle handling, streaming UI and process recovery. Existing reference code is broad and contains fragile shared-process assumptions.
**Decision:** Build UI and Android integration in Kotlin/Compose. Use coroutines/Flow, Room/DataStore and a dedicated `:engine` process for authoritative runs. Keep PRoot/Linux CLI runtime behind R-19 and process survival behind R-15.
**Consequences:** Modern targetSdk work is mandatory. UI-only rewrites can continue while the runtime spike proves the process boundary. No survival or PRoot claim becomes accepted until on-device evidence exists.

## ADR-013 — OpenCode and Codex provider adapters

**Status:** accepted (2026-12-26)
**Context:** OpenCode docs expose sessions, events and permission replies; Codex docs expose app-server JSON-RPC streaming and approval requests. Claude Code remains a provider candidate.
**Decision:** Implement provider-neutral run events. Launch with OpenCode plus Codex, because both have documented machine interfaces. Add Claude Code only after local CLI/package protocol evidence is complete.
**Consequences:** Extra adapter work but better replay and approval consistency. Provider event replay remains provider-agnostic in `:agent:runtime`.

## ADR-014 — Supervised automated development

**Status:** accepted (2026-12-26)
**Context:** Cross-device Android work requires CI builds and on-device lifecycle tests. AI changes need bounded scope and review gates.
**Decision:** GitHub Actions for build/lint/tests/license; adb/self-hosted work for device-only probes; bounded spec→build→review loops; human approval for risk and merge. Evidence under `research/raw/`; decisions under `docs/05-decisions.md`.
**Consequences:** Delivery continues from this host; release builds need Gradle/SDK/NDK tooling or CI. Device evidence cannot be replaced by emulator or static review.

## ADR-015 — Language and build stack

**Status:** accepted (2026-12-26)
**Context:** AntiGem v2.0.9 uses Kotlin/Java + Gradle/AGP, a Go bridge for external CLIs, and Python release scripts.
**Decision:** UI/Android in Kotlin + Compose, Gradle Kotlin DSL. Retain Go bridge only for external CLIs; write no new Go. No Python anywhere — replace release scripts with shell/Gradle tasks. CI builds debug/release APKs.

## M1 implementation notes (2026-12-27)

Source-level bootstrap is in place; see M1 progress in `docs/04-roadmap.md`. All app identity changes follow ADR-002 (`origin.clt`/`origin.dbg`, 10 chars with a dot; `namespace ai.antigem` retained). Dropped-feature code remains compile-only in places (Shizuku imports, netcap, mini-app classes/assets) until a build environment can verify deletion; Shizuku's manifest permission is stripped from the merged APK. CI workflow `.github/workflows/ci.yml` is green on debug build/tests/signature/artifact (run `52139410168`); dotless candidate IDs failed manifest merging and were replaced by dotted IDs. A signed debug APK installed and launched on ADB target `emulator-5554` (Android 17); physical iQOO device evidence is still pending. License inventory lives in `docs/09-license-inventory.md`; publish the repository URL and source offer (OD-04) before binaries leave this machine.

## Open decisions

| ID | Question | Needed by | Note |
| --- | --- | --- | --- |
| OD-01 | Final product name, package, visual identity | Before M1 rename | User input needed; avoid official vivo implication. Release and debug package names must each be exactly 10 characters (ADR-002) |
| OD-02 | Minimum SDK | M1 | Fork starts at 24; raising to 26/28 may simplify |
| OD-03 | Launch providers | M3 | OpenCode + Codex proposed in ADR-013; Claude Code later |
| OD-04 | Repository home and public name | M1 | Must publish source for GPL compliance |
| OD-05 | Primary market | M4 | OriginOS/vivo-iQOO only (ADR-003); global/India/China ROMs are debug/CI fallback |
| OD-06 | Whether remote workstation sync is v1 | M3 | Reference has remote cluster; may defer |
| OD-07 | Whether to keep script shortcuts/Control Center service | M5 | Only if rebuilt cleanly |
| OD-08 | Hard-block non-vivo devices in release builds, or installable-unsupported? | M1 | Exclusivity is decided; enforcement level is not |
