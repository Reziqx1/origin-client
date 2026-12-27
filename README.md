# Origin Client

OriginOS-exclusive coding-agent client for vivo/iQOO. Incremental fork of AntiGem v2.0.9 (GPL-3.0-or-later). Kotlin + Jetpack Compose, Gradle Kotlin DSL; dedicated `:engine` run process pending R-15 evidence.

Target device: iQOO I2221, Android 17, OriginOS 7.

- Release `applicationId`: `origin.clt`
- Debug `applicationId`: `origin.dbg`
- Both exactly 10 characters with a dot (ADR-002); Termux relocation depends on the length.

Status: docs-first scaffold plus recovered AntiGem v2.0.9 baseline. M1 fork bootstrap in progress — see [Roadmap](docs/04-roadmap.md).

## Docs

| Doc | Purpose |
| --- | --- |
| [Product brief](docs/00-product-brief.md) | User request, target user, pillars, scope, success criteria |
| [AntiGem 2.0.9 teardown](docs/01-references/antigem-2.0.9.md) | What the reference client contains and what to reuse or drop |
| [External clients](docs/01-references/external-clients.md) | Most-starred coding-agent clients, phone clients, patterns to adopt or reject |
| [Android-native clients](docs/01-references/android-clients.md) | Ranked Android coding-agent apps, runtime/build patterns, adopt/reject findings |
| [AntiGem alternatives and forks](docs/01-references/antigem-alternatives.md) | Newer ranked alternatives, 266-fork ecosystem, modern-targetSdk PRoot and licence traps |
| [OriginOS 7 integration](docs/01-references/originos-7.md) | Island, Liquid Glass, public vs internal APIs, fallback ladder |
| [Product design](docs/02-design.md) | Information architecture, core flows, customisation, visual direction |
| [Architecture](docs/03-architecture.md) | Modules, agent runtime, OriginOS bridge, security, quality gates |
| [Roadmap](docs/04-roadmap.md) | Milestones from fork bootstrap to stable release |
| [Decisions](docs/05-decisions.md) | ADR log and open decisions |
| [Research backlog](docs/06-research-backlog.md) | Open questions and concrete probes |
| [ROM and runtime](docs/07-rom-and-runtime.md) | Device evidence, ROM policy, Android 17 constraints, runtime and provider stack |
| [Supervised development](docs/08-supervised-development.md) | Bounded agent loop, review gates, CI, device validation, skills/MCPs |
| [License inventory](docs/09-license-inventory.md) | Third-party components, licenses, sources and compliance follow-ups |
| [Constraints](CONSTRAINTS.md) | Hard project constraints |

## Repository layout

```
docs/          Product, design, architecture and research notes (upstream AntiGem docs also live under docs/)
research/raw/  Reproducible probe output from the target device and reference APK
app/           Upstream AntiGem v2.0.9 Android app source (fork base)
agy_ide_bridge/, netcap/, scripts/, termux-*  Upstream runtime/build source
```

## Licence

GPL-3.0-or-later, inherited from AntiGem v2.0.9. Keep upstream copyright, `LICENSE`, `NOTICE` and source availability. Do not bundle vivo proprietary assets.
