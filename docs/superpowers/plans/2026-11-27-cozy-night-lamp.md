# Cozy Night Lamp Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Turn the native Colors of Noise app into the warm, readable, quiet Night Lamp interface while keeping every existing sound, feature, and playback behavior.

**Architecture:** Refresh the Compose UI in place. First introduce the Night Lamp tokens and pure text/timer helpers, then replace the glass surfaces with opaque paper surfaces, add a shared `PlayerBar`, redesign home/editor/sheets, and finish with a cached light layer, adaptive motion, accessibility and cleanup. `NoiseService`, `NoiseEngine`, `NoiseDsp`, `Sound` and the audio path are untouched; the only service-adjacent change is a UI-only starting flag in `MainActivity`.

**Tech Stack:** Kotlin, Jetpack Compose (BOM 2024.10.01), Material 3, Foundation, JUnit 4. No new dependencies.

**Spec:** `docs/superpowers/specs/2026-11-26-cozy-night-lamp-design.md`

## Global Constraints

- Branch is `cozy-ui`; work in the Android module under `android/`.
- minSdk 26, targetSdk 35, compileSdk 35, JDK 17.
- No new Gradle dependencies, fonts, bitmaps, network calls or permissions.
- No changes to audio DSP, loudness, fade curves, service lifecycle, media session or notification behavior.
- No changes to the `SavedSound` / `Draft` / `Params` schema or to `SoundStore` persistence.
- Palette, typography, radii, motion tokens and copy are exactly those in the spec.
- Minimum text size 12.5sp; body text 15sp; no all-caps labels.
- Every interactive target is at least 48×48dp; text rows use `heightIn`, not fixed heights.
- No transparency, blur, backdrop sampling or glass. Surfaces are opaque.
- No animation while paused or idle. The only recurring animation is one slow breath while playing, and it is disabled in Lite/reduced motion.
- Full tier samples sound visuals at 30fps; Lite at 20fps. Stop the loop when paused, hidden or not loaded.
- The four noise colors are the light, not the UI accent. Brass is for slider/focus/links/toast; cream fills primary and selected controls.
- Preserve current behavior: quick taps always start/pause a quick sound; new sounds are prepended; edits keep their list position.
- Every task ends with `./gradlew assembleDebug` passing and its own commit.

## Review Focus

These are the five conditions most likely to break for a real user, in order. Each gets a check in the task that owns the code.

1. **Playback start is slower than the press.** The UI must show `Starting…` promptly, never claim the sound is playing, and clear on success, error or a 4-second timeout. Tested in Task 3.
2. **A saved sound is playing and the user taps the matching quick-color stone.** The stone must not look selected, and tapping it must still start a quick sound, not pause the saved one. Tested in Task 4.
3. **A timer is running while the user moves between home, editor and the playback sheet.** The readout and ring must stay correct, and the editor must not hide the timer. Tested in Tasks 1, 3 and 5.
4. **A long-press reorder starts on a row the user meant to scroll or tap.** Scrolling and a normal tap must still work, with no accidental reorder. Tested in Task 4.
5. **The phone is paused, idle or in power save.** No ambient loop may keep running, and the Lite tier must stay static. Tested in Task 7.

---

### Task 1: Night Lamp tokens and pure text/timer helpers

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/Theme.kt`
- Create: `android/app/src/main/java/com/deepbrown/noise/UiText.kt`
- Test: `android/app/src/test/java/com/deepbrown/noise/UiTextTest.kt`

**Interfaces:**
- Consumes: nothing new.
- Produces: the Night Lamp palette tokens, `Motion` tokens, and these pure functions:
  - `fun formatSoundCount(count: Int): String`
  - `fun formatTimerReadout(remainingMs: Long): String?`
  - `fun timerProgress(remainingMs: Long, totalMs: Long): Float`
  - `fun playerReadout(remainingMs: Long, statusText: String?): String?`
  - `fun noiseSubtitle(colorLabel: String): String`

- [ ] **Step 1: Write the failing tests**

Create `UiTextTest.kt`:

```kotlin
package com.deepbrown.noise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiTextTest {
    @Test
    fun soundCountsReadNaturally() {
        assertEquals("0 sounds", formatSoundCount(0))
        assertEquals("1 sound", formatSoundCount(1))
        assertEquals("6 sounds", formatSoundCount(6))
    }

    @Test
    fun timerReadoutUsesMinutesThenMinutesColonSeconds() {
        assertNull(formatTimerReadout(0L))
        assertNull(formatTimerReadout(-1L))
        assertEquals("11 min left", formatTimerReadout(11 * 60_000L))
        assertEquals("2 min left", formatTimerReadout(120_000L))
        assertEquals("1:59 left", formatTimerReadout(119_000L))
        assertEquals("0:45 left", formatTimerReadout(45_000L))
    }

    @Test
    fun timerProgressIsClamped() {
        assertEquals(0f, timerProgress(0L, 60_000L), 0.0001f)
        assertEquals(0.5f, timerProgress(30_000L, 60_000L), 0.0001f)
        assertEquals(1f, timerProgress(90_000L, 60_000L), 0.0001f)
        assertEquals(0f, timerProgress(30_000L, 0L), 0.0001f)
    }

    @Test
    fun timerWinsOverStatusInThePlayer() {
        assertEquals("12 min left", playerReadout(12 * 60_000L, "Previewing"))
        assertEquals("Previewing", playerReadout(0L, "Previewing"))
        assertNull(playerReadout(0L, null))
    }

    @Test
    fun noiseSubtitleIsSentenceCase() {
        assertEquals("Green noise", noiseSubtitle("Green"))
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `cd android && ./gradlew testDebugUnitTest`
Expected: FAIL with unresolved references to `formatSoundCount`, `formatTimerReadout`, `timerProgress`, `playerReadout`, `noiseSubtitle`.

- [ ] **Step 3: Implement the helpers**

Create `UiText.kt` with the signatures above.

Timer rules: `totalSeconds = (remainingMs + 999) / 1000`; at 120 seconds or more return `"${(totalSeconds + 59) / 60} min left"`; below that return `"${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')} left"`. Return `null` for non-positive time. `timerProgress` returns `0f` when `totalMs <= 0`, otherwise clamps `remainingMs / totalMs` to `0f..1f`. `playerReadout` returns the timer text first, then `statusText`. `noiseSubtitle` returns `"$colorLabel noise"`.

- [ ] **Step 4: Run the tests to verify they pass**

Run: `cd android && ./gradlew testDebugUnitTest`
Expected: BUILD SUCCESSFUL, all existing tests plus the new `UiTextTest` pass.

- [ ] **Step 5: Apply the Night Lamp tokens**

In `Theme.kt`, replace the palette values with the exact colors from the spec (`Ground`, `GroundDeep`, `Surface`, `SurfaceHigh`, `SurfaceHigher`, `Hairline`, `Text`, `TextSecondary`, `TextMuted`, `Brass`, `Ink`, the four noise colors, `Danger`, `DangerPanel`, `DangerInk`). Keep the existing public names used by call sites (`Bg`, `Surface`, `SurfaceHigh`, `Hairline`, `OnSurface`, `OnSurfaceVariant`, `LabelMuted`, `Track`, `Ink`, `Brass`, `Danger`, `DangerInk`, etc.) so the app still compiles; map `Bg` to Ground, `Track` to GroundDeep and `LabelMuted` to TextMuted. Add `SurfaceHigher` and `GroundDeep` as needed. Update the old glass/solid tokens to the nearest opaque warm values until Task 2 removes them; do not leave a translucent value.

Update `AppTypography` to the spec scale: `titleLarge` 28/34, `titleMedium` 15/22, `bodyMedium` 15/22, `bodySmall` 13/19, `labelMedium` 12.5/17, `labelSmall` 12.5/17. Update `Numeric` to 12.5sp. Update `AppShapes` to 28/22/20/16/14/10 as specified.

Add the `Motion` tokens `PressMs = 90`, `StateMs = 220`, `EnterMs = 320`, `ExitMs = 200`, `BloomMs = 700`, `BreathSeconds = 8f`, keep `EaseOut`/`EaseInOut`, and keep the existing aliases until their call sites are updated.

- [ ] **Step 6: Build**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 7: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/Theme.kt \
        android/app/src/main/java/com/deepbrown/noise/UiText.kt \
        android/app/src/test/java/com/deepbrown/noise/UiTextTest.kt
git commit -m "feat: add Night Lamp tokens and UI text helpers"
```

---

### Task 2: Opaque paper surfaces and primitives

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Sheets.kt`
- Modify call sites in: `HomeScreen.kt`, `EditorScreen.kt`

**Interfaces:**
- Consumes: Night Lamp palette and `Motion` from Task 1.
- Produces these surface helpers, replacing the old glass/solid helpers:
  - `fun Modifier.paperFill(shape: Shape, accent: Color? = null, strong: Boolean = false): Modifier`
  - `fun Modifier.paperPanel(shape: Shape, accent: Color? = null, strong: Boolean = false): Modifier`
  - `fun Modifier.paperChip(shape: Shape): Modifier`
  - `fun Modifier.paperRow(shape: Shape, accent: Color? = null): Modifier`
  - `fun Modifier.floatingFill(shape: Shape, accent: Color? = null): Modifier`
  - `fun Modifier.floatingPanel(shape: Shape, accent: Color? = null): Modifier`
  - `fun Modifier.recess(shape: Shape): Modifier`
  - `fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true)` (the `accent` parameter is removed; the button is always cream with Ink content)

- [ ] **Step 1: Replace the surface helpers**

In `Components.kt`, implement the helpers with opaque `Surface`/`SurfaceHigh`/`SurfaceHigher` fills and hairline rims. `paperFill` uses a vertical gradient from `SurfaceHigh` to `Surface`; `paperRow` uses `Surface` with a 7–9% accent wash; `floatingFill` uses `SurfaceHigh`; `floatingPanel` adds the rim; `recess` uses `GroundDeep` with a top highlight. Keep `NoIndication` and `pressable`, and use `Motion.PressMs` in the press animation.

Replace all uses of `glassFill`, `glassPanel`, `glassChip`, `glassFlat`, `solidSurface` and `solidPanel` in the app with the matching new helper, then delete the old helpers. Do not leave an unused translucent helper.

- [ ] **Step 2: Update the shared primitives**

- `PrimaryButton`: 48dp minimum height, cream fill (`Text` to a slightly darker cream), 1dp white rim, `Ink` icon and label; disabled uses `SurfaceHigh`/`LabelMuted`. Update the `NameSheet` call to stop passing `accent`; if `NameSheet.accent` is now unused, remove it and update the App call.
- `SheetTitle`: Fraunces 24sp/30. `SheetSubtitle`: DM Sans 13sp/19.
- `NameField`: 56dp minimum, `paperPanel` with a 16dp radius, 15sp text, 13sp placeholder.
- `ActionRow`: 60dp minimum, 15sp label, 20dp icon.
- `HairlineDivider`: keep 1dp, use the new hairline.
- `ColorOrb`: keep the lit-sphere drawing; reduce the white highlight slightly so the pigments stay muted.

- [ ] **Step 3: Build**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL with no unresolved `glass*`/`solid*` calls.

- [ ] **Step 4: Check the surfaces on the emulator**

Install and capture the home screen:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb shell am force-stop com.deepbrown.noise
adb shell am start -n com.deepbrown.noise/.MainActivity
adb exec-out screencap -p > /tmp/opencode/night-lamp-surfaces.png
```

Expected: warm espresso/cream surfaces, no visible transparency or blur, and no text disappearing into a background.

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/main/java/com/deepbrown/noise/Sheets.kt \
        android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt
git commit -m "feat: replace glass surfaces with opaque paper materials"
```

---

### Task 3: Shared PlayerBar, timer ring and starting state

**Files:**
- Create: `android/app/src/main/java/com/deepbrown/noise/PlayerBar.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/App.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/MainActivity.kt`

**Interfaces:**
- Consumes: `paper*`/`floating*` helpers, `UiText` helpers, `Motion`, `AudioVisuals`.
- Produces:
  - `@Composable fun PlayerBar(title: String, subtitle: String, accent: Color, orbColor: Color, playing: Boolean, starting: Boolean, timerRemainingMs: Long, timerTotalMs: Long, statusText: String?, visuals: State<AudioVisuals>, onOpen: (() -> Unit)?, onToggle: () -> Unit, onOpenTimer: () -> Unit, modifier: Modifier = Modifier, playDescription: String = "Play", pauseDescription: String = "Pause")`
  - `@Composable fun rememberTimerRemaining(timerEndWall: Long): Long` in `Components.kt`
  - `fun HomeScreen(..., timerEndWall: Long, timerMin: Int, starting: Boolean, ...)`
  - `fun EditorScreen(..., timerEndWall: Long, timerMin: Int, starting: Boolean, onOpenPlayback: () -> Unit, ...)`
  - `fun ColorsOfNoiseApp(..., starting: Boolean, ...)`.

- [ ] **Step 1: Add the timer composable**

In `Components.kt`, implement `rememberTimerRemaining` with a one-second `LaunchedEffect` loop that stops when the timer is zero or past. Use it from both screens instead of duplicating the countdown.

- [ ] **Step 2: Implement `PlayerBar`**

Use the 88dp floating surface from the spec. The layout is a row: 52dp orb with halo, a body column (title 19sp Fraunces, subtitle 13sp), a timer/status readout, and the 52dp play switch. The body is clickable only when `onOpen != null`; the switch is its own clickable; the readout is its own 48dp clickable that calls `onOpenTimer`. This avoids nested clickable semantics.

Draw the timer ring around the switch with `drawArc` using `timerProgress(timerRemainingMs, timerTotalMs)` and a 2dp stroke, only while `timerRemainingMs > 0`. When a timer is first set, animate the sweep from 0 to the current progress over 400ms; the one-second countdown can update without a new entrance animation. Readout precedence: `starting` shows `Starting…`; otherwise `playerReadout(timerRemainingMs, statusText)`.

Give the body the content description `Open $title`, the switch `Play`/`Pause`, and the readout `Playback settings`. The play switch fires a `TextHandleMove` haptic on press. Do not animate the card background. While playing, the orb halo may follow `visuals.value.level` with at most ±4% scale and ±5% alpha; no other part of the card moves.

- [ ] **Step 3: Add the starting state in MainActivity**

Add `private val starting = mutableStateOf(false)`.

Set it true in `startPlayback` only when `ui.value.playing` is false, and false in `pausePlayback`, `discardPreview` and when the service snapshot reports `playing == true` or a non-null `error`. Clear it in `onServiceConnected` when the snapshot is already playing. Add a `LaunchedEffect(starting.value)` in the content that clears it after 4000ms. Pass `starting = starting.value` to `ColorsOfNoiseApp`.

Add `starting: Boolean` to the app signature and pass it to both screens. Do not change the service.

- [ ] **Step 4: Wire both screens**

`HomeScreen` uses `rememberTimerRemaining(timerEndWall)`, `timerTotalMs = timerMin * 60_000L`, `onOpen = { onOpenNowPlaying() }`, `onOpenTimer = onSettings`, and its existing play toggle. Remove the old player-chip timer text and the old `PlayerCard` call.

`EditorScreen` uses the same composable, `onOpen = null`, `statusText = if (previewing) "Previewing" else "Preview"`, `onOpenTimer = onOpenPlayback`, and `playDescription = "Play preview"` / `pauseDescription = "Pause preview"`.

In `App.kt`, pass `onOpenPlayback = { sheet = HomeSheet.Playback }` to the editor. The playback sheet can overlay the editor; dismissing it returns to the editor.

- [ ] **Step 5: Build and verify the three player paths**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

Install and check:
- Tap a saved sound: the player appears and, if the service is slow, shows `Starting…`; once audio starts it shows the pause icon.
- Set a 15-minute timer: `15 min left` and the ring appear on home.
- Open the editor: the timer remains visible; tapping the readout opens Playback; tapping the editor card body does nothing; tapping the switch toggles preview.

Capture the two player states with `adb exec-out screencap -p > /tmp/opencode/player-home.png` and `/tmp/opencode/player-editor.png`.

- [ ] **Step 6: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/PlayerBar.kt \
        android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/App.kt \
        android/app/src/main/java/com/deepbrown/noise/MainActivity.kt
git commit -m "feat: add shared player bar with timer and starting feedback"
```

---

### Task 4: Home screen and quick-color shelf

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/App.kt` if a copy constant changes.

**Interfaces:**
- Consumes: `PlayerBar`, `rememberTimerRemaining`, `formatSoundCount`, `noiseSubtitle`, `paper*` helpers, `DragGlyph`.
- Produces:
  - `fun DragGlyph(tint: Color, size: Dp)` in `Components.kt`
  - Updated in place: `ColorSelector`, `HomeHeader`, `SoundsHeader`, `SoundRow`, `SavedToast`, `EmptySounds`.
  - `HomeScreen` keeps the signature from Task 3.

- [ ] **Step 1: Update the home header and section header**

`HomeHeader`: title 28sp Fraunces; settings button 48dp target with an 18dp tune glyph; no other header action.

`SoundsHeader`: section title 22sp; trailing `${formatSoundCount(count)}` at 12.5sp muted; 48dp add button. Remove the leading-zero count.

- [ ] **Step 2: Rebuild the quick-color shelf**

Keep four equal columns in an 84dp row, no surrounding card. Orbs are 44dp when quick-selected, 34dp otherwise; labels are 12.5sp; touch target is the full column. A selected quick stone gets the 8% wash and semibold label. When a saved sound is playing, the matching stone gets only the passive 6% pool from `activeColor`; do not report it as selected and do not enlarge it.

Tapping a stone calls `onSelect`; the existing `quickColor`/`activeColor` wiring stays. Fire one haptic tick when a stone starts playback.

- [ ] **Step 3: Update the saved list**

Rows are at least 76dp. Orb 32dp, title 15.5sp, subtitle 13sp using `noiseSubtitle`, overflow 48dp. Keep the continuous list surface and the first/last rounded corners; update the custom rim color to the new hairline and remove any accent border. The active row gets a 7% sound-color wash and a static 10dp play/pause glyph in the subtitle row; remove the animated status dot.

Keep the long-press reorder gesture, lift 1.02, haptics, auto-scroll and accessibility Move up/Move down actions. Change the hint to `Hold a sound to move it` at 12.5sp with a 14dp `DragGlyph`. A normal tap on a saved row still plays/pauses it and fires one haptic tick; a vertical swipe still scrolls and must not start a drag.

- [ ] **Step 4: Update the empty state, toast and page spacing**

Empty state: `Nothing saved yet` 26sp Fraunces, one 15sp sentence, 48dp `Create a sound` button, three 44dp preset chips. Keep the static rings and footer copy at 12sp.

Saved toast: 36dp minimum, `floatingFill`/rim, 12.5sp, sits 12dp above the player. The saved sound is added at the top by existing code; do not change persistence.

Set the home LazyColumn content padding to 16dp horizontal and 112dp bottom when the player is loaded, 24dp otherwise. Remove the local timer countdown now that Task 3's helper is used.

- [ ] **Step 5: Verify home behavior**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

On the emulator:
- Play a saved Green sound. Confirm the Green quick stone has only a soft pool, not a selected wash or larger orb.
- Tap the Green quick stone. Confirm it starts/pauses a quick Green sound and does not touch the saved sound.
- Scroll the list with a normal swipe. Confirm nothing reorders.
- Long-press a row, drag it over another, release. Confirm it moves once and the haptic fires.
- Confirm the count reads `6 sounds` and the empty state can be reached by clearing app data on a disposable emulator install. Capture it before re-adding sounds.

Capture `/tmp/opencode/home-night-lamp.png`.

- [ ] **Step 6: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/main/java/com/deepbrown/noise/App.kt
git commit -m "feat: redesign home around the Night Lamp shelf"
```

---

### Task 5: Editor screen

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/App.kt`

**Interfaces:**
- Consumes: `PlayerBar`, `rememberTimerRemaining`, `paper*` helpers, `Motion`, `formatSoundCount` not needed here.
- Produces: updated `EditorScreen` signature from Task 3; internal editor components remain in `EditorScreen.kt`.

- [ ] **Step 1: Update the header and presets**

Header: 48dp back button, title 22sp Fraunces, 48dp cream Save button with a 16dp check and 15sp label. Use `Ink` on cream; disabled save is `SurfaceHigh` with `LabelMuted`.

Preset row: 44dp chips, 7dp color dots, 13sp labels, 12.5sp `Start from`. Add a 24dp right-edge fade only while `rememberScrollState().value < maxValue`. Tapping a preset still fills the draft, does not select it, and keeps its existing haptic tick.

- [ ] **Step 2: Update the depth hero and colors**

Depth field: keep 236dp, 28dp radius, warm dark gradient, sound-color pool and wave. Number 52sp Fraunces Display; `Deepness` and Hz 12.5sp; grip 40×10dp; two strata in Lite and four in Full; hint 12.5sp. Remove the field's heavy shadow. Haptic every 10% only when the rounded step changes.

Compact color selector: 48dp row, 20dp orbs, 12.5sp labels, active `SurfaceHigher` wash and cream label.

- [ ] **Step 3: Update the tabs, parameter card and slider**

Tabs: 48dp high, 13sp, active cream pill with `Ink`, selected semantics. Parameter card uses `paperPanel` with a 20dp radius. Rows have 18dp padding and no fixed height; label 15sp SemiBold, value 12.5sp numeric, description 13sp. Slider is 44dp tall with a 6dp recessed track, brass fill and an 8×24dp tactile thumb; remove the quarter tick marks. Haptic every 20% only, plus at the ends.

Keep the existing group contents and `onChange` mapping exactly.

- [ ] **Step 4: Update the preview hint and bottom player**

Remove `rememberInfiniteTransition` from `PreviewHint`; use a static 13sp tooltip. In `App.kt`, add a `LaunchedEffect(showPreviewHint)` that sets the local dismissed flag after 8 seconds. The hint still disappears on the first preview.

Use `PlayerBar` with `onOpen = null`, the timer helpers and `onOpenPlayback`. Ensure the content has 140dp bottom padding so the player never covers the last control.

- [ ] **Step 5: Verify the editor**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

On the emulator:
- Open the editor, drag the depth hero, switch Body/Air/Water/Motion, change a slider, choose a color, apply a preset.
- Start a preview; confirm the status reads `Previewing`, the timer readout appears if a timer is set, and tapping the player card body does nothing.
- Tap the timer readout; confirm Playback opens over the editor and dismisses back to it.
- Confirm the preview hint fades after 8 seconds or after the first preview.

Capture `/tmp/opencode/editor-night-lamp.png`.

- [ ] **Step 6: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/main/java/com/deepbrown/noise/App.kt
git commit -m "feat: redesign the sound editor for the Night Lamp"
```

---

### Task 6: Sheets, dialogs and copy

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/Sheets.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt` (dialog)
- Modify: `android/app/src/main/java/com/deepbrown/noise/App.kt` (rename placeholder)

**Interfaces:**
- Consumes: `paper*`/`floating*`, `PrimaryButton`, `SheetTitle`, `SheetSubtitle`, `SliderTrack`, `Motion`.
- Produces: no new public API; updated sheet and dialog visuals.

- [ ] **Step 1: Update the sheet shell and action rows**

`Sheet`: `containerColor = Ground`, 28dp top radius, 50% scrim, 40×4dp handle, content on a `SurfaceHigh`-to-`Ground` gradient. No transparency.

Sound menu: grouped `paperPanel`, 60dp rows, 15sp labels, 20dp icons, hairline between Edit and Rename. Delete panel uses the warm danger panel and `DangerInk`.

- [ ] **Step 2: Update playback choices**

Volume: 15sp label, 12.5sp numeric value, 44dp slider.

Timer and fade choices: 44dp high, 13sp, active cream fill with `Ink`; include `selected` semantics and haptics. Keep the exact option lists and values. Keep the sheet subtitle copy.

- [ ] **Step 3: Update the name sheet and dialog**

Name sheet: title 24sp, subtitle 13sp, 56dp field, 48dp cream primary button. In `App.kt`, change the rename placeholder from `Placeholder text` to `Sound name`. Keep auto-focus, select-all and keyboard save.

Confirm dialog: 28dp radius, 22sp Fraunces title, 14sp body, 48dp buttons; cancel neutral, destructive warm clay.

- [ ] **Step 4: Verify**

Run: `cd android && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL.

On the emulator open the sound menu, Rename, Playback and Delete confirmation. Confirm every option is readable, selected states are visible, the rename placeholder is `Sound name`, and the delete flow still stops a playing sound only after confirmation.

Capture `/tmp/opencode/playback-sheet.png` and `/tmp/opencode/rename-sheet.png`.

- [ ] **Step 5: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/Sheets.kt \
        android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/main/java/com/deepbrown/noise/App.kt
git commit -m "feat: warm up sheets and dialogs"
```

---

### Task 7: Cached light layer, motion and adaptive performance

**Files:**
- Modify: `android/app/src/main/java/com/deepbrown/noise/Atmosphere.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Theme.kt` (only if a motion token is still unused or misnamed)
- Modify: `android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/App.kt`
- Modify: `android/app/src/main/java/com/deepbrown/noise/Components.kt` (press/timing)
- Test: `android/app/src/test/java/com/deepbrown/noise/VisualTierTest.kt`

**Interfaces:**
- Consumes: Night Lamp tokens, `AudioVisuals`, `Motion`.
- Produces:
  - `internal fun chooseVisualTier(isLowRam: Boolean, powerSave: Boolean, animatorsEnabled: Boolean): VisualTier`
  - `internal fun shouldDowngradeVisuals(totalFrameNanos: Long, frames: Int, thresholdNanos: Long = 28_000_000L): Boolean`
  - `@Composable fun rememberVisualTier(): State<VisualTier>` (was `VisualTier`)
  - `@Composable fun rememberAudioVisuals(scope: () -> FloatArray?, bands: () -> FloatArray?, playing: Boolean, tier: VisualTier, onJank: () -> Unit = {}): State<AudioVisuals>`
  - `@Composable fun LivingAura(color: Color, tier: VisualTier, playing: Boolean, modifier: Modifier = Modifier)` (no `visuals`; the light is cached, the player/depth keep the audio visuals).

- [ ] **Step 1: Write the failing tier tests**

Create `VisualTierTest.kt`:

```kotlin
package com.deepbrown.noise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisualTierTest {
    @Test
    fun deviceSignalsChooseTheTier() {
        assertEquals(VisualTier.Lite, chooseVisualTier(true, false, true))
        assertEquals(VisualTier.Lite, chooseVisualTier(false, true, true))
        assertEquals(VisualTier.Lite, chooseVisualTier(false, false, false))
        assertEquals(VisualTier.Full, chooseVisualTier(false, false, true))
    }

    @Test
    fun aSlowFrameWindowDowngradesButAFastOneDoesNot() {
        assertTrue(shouldDowngradeVisuals(totalFrameNanos = 60L * 30_000_000L, frames = 60))
        assertFalse(shouldDowngradeVisuals(totalFrameNanos = 60L * 16_000_000L, frames = 60))
        assertFalse(shouldDowngradeVisuals(totalFrameNanos = 0L, frames = 0))
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `cd android && ./gradlew testDebugUnitTest`
Expected: FAIL with unresolved `chooseVisualTier` and `shouldDowngradeVisuals`.

- [ ] **Step 3: Implement the tier state and jank guard**

In `Atmosphere.kt`, add the pure helpers. `chooseVisualTier` returns Lite when any signal is true. `shouldDowngradeVisuals` returns true when `frames > 0` and the average frame time exceeds the threshold.

Change `rememberVisualTier` to return a `MutableState<VisualTier>` (initialised from the device signals). Change `rememberAudioVisuals` to accept `onJank`. Keep a separate `lastFrame` and, only in Full, accumulate raw `withFrameNanos` deltas; after 60 frames call `onJank()` once if the average exceeds 28ms, reset the window, and let the screen set the tier to Lite. Do not add a frame loop that runs while paused or idle.

Update Home and Editor to use the state and pass `onJank = { tierState.value = VisualTier.Lite }` (the `tier` value used by the visuals is read from that state). The existing 20/30fps sampling stays.

- [ ] **Step 4: Make the aura a cached layer**

Replace the per-frame `drawLivingAura` with a static `drawLivingLight(color, tier)` that draws one or two soft radial pools. `LivingAura` draws the static layer; when `playing && tier == Full` it wraps that layer in a `graphicsLayer` driven by one `rememberInfiniteTransition` breath (8 seconds, ±3% scale and a small alpha change). When paused or Lite, draw the same layer with a fixed transform and no animation. On color change the caller's 500ms `animateColorAsState` changes the static color.

Remove the old `visuals` usage from the aura. The player orb and depth field continue to use `AudioVisuals`.

- [ ] **Step 5: Apply the motion timings**

Use the Motion tokens in `App.kt` for screen transitions: incoming content rises 24dp over `EnterMs`; outgoing content drops 16dp over `ExitMs`. Player entrance rises 12dp over 260ms; toast entrance is 220ms. Set color transitions to 500ms. Keep press at 90ms. Where a screen has the tier, use 150ms finite fades in Lite; the system animator scale still disables finite Compose animations globally. Remove the remaining infinite hint animation and any shadow on the depth field. Slider haptics are every 20%; depth haptics every 10%.

- [ ] **Step 6: Run tests and build**

Run: `cd android && ./gradlew testDebugUnitTest assembleDebug`
Expected: BUILD SUCCESSFUL; `VisualTierTest` and `UiTextTest` pass.

- [ ] **Step 7: Verify motion and idle cost**

On the emulator:
- With playback paused, watch the screen for 10 seconds; no aura, orb or hint animation should run.
- Play a sound; the aura should breathe slowly and the orb should respond to the sound without the whole screen repainting.
- Disable animators (`adb shell settings put global animator_duration_scale 0`), relaunch, and confirm the aura is static; restore the setting to 1 afterwards.
- Confirm the Lite path can be forced by enabling power save (`adb shell settings put global low_power 1`), relaunching, and checking the static path; restore to 0 afterwards.

- [ ] **Step 8: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise/Atmosphere.kt \
        android/app/src/main/java/com/deepbrown/noise/Theme.kt \
        android/app/src/main/java/com/deepbrown/noise/HomeScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/EditorScreen.kt \
        android/app/src/main/java/com/deepbrown/noise/App.kt \
        android/app/src/main/java/com/deepbrown/noise/Components.kt \
        android/app/src/test/java/com/deepbrown/noise/VisualTierTest.kt
git commit -m "feat: breathe with one cached light layer and adaptive motion"
```

---

### Task 8: Accessibility, copy audit, cleanup and final verification

**Files:**
- Modify as needed: all UI files under `android/app/src/main/java/com/deepbrown/noise/`
- Delete: unused old `PlayerCard`, `drawPlayerAura`, old glass helpers, unused imports and old tokens
- Verify: `android/app/src/test/java/com/deepbrown/noise/`

**Interfaces:**
- Consumes: everything prior.
- Produces: the shippable branch; no new API.

- [ ] **Step 1: Remove dead UI and fix the copy**

- Delete the old `PlayerCard`/`drawPlayerAura` if any call sites remain, and delete any unused glass/solid aliases.
- Fix the rename placeholder in `App.kt` to `Sound name` if Task 6 did not.
- Replace remaining `${n}` counts with `formatSoundCount`, remaining `Green Noise` subtitles with `noiseSubtitle`, and any `Hold and drag to reorder` with `Hold a sound to move it`.
- Remove every `10.sp`, `10.5.sp`, `11.sp`, `11.5.sp` and `12.sp` text size. The minimum is 12.5sp. Search with `grep -RIn "fontSize = 1[0-2]\\." android/app/src/main/java/com/deepbrown/noise` and inspect every hit; 12.5sp is the only allowed size beginning with `12.`.

- [ ] **Step 2: Audit semantics and touch targets**

For every clickable control, ensure a 48dp target, a content description where the label is not self-describing, and selected state on quick colors (quick playback only), tabs, timer and fade choices. Add heading semantics to `My sounds`, `Colors of Noise`, `Playback` and the editor section titles where appropriate. Keep the reorder Move up/Move down actions. The player body, switch and timer readout must be three distinct accessibility actions.

Audit haptics: one tick for quick-color start, play/pause, a saved row play, preset apply, save success, timer/fade choice, and reorder start/swap. No haptic on load or timer tick. Sliders tick every 20%; the depth hero every 10%.

Spot-check the final palette against the contrast values in the spec with a contrast checker: cream, secondary, muted and brass text on their surfaces ≥4.5:1; control rims and focus rings ≥3:1; `Ink` on cream and brass ≥4.5:1.

Capture the UI hierarchy and inspect clickable bounds:

```bash
adb shell uiautomator dump /sdcard/window.xml
adb shell cat /sdcard/window.xml | tr '>' '>\n' | grep 'clickable="true"'
```

Expected: no visible app control smaller than 96×96px at the emulator's 320 density (48dp), except the 10dp/14dp decorative icons that sit inside a larger target.

- [ ] **Step 3: Verify font scaling**

```bash
adb shell settings put system font_scale 1.3
adb shell am force-stop com.deepbrown.noise
adb shell am start -n com.deepbrown.noise/.MainActivity
adb exec-out screencap -p > /tmp/opencode/home-font-1.3.png
# open the editor and capture it too
adb shell settings put system font_scale 1.0
```

Expected: no clipped titles, no overlapping player/subtitle, no controls pushed off-screen. Restore 1.0 and relaunch.

- [ ] **Step 4: Run the full verification**

```bash
cd android
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
```

Expected: BUILD SUCCESSFUL for all three; the release APK is at `android/app/build/outputs/apk/release/app-release.apk`.

Install the debug build, then capture the final set: home paused, home playing, editor, playback sheet, rename sheet, confirm dialog. Confirm the four noise colors, quick play, saved playback, editor preview, timer, fades and background playback still work. Check the dark-room acceptance: no pure white surface and no sudden bright flash on launch, play or pause.

- [ ] **Step 5: Check the diff for accidental audio changes**

Run: `git diff --stat UX-Design...HEAD` and review the changed files. No audio, service or persistence files may change: `NoiseService.kt`, `NoiseEngine.kt`, `NoiseDsp.kt`, `Sound.kt`, `SoundStore.kt`, `AndroidManifest.xml` and the Gradle files must be untouched. `MainActivity.kt`, the new `UiText.kt`, tests and docs are expected. Confirm no new dependencies.

- [ ] **Step 6: Commit**

```bash
git add android/app/src/main/java/com/deepbrown/noise \
        android/app/src/test/java/com/deepbrown/noise
git commit -m "chore: polish accessibility, copy and final Night Lamp details"
```

---

## Self-review notes

- The spec's palette, typography, surfaces, home, editor, sheets, motion, performance, accessibility and copy sections each map to Task 1–8 above.
- The only intentional implementation decision left out of the spec's "Left to builder" list is the frame-time guard: Task 7 implements it with `shouldDowngradeVisuals`.
- No task changes the DSP, service or persistence. Task 8 explicitly checks this.
- The plan keeps the existing font files and adds no dependency.
