# Project Constraints

- Target vivo/iQOO devices running OriginOS only; non-vivo builds are debug/CI only.
- Core uses public Android and vivo APIs only.
- No root, Shizuku, ADB pairing, LSPosed, accessibility automation, device admin or hidden APIs.
- Fork AntiGem v2.0.9 and preserve GPLv3 source/notices.
- No Python in project scripts or release tooling.
- UI and app engines: Kotlin/Jetpack Compose, coroutines/Flow, Room/DataStore.
- Dedicated engine process is conditional on R-15 evidence.
- Modern targetSdk 37 PRoot runtime is conditional on R-19 evidence; no targetSdk 28 fallback.
- Never claim kill immunity or guaranteed background survival.
- Live/Island surfaces derive from engine state and remain private.
- Destructive actions require explicit approval; deny always wins.
- New dependencies require license review and smallest necessary scope.
- Commit only after relevant tests and review; device claims need adb/build/package evidence.
