# OriginOS 7 integration research

**Probe date:** 2026-12-26
**Scope:** features needed for Origin Client on vivo/iQOO. No root, Shizuku, ADB, LSPosed or hidden APIs were used.
**Raw output:** `research/raw/originos-7/`

## 1. Device baseline (Verified)

| Field | Value |
| --- | --- |
| Brand / model | iQOO, `I2221` |
| Android | 17 |
| OS name | OriginOS 7 |
| OS version props | `ro.vivo.os.version=17.0`, `ro.vivo.os.name=vos` |
| Build | `PD2352CF_EX_A_17.2.10.3.W30` |
| App environment | AntiGem embedded Termux; no root used |

## 2. OriginOS 7 design language

**Reported (official announcement coverage, Sep 2026):** OriginOS 7 adds a Liquid Glass-like design with a "Premium Texture" engine offering Realistic, Natural and Soft blur styles, translucent layers, dynamic lighting, interactive lock screens and a more customisable Control Centre.

**Verified on system image (static inspection):**

- `/system/framework/vivo-framework.jar` references `com.spacesystem.materialsdk` types (`Material`, `Builder`, `Scene`, `Scene$GlassSetting`, `Scene$UiMode`, `Material$OnSceneChangedListener`, `Material$OnErrorListener`) and blur/Liquid-Fusion hooks such as `setWindowLiquidFusionAbsorbColor`, `setWindowLiquidFusionSmoothRatio`, `setWindowLiquidFusionCornerSmoothTransition`, `setViewGlassEffectDispersion`, `setViewGlassEffectTimelineEnable`, `setViewGlassEffectLensRefraction`.
- Log strings warn when `com.spacesystem.materialsdk` is missing: third-party apps cannot assume the same integration path as system apps.
- `vivo-res.apk` contains `res/raw/shader_liquid_glass_effect.agsl`, `originui_*` animations (springs, rom13.5/rom14/rom17 variants) and resources `vivo_qs_liquid_glass_*`.
- SystemUI and SystemUIPlugin contain Island diagrams (`assets/vivo_overseas_atomic_island_diagram*.json`) and `island.superx.*` fields.

**Design consequence:** treat `com.spacesystem.materialsdk` as unavailable until an official third-party SDK proves otherwise. Build our own Compose glass renderer (blur, tint, rim light, noise, lens distortion if cheap) with performance tiers. We may study stock values for calibration but must not bundle system shaders, JSON diagrams or fonts.

## 3. Origin Island / atomic notifications

### 3.1 Official public route (Reported — vivo Open Platform docs)

Sources:

- Access process: https://dev.vivo.com.cn/documentCenter/doc/894 (updated 2025-08-31)
- Technical protocol: https://dev.vivo.com.cn/documentCenter/doc/896 (updated 2025-09-02)
- Product rules: https://dev.vivo.com.cn/documentCenter/doc/895 (updated 2025-09-03)
- Push-channel guide: https://help.aliyun.com/zh/document_detail/3030718.html (updated 2026-04-29)

Key facts from those docs:

- Access is gated. The app must already be listed in the vivo app store, then apply by email to `oosyztz@vivo.com`. Review takes 7–10 working days, followed by UI/UX review and permission provisioning.
- Once allowed, a normal Android notification carries Bundle extras:
  - `notification.superx.operation`: `0` create, `1` update, `2` end.
  - `notification.superx.template`: card template 1–5.
  - `notification.superx.baseInfos`, `notification.superx.infos`, `notification.superx.shortInfos`, `notification.superx.island`: Bundles with content.
  - `notification.superx.scene`: approved scene string (e.g. `DELIEVERY`, `NAVIGATION`).
  - `notification.superx.clickResp`: PendingIntent for tap/card.
  - `notification.superx.showNotify`: fall back to a regular notification if atomic display fails.
  - `notification.superx.displays`: bitmask of allowed surfaces (notification, lock screen, status bar, home widget, AOD, Magic Box, suggestion).
- Island capsule payload (`notification.superx.island`):
  - Left: `island.superx.leftTemplate=1` (image + text), `leftInfo.icon`, `leftInfo.content`.
  - Right: `island.superx.rightTemplate`: `1` pulse/wave, `2` progress ring, `3` loading dots, `4` text + image, `5` image + text, `6` capsule text.
  - Right fields: `icon`, `content`, `progressValue`, `progressColor`, `progressBgColor`, `progressState`, `loadingColor`, `waveColor`, `waveState`, `capsuleContent`, `capsuleBgColor`, `clickResp`.
  - `island.superx.showTime` max 180 s. `island.superx.islandClick`: `0` open card, `1` open landing page, `2` tap feedback only.
- Product limits: updates at most every 10 seconds; entry auto-cleared after 2 h without update; max life 8 h; status-bar capsule hides automatically while the landing activity is foreground.
- Prohibited: ads/marketing, private data (names, message content, anything sensitive) on the public capsule. Use desensitised labels.

### 3.2 Android 16+ live updates route (Assumed, must test)

Web reports and community modules say OriginOS 7 can route Android 16 "live update" / promoted ongoing notifications to Island, gated by notification permission and possibly a whitelist. Confirm against Android 17 APIs on the device before designing around it. This could be the best zero-approval route for self-distributed builds if it works.

### 3.3 Fit for a coding agent

Island is a glanceable live activity, not a chat log. Candidate mapping once access exists:

| Agent state | Left | Right | Card |
| --- | --- | --- | --- |
| Planning / thinking | app icon + "Working" | loading dots or pulse | current step, elapsed |
| Editing / running tool | app icon + "Editing" / "Testing" | progress or loading | file count, step, safe project alias |
| Approval required | app icon + "Approval" | pulse/text | risk summary + open action |
| Run finished | app icon + "Done" / "Failed" | text/icon | checks summary + open action |

Privacy default: no repository name, file path, prompt text, command or code snippet on Island, lock screen or AOD. Show only generic status + count, or user-approved project alias.

If official access is denied or delayed, fallback ladder:

1. Android 16 live-update ongoing notification (if supported and effective on Island).
2. Standard ongoing notification with actions + in-app capsule in the status-bar safe area.
3. Widgets and Quick Settings tile.

### 3.4 On-device evidence of protocol keys (Verified static)

`vivo-framework.jar`, `SystemUI.apk` and `SystemUIPlugin.apk` contain the `island.superx.*` and `notification.superx.*` keys documented above, plus `vivo_trans_island_mode` and `vivo.originisland.illumination_compensation`. This matches the public protocol. Do not depend on undocumented keys.

## 4. Integration ladder

| Tier | Surface | Availability | Core? |
| --- | --- | --- | --- |
| 0 | In-app Origin capsule, glass surfaces, haptics, motion | Always | Yes |
| 1 | Standard notifications with actions, live updates (Android 16+), widgets, Quick Settings tile, shortcuts, share intents, split screen, predictive back | Public Android APIs | Yes |
| 2 | vivo Atomic Notifications / Origin Island extras, vivo push | Requires vivo approval and listed app | Optional enhancer |
| 3 | `com.spacesystem.materialsdk`, hidden framework APIs | System / privileged; not a public third-party contract | No |
| — | Root, Shizuku, LSPosed, ADB-only features | User-device modification | Never required |

## 5. Background survival and notifications

Android and OriginOS can still freeze or stop background work. "Not get killed" is not absolute. The goal is to survive normal pressure (screen-off, task swipe, UI death, memory trim) and recover honestly from force-stop, reboot or extreme power saving.

### 5.1 Why runs die

- Task swipe can finish the activity task; services in the same process can be torn down if not protected.
- OriginOS battery management can freeze or kill long background work unless the app has a foreground service and the user allows background high power use.
- Low memory can kill the UI process while the service process continues, or kill both.
- User force-stop kills all processes and blocks restart until the user opens the app again.
- Doze/App Standby delays alarms and network; exact-alarm permissions do not make an agent immune.

### 5.2 Survival ladder (target, verify before claiming)

1. **Engine ownership:** active runs, PTY workers and foreground service live in a dedicated engine process. UI death does not cancel runs.
2. **Foreground service:** correct current Android type (`specialUse` unless a better fit is verified), honest ongoing notification, stop/pause actions, `START_STICKY`, `onTaskRemoved` handling. No hidden service.
3. **Persisted lease:** append run events and heartbeat to disk before UI render. On relaunch, compare lease to last event; replay from log or mark `Interrupted`.
4. **Scoped wake lock:** hold partial wake lock only while actively running/streaming; release on Pause, WaitingApproval, Done, Failed, Cancelled.
5. **Battery exemption:** ask only when the user starts a long/background run. Explain the tradeoff before opening the public `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` dialog. Never prompt on first launch.
6. **OriginOS run-protection guidance:** in-app checklist for notifications, battery setting, auto-start / high background power consumption and locking the app in recents. Use verified public settings intents; fall back to app details. Labels and paths need R-13.
7. **Recovery:** detect stale engine lease on next launch. Offer Resume from checkpoint / Retry / View log. Never silently rerun destructive steps after force-stop or reboot.

### 5.3 Notification rules

- Need `POST_NOTIFICATIONS`, an ongoing notification while a run is active, and one-tap Open action.
- Pause/Stop actions live on the notification; destructive Stop asks for confirmation in-app unless the run is already failed.
- No prompts, paths, repo names, commands or code on lock screen, AOD, Island, widgets or notifications by default.
- Quick Settings tile: pause/resume or open run picker; no destructive action without opening the app.

### 5.4 Probes

See R-07, R-13, R-14, R-15, R-17 in `docs/06-research-backlog.md`.

## 6. Open probes

See `docs/06-research-backlog.md`. Priority: live-update behavior on OriginOS 7, notification extras whitelist behavior, materials SDK third-party reachability, exact stock tokens for calibrating our renderer.
