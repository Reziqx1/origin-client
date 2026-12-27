# Project notes for coding agents

## What this is

Origin Client is an OriginOS-exclusive coding-agent client for vivo/iQOO. Release `applicationId`: `origin.clt`; debug: `origin.dbg` (both exactly 10 characters with a dot, ADR-002). Working title and identity remain subject to OD-01.

Target device: iQOO I2221, Android 17, OriginOS 7.

## Rules

- Read `docs/05-decisions.md` before changing architecture or platform strategy.
- Fork approach: incremental fork of AntiGem v2 under GPLv3. Keep license notices and source availability. Never reuse the `ai.antigem` package.
- Mark every research claim as **Verified**, **Reported**, or **Assumed**. Add device, OS build, APK version and command/URL.
- Core features use public APIs only. Do not add root, Shizuku, ADB or LSPosed requirements.
- Exclusive product: vivo/iQOO OriginOS is the only supported target. Neutral fallback is allowed only in debug/test builds.
- Survival is a feature: keep the engine independent of the UI process, keep an honest ongoing notification, persist run state, and test against OriginOS kill behavior. Never claim the OS cannot kill the app.
- Never bundle Vivo system resources, fonts, shaders, wallpapers or proprietary assets. Build our own renderer.
- Keep docs concise. Update `docs/05-decisions.md` when a decision changes.
- No Python in this project.
- Never delete `.git`, force-push or run destructive filesystem/git commands without explicit user confirmation.

## Layout

- `docs/` product, design, architecture, roadmap, ADRs, plus upstream AntiGem docs imported with the fork.
- `research/raw/` small, reproducible probe output. No APKs or system dumps.
- `app/`, `agy_ide_bridge/`, `netcap/`, `scripts/`, `termux-*` upstream AntiGem v2.0.9 source pending M1 cleanup.
