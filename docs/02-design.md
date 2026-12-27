# 02 — Product design

**Status:** v0 direction for prototyping. Tune against OriginOS 7 on the primary device before locking tokens.

## 1. Design direction

**Instrument, not toy.** A precise mobile workbench that happens to live inside OriginOS. Quiet surfaces, strong hierarchy, glass only where it separates layers of action from content.

Three rules:

1. **Code and diffs are sacred.** Never render code over busy glass. Reading surfaces stay opaque or near-opaque.
2. **Glass marks chrome.** Composer, navigation bar, sticky status capsule, sheets and Island-style live card can use Liquid Glass depth. Lists and code do not.
3. **Stock belongs to the OS.** Use the device's system sans/mono fonts and match OriginOS rhythm, sizes and motion. Do not ship a skin that fights the launcher and Control Centre.

## 2. Information architecture

### Root destinations

| Tab | Content |
| --- | --- |
| **Work** | Active run banner, projects, recent sessions, new session |
| **Terminal** | Standalone terminal sessions, saved commands |
| **Settings** | Appearance, workflow, providers, live surfaces, privacy |

Three tabs keep the root calm. A session opens as a full-screen workspace with its own segmented navigation.

### Session workspace

```
┌─────────────────────────────────────┐
│ Project / branch        ● Running   │  sticky status header
│ Chat      Changes      Terminal     │  segmented control
├─────────────────────────────────────┤
│                                     │
│  Plan / messages / tool cards /     │  opaque reading surface
│  approval cards / inline diffs      │
│                                     │
├─────────────────────────────────────┤
│ Composer (glass)                    │
│ [model pill] [approval mode]   Send │
└─────────────────────────────────────┘
```

- **Chat:** plan, assistant output, tool cards, approval prompts, concise diffs with "Open in Changes".
- **Changes:** file tree + diff viewer; accept/reject per file or hunk when provider supports it; checkpoint timeline.
- **Terminal:** session-bound shell at workspace root, plus background job list.

### Key screens

1. **First run:** pick provider, sign in or paste key (stored encrypted), choose default workspace, optional background permission. No carousel.
2. **Work:** active run card at top; project list grouped by last activity; session row shows state, branch, elapsed and change count.
3. **New session:** project, goal, model, approval mode (Ask / Auto-edit / Full-auto with clear warnings), start.
4. **Session:** as above. Status header always reflects the single run state.
5. **Approval sheet:** action title, exact command or diff, risk label, affected paths, buttons: Deny, Allow once, Always allow this pattern.
6. **Review summary:** checks run, pass/fail, files changed, checkpoint actions (restore code, restore chat, fork).
7. **Settings:** presets first, fine controls under expandable groups.

## 3. Core flows

### Start and run

1. User opens Work → New session → picks project and model → enters goal.
2. Session opens immediately; composer collapses into a live progress strip while running.
3. Tool cards stream in timeline. Risky actions raise an approval sheet and a notification.
4. Sticky header and live surfaces show one state: Running / Needs approval / Paused / Done / Failed.

### Approve from outside the app

1. Approval needed → ongoing status becomes "Approval needed"; notification with Open action; Island/live capsule updates if available.
2. Tap opens session directly with approval sheet already expanded.
3. Allow once, Always allow pattern, or Deny. Result returns to timeline and live surfaces.

### Leave and return

1. User backgrounds the app while a run continues. A foreground service keeps it alive with an honest notification.
2. Origin Island / live update / in-app capsule shows phase changes only (no code, paths or prompts).
3. Return shows exact state, including elapsed and whether reconnect happened.

### Survive an interruption

1. Screen-off, recents swipe or UI-process death does not stop the engine run.
2. Reopening binds to the live run and shows only missed events, replayed from the persisted log.
3. If the engine died, show "Run interrupted at <step>" with Resume from checkpoint / Retry / View log. Never silently rerun a destructive step.
4. Force-stop or extreme battery saver ends the run visibly. No ghost "Running" state, no fake spinner.

### Review and finish

1. Run ends → status becomes Done or Failed; notification is dismissible; success haptic if enabled.
2. User opens Changes, reviews files, runs tests from a quick action, restores a checkpoint or starts a follow-up.
3. Session summary offers commit message draft or copy patch; never auto-commits or auto-pushes.

## 4. OriginOS-native feel

### Typography

- Use `sans-serif` system family so OriginOS provides the stock face; do not bundle Vivo fonts.
- Use `monospace` system family for terminal and code; optional open-source code font later.
- Proposed scale (sp): display 30, title 22, section 17, body 15, label 13, caption 12, code 12.5–14 user adjustable.
- Large title collapses into a compact top bar on scroll, like stock apps.

### Shape and spacing

- Base grid: 4 dp; page margin 20 dp phone, 28 dp tablet/landscape.
- Radii: small control 12 dp, card 22 dp, sheet 28 dp top corners, pill 999 dp.
- Touch targets: minimum 48 dp, even in compact density.
- Avoid mixing pill and square language on the same row.

### Material and glass

| Level | Use | Recipe (target) |
| --- | --- | --- |
| **Solid** | Reading cards, code, diffs, list rows | 96–100% opaque layer |
| **Veil** | Section headers, sticky bars, subtle chrome | backdrop blur ~16 dp, 70% tint, 1 px top highlight |
| **Glass** | Composer, bottom navigation, live capsule, sheets | backdrop blur ~28 dp, 55% tint, bright rim, faint dispersion gradient |
| **Aura** | Root background only | Slow low-contrast colour field sampled from accent/wallpaper tone |

- Render glass ourselves in Compose. No `com.spacesystem.materialsdk`, no Vivo shaders or assets.
- Quality tiers: High (blur + rim + dispersion), Balanced (blur + rim), Low/Solid (tint + rim only). Auto fall back in battery saver, reduced transparency or if frame time misses budget.
- Never stack more than one blur layer. Never blur scrolling content under another scrolling list.

### Colour (provisional)

| Token | Dark | Light |
| --- | --- | --- |
| Canvas | `#08090B` | `#F5F6F8` |
| Surface-1 | `#111317` | `#FFFFFF` |
| Surface-2 | `#171A20` | `#ECEFF3` |
| Text primary | `#F4F6FA` | `#0B0D12` |
| Text secondary | `#A5ACBA` | `#5A6270` |
| Hairline | `#1FFFFFFF` | `#14000000` |
| Accent (Origin Blue) | `#4C8DFF` | `#1F6FEB` |
| Success / Warn / Danger | `#38C793` / `#F4B740` / `#FF5D5D` | darker equivalents |

These are starting values, not measured OriginOS tokens. Calibrate after capturing stock screenshots in light and dark.

### Motion

- Springs for sheets, segment indicator, capsule expand/collapse; timed curves for progress and fades.
- Budget: micro 120–160 ms, standard 220–280 ms, large 320–400 ms; no motion over 500 ms in the main workflow.
- Respect system animator scale and our "Reduced" mode. Streaming text never animates layout.
- Predictive back for sheets and session stack.

### Haptics

- Light tick: segment switch, tab change, pill toggle.
- Medium: send prompt, start run.
- Success pattern: run done, checks passed.
- Error pattern: failed run or denied permission.
- Never buzz per token. Respect system haptics setting.

## 5. Live surfaces

| Surface | Content default | Content "detailed" optional |
| --- | --- | --- |
| In-app capsule | icon + state + elapsed | state + current phase + step count |
| Ongoing notification | state + elapsed, actions Open / Pause / Stop | phase text, safe project alias |
| Origin Island / live update (if available) | icon + short state; loading/progress on right | generic phase + progress, never secrets |
| Home widget (Active run) | state, elapsed, session alias, Pause/Open | change count and checks |
| Quick Settings tile | active state; tap opens run picker or pauses | — |

**Never** on lock screen, AOD, Island or widget: prompts, file paths, repo names (unless alias enabled), command text, diffs, tokens, account names or error logs.

## 6. Customisation model

### Presets

- **Stock:** OriginOS-faithful light default, balanced glass, standard density, system motion/haptics.
- **Clear:** deeper glass, softer background, compact density.
- **Solid:** minimal blur, maximum contrast, quieter motion.
- **Custom:** unlocked after editing any control.

### Controls

| Group | Options |
| --- | --- |
| Appearance | System / Light / Dark; accent (Origin Blue, wallpaper-based, custom); background aura on/off |
| Material | Glass intensity; quality High / Balanced / Solid; reduce transparency |
| Layout | Density Comfortable / Compact; start page Work / Terminal / Last session; large title on/off |
| Text | Code font size; terminal font size; send on Enter |
| Motion & touch | Motion Full / Reduced; haptics System / Full / Minimal / Off |
| Workflow | Default approval mode; default model per project; auto-open Changes after edits; keep screen on while terminal foreground |
| Run protection | Status checklist (notifications, battery exemption, OriginOS background settings); test background run; keep-run-alive preference |
| Live surfaces | Island/live updates Off / Minimal / Detailed; widget session alias; notification actions |
| Data | Export/import settings; clear diagnostics; manage workspaces |

Rules: every control needs a one-line explanation only when non-obvious. No dead toggles. Preview glass controls live in place.

## 7. Accessibility and edge cases

- Body text and UI controls meet WCAG AA; code themes meet AA in both modes.
- Glass never lowers text contrast below AA; if background is unknown, use overlay tint scrim.
- Support font size up to 200% without clipping primary actions; allow wrapping in segmented controls or switch to scrollable tabs.
- State is shown by icon + text, not colour alone.
- TalkBack: announce run state changes once, never per token; label all icon buttons; group diff lines sensibly.
- Landscape, foldables, tablets and split screen: session uses list-detail; terminal keeps keyboard shortcuts; no hard-coded phone widths.
- Empty states explain the next action; no fake data.
- Offline and reconnecting states are explicit; errors name the failing piece and offer Retry / Copy details.
