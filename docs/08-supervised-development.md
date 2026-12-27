# 08 — Supervised Development Workflow

**Status:** proposed. **Date:** 2026-12-26

## 1. Loop

Use bounded cycles: spec, implementation, tests, review, human approval. One cycle changes one milestone slice. Stop conditions are failing tests, missing on-device evidence or ambiguous product behavior.

Never let an agent approve its own destructive shell action or merge a PR. Human approval remains the final gate.

## 2. Repository instructions

Keep project constraints in `AGENTS.md` and ADRs. Add a short `CONSTRAINTS.md` before implementation. It should enforce public APIs, no privileged core features, GPL notices, no Python, no secret logs and no claim of guaranteed survival.

## 3. MCP baseline

Keep context7 for library APIs and Android/Compose docs. Keep GitHub for issues and PR review. Keep adb for device checks. Keep browser/search for official vivo and Android evidence. Keep memory and sequential thinking only if they improve bounded work; never let MCP state replace repository files.

Before each release, run an MCP/evidence audit: inventory tools, required permissions, network destinations, pins and data retention.

## 4. CI

GitHub Actions runs lint, unit tests, license checks and debug/release builds on a PC runner. Android Gradle compilation requires JDK, SDK and NDK. Signing secrets live in GitHub encrypted secrets or an external signer; never in repository files.

A device/adb matrix runs only in controlled self-hosted work because emulator/CI cannot prove OriginOS lifecycle behavior.

## 5. Device validation

For iQOO I2221: build, install, launch, post notifications, test PRoot, start FGS, background the app, swipe recents, kill UI process, kill engine process, reboot and force-stop. Record evidence in `research/raw/`.

No claim is complete without command, build, package, API level and result.

## 6. Review gates

Every change has spec, standards and risk review. Fresh review rounds check logic, security, privacy, performance, tests and scope. Inline findings are fixed or explained before merge.

AI-generated screenshots and UI claims require on-device visual review. The final human remains responsible for branding and ROM support decisions.

## 7. Skills

Project-level skills should be limited to exact needs and reviewed for instructions, MCP use and secret exposure. Catalog AAS stack is the baseline; project-specific SKILL.md files cover repository commands and review workflow.
