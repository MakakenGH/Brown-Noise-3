# Colors of Noise: cozy Night Lamp redesign

Date: 2026-11-26
Status: design draft for approval
Branch: `cozy-ui` (based on `UX-Design`)
Scope: native Android app (`android/`)

## Intent

Make the existing Colors of Noise app feel like a warm bedside object rather than
a premium audio dashboard, without touching the journey, features or audio
behavior. The target device is a Samsung Galaxy A27, so the interface must stay
smooth and quiet on a mid-range phone.

The user likes the journey (quick colors, saved sounds, editor, preview,
playback settings), the features (four noise colors, saved sounds, presets,
deepness and six texture controls, sleep timer, fades, background playback) and
the audio. Those stay. This work changes presentation, motion and interaction
quality only.

## Why Night Lamp

The app is already calm, but it reads as twilight glass and audio-tool chrome:
many translucent panels, tiny 10–12sp labels, ruler-like sliders, a bright
per-sound UI accent, and continuous ambient movement. At night, that is
stimulating and a little technical. Cozy comes from warm materials, generous
type, low contrast, tactile feedback and one slow breath of light, not from more
glow.

Night Lamp makes the sound the light. The interface itself becomes espresso,
cream and brass; the selected noise color appears only in the orb, the hero
light and the player switch. The journey is untouched and the drawing cost goes
down.

## Goals

- A warm, tactile, bedtime-friendly visual identity that is recognisably this
  app, not a generic dark audio UI.
- Readable typography and touch targets that hold up on a 6.7" phone, including
  larger system font scales.
- One coherent motion language: immediate press feedback, calm state changes,
  one slow breath while playing, stillness while paused.
- Noticeably cheaper rendering than today, with no visual compromise on the
  A27.
- Clear feedback for every action, including playback arming, selection, save,
  reorder and timer.
- Keep every existing feature and every existing saved sound.

## Non-goals

- No changes to audio synthesis, DSP, loudness, fades, service behavior, media
  session or notification.
- No new noise colors, no new sound parameters, no cloud or accounts.
- No light theme. This is a night app; a paper-white screen is wrong for sleep
  and for OLED battery.
- No new navigation model, no bottom navigation bar, no onboarding flow, no
  library import/export.
- No WebView or PWA work. The Android app is the product.

## Anti-goals

- A flashy aurora visualiser that competes with sleep.
- Glassmorphism, blur, or stacked translucent surfaces.
- Constant decorative animation while paused or idle.
- Tiny all-caps metadata, 10sp paragraphs or 32dp tap targets.
- Changing the sound character or the meaning of any control.
- A redesign that requires relearning where things are.

## Constraints

- Kotlin + Jetpack Compose, existing single-module app, minSdk 26, target 35.
- Existing fonts: Fraunces (regular/display) and DM Sans (regular/medium/
  semibold). Keep them; no new runtime font downloads and no new licences.
- No new dependencies. Existing Material 3, Foundation and Compose animation
  APIs only.
- Existing data classes (`SavedSound`, `Draft`, `Params`, `Preset`) and
  `SoundStore` schema remain compatible.
- The foreground service, `NoiseEngine`, `NoiseDsp`, `Sound` and the media
  session are out of scope except for UI-facing playback state, if a starting
  state is added.
- No new permissions.

## Approaches considered

### A. Night Lamp (chosen)

Espresso ground, cream text, brass controls and muted noise pigments. Opaque
warm surfaces, hairline rims, fewer layers, a single pool of sound-colored
light. The selected noise color lives in the living light, orbs and play switch,
not in every label and slider.

- Best fit for "cozy".
- Lowest drawing cost per frame because surfaces are opaque and static.
- Most visible change from today.

### B. Twilight, refined

Keep the ink-violet and glass identity; only enlarge type, simplify hierarchy
and calm motion.

- Lowest visual risk and preserves the current brand.
- Still reads premium-tech rather than cozy; glass remains expensive to render.

### C. Cocoon

Near-monochrome charcoal and sand; color appears only in the active orb and a
barely-there aura.

- Calmest and cheapest.
- Less playful and less inviting; colour loses its role as the product's
  identity.

Night Lamp won because it delivers the requested cosiness while still making
the four noise colors meaningful and keeping the app's character.

## The design

### Visual system

#### Palette

| Token | Hex | Use |
|---|---|---|
| `Ground` | `#17110E` | app background |
| `GroundDeep` | `#120D0A` | bottom of the static background wash |
| `Surface` | `#1E1611` | grouped lists, parameter card |
| `SurfaceHigh` | `#241A15` | player, sheets, raised panels |
| `SurfaceHigher` | `#2A1D15` | pressed/inset highlight, active sheet row |
| `Hairline` | `#F4EBDD` at 10% | 1dp rims and row dividers |
| `Text` | `#F4EBDD` | primary |
| `TextSecondary` | `#C9B6A0` | body and subtitles |
| `TextMuted` | `#A08A74` | metadata, hints, descriptions |
| `Brass` | `#E3B77F` | slider fill, focus rings, links, toast rim, quiet highlights |
| `Ink` | `#2B1B10` | text/icons on cream and brass |
| `WhiteNoise` | `#EFE3D2` | White noise orb |
| `BrownNoise` | `#C98B62` | Brown noise orb |
| `PinkNoise` | `#D5A1A1` | Pink noise orb |
| `GreenNoise` | `#9FB38C` | Green noise orb |
| `Danger` | `#D98B7D` | delete/destructive |
| `DangerPanel` | `#3B1D18` | delete row background |
| `DangerInk` | `#FFDAD2` | text on danger panel |

All text pairs above pass WCAG AA on their intended surfaces (cream on
`Ground` 15.8:1, secondary 9.5:1, muted 5.7:1, brass 10.1:1; `Ink` on brass
9.0:1 and on cream 14.0:1). Verify again after any adjustment.

Rule: the noise color is the *light*, not the interface theme. Use it for:

- the active color orb and its soft pool of light;
- the active saved row's wash and status mark;
- the depth field's glow and waveform;
- the player orb, its rim and the play switch;
- the full-screen aura.

Use `Brass` for:

- slider fills, focus rings, links, the saved-toast rim and quiet text
  highlights.

Use cream (`Text`) as the fill for filled primary and selected controls:

- `Save`, `Create a sound`, `Save sound` / `Save changes`;
- the active editor tab;
- the active sleep-timer, fade and sheet choice.

Those cream fills use `Ink` for text and icons. Brass is never used as a large
filled button or a selected pill; that keeps it feeling like light on a metal
edge rather than a second brand color.

Do not tint the whole screen with the noise color, and do not use the noise
color as the fill for every slider.

#### Typography

Keep Fraunces and DM Sans.

| Role | Font | Size / line | Use |
|---|---|---|---|
| Display | Fraunces Display | 52/54sp | deepness number |
| Screen title | Fraunces | 28/34sp | home title, sheet title, empty-state title |
| Section | Fraunces | 22/28sp | "My sounds", editor title |
| Player title | Fraunces | 19/24sp | current sound name |
| Row title | DM Sans SemiBold | 15.5/21sp | saved sound names |
| Body | DM Sans Regular | 15/22sp | dialog copy, descriptions |
| Secondary | DM Sans Regular | 13/19sp | subtitles, hints, sheet copy |
| Label | DM Sans Medium/SemiBold | 12.5/17sp | chip labels, start/end labels, timer |
| Numeric | DM Sans Medium, tabular | 12.5sp | percentages, Hz, remaining time |

Minimum visible text is 12.5sp. Remove every 10sp, 10.5sp and 11sp style. Do not
use all-caps. Keep sentence case.

Line heights are generous. Avoid more than three type weights on one screen.
Number values use tabular figures.

#### Shape and surface

- Radii: 28dp hero and depth field, 22dp section/list, 20dp grouped parameter
  card, 16dp player and sheet controls, 14dp chips and tabs, 999dp only for
  circular buttons.
- Surfaces are opaque. Each panel is a flat warm fill with a 1dp hairline at 10%
  and a barely perceptible top-to-bottom gradient (max 4% lightness). No
  transparency, no blur, no backdrop sampling, no stacked glass.
- The floating player and bottom sheets may use a soft 8–12dp ambient shadow.
  Lists, cards and chips use rims, not shadows.
- Inset controls (slider grooves, text fields) use `GroundDeep` plus a 1dp
  top highlight. This gives a tactile "recessed" feel without extra layers.
- Background: `Ground` with one static, very soft radial pool (sound color at
  8–14%) behind the lower third. While playing, a single additional aura layer
  may breathe at 30fps (Full) or 20fps (Lite); while paused it is still.
- Remove the current ruler tick marks from parameter sliders. Keep the tactile
  vertical grip thumb (8×24dp) and a smooth 6dp track.

#### Spacing and layout

- Screen horizontal padding: 16dp. Content max width: 560dp, centred on tablets.
- Vertical rhythm: 8dp inside a group, 16dp between groups, 24dp around a hero,
  32dp before the footer.
- Header: 56dp min height; title baseline aligned with a 48dp settings target.
- Player bottom inset: 8dp above the navigation bar plus the bar inset; content
  scrolls under it with enough bottom padding (120dp home, 140dp editor).
- Respect display cutouts and gesture navigation via safe drawing insets.
- Touch targets are at least 48×48dp, even when the visual shape is smaller.

### Screen designs

#### Home

```
┌─────────────────────────────────────┐
│ Colors of Noise                 ⚙  │  title 28sp, gear 48dp target
│                                     │
│  ●        ●        ●        ●       │  4 equal stones, orb 44dp
│ White    Brown     Pink    Green    │  labels 12.5sp; only a quick
│                                     │  sound ever selects a stone
│ My sounds               6 sounds  + │  section 22sp, count 12.5sp
│ ┌─────────────────────────────────┐ │
│ │ ◉  Slow emerald             ⋮  │ │  row min 76dp, title 15.5sp
│ │    Green noise                  │ │  (Green stone above has a passive
│ │ ○  Rain on glass            ⋮  │ │   pool, not a selected state)
│ │    Pink noise                   │ │
│ │ ○  Deep brown               ⋮  │ │
│ │    Brown noise                  │ │
│ └─────────────────────────────────┘ │
│                                     │
│ ┌─────────────────────────────────┐ │
│ │ ◉  Slow emerald          ▶     │ │  floating player, 88dp
│ │    Green noise · 12 min left    │ │
│ └─────────────────────────────────┘ │
└─────────────────────────────────────┘
```

- Header keeps the name and a 48dp settings button with a tune glyph. No
  version label.
- Quick colors become four "stones" on a transparent shelf, not cards. Each
  column is a 48dp+ target. The selected stone gets an 8% wash of its color and
  a soft pool beneath the orb; the label becomes `Text` and semibold. The
  active orb grows 34→44dp with a spring; inactive stays 34dp. The full-screen
  aura warms to that color over 500ms.
- Quick-color selection means *a quick sound of that color is playing*. When a
  saved sound is playing, the stone of its color gets only a passive 6% pool of
  its color: no wash, no enlargement, no `selected` semantics. Tapping it still
  starts or pauses a quick sound of that color, as today. The player card and
  aura carry the saved sound's color; the stones never imply they control it.
- `My sounds` header: count as "6 sounds" (singular "1 sound"), 12.5sp muted,
  and a 48dp add button. If there are no sounds, show the empty state instead of
  the list.
- Saved list: one continuous 22dp-radius surface; rows 76dp minimum, 32dp orb,
  title 15.5sp, subtitle 13sp, 48dp overflow button. Hairlines inset 16dp. The
  active row uses a 7% sound-color wash and a small play/pause glyph in place of
  the status dot; no pulse. The list stays a single surface; do not turn every
  row into a card.
- Reorder: long-press anywhere on a row still starts reordering. The one-time
  hint becomes 12.5sp `Hold a sound to move it` with a small drag glyph, shown
  once below the section header. Keep the haptic at start and each swap, keep
  the accessibility Move up/Move down actions, and keep the 1.02 lift.
- Empty state: `Nothing saved yet` 26sp Fraunces, one 15sp sentence, a 48dp
  cream primary button `Create a sound`, and three 44dp preset chips. The
  decorative rings stay, static. Footer `Made on this phone. No internet, no
  loops.` 12sp muted.
- Floating player: 88dp high, opaque `SurfaceHigh`, 1dp rim in the sound color,
  20dp radius, 12dp bottom margin above the nav inset. 52dp orb with a soft
  halo; title 19sp Fraunces; subtitle 13sp `Green noise`. The card body opens
  the editor. The 52dp play switch toggles playback and uses the sound color,
  dark ink, and a 2dp ring around it showing the remaining timer when one is
  set. The timer readout (`12 min left`, 12.5sp) sits after the subtitle and is
  its own 48dp target; tapping it opens Playback settings without opening the
  editor. Without a timer, home has no trailing readout. The player slides in
  on load and out on stop.
- Selection semantics on the quick stones follow quick playback only. A passive
  color presence for a saved sound is visual, never announced as selected.
- Saved toast: 36dp high, solid `SurfaceHigher`, 1dp brass rim, 12.5sp, sits
  12dp above the player. Copy stays `Saved · <name>`.
- While paused, nothing on the home screen animates except user-driven press
  feedback and screen transitions.

#### Editor

- Header: 48dp round back button, centred title 22sp Fraunces (`New sound` or
  `Edit sound`), 48dp `Save` button with check glyph and 15sp label. Save is
  cream with ink text; disabled state is muted, not dimmed opacity.
- Presets: `Start from` label 12.5sp, 44dp-high chips with a 7dp color dot and
  13sp label. Horizontal scroll with a 24dp right-edge fade only when more
  content exists. The row is a starting point, not a selection: tapping fills
  the draft.
- Depth field: 236dp high, 28dp radius, warm dark gradient plus the sound-color
  pool. `78` in 52sp Fraunces Display, `Deepness` 12.5sp, cutoff `80 Hz` 12.5sp
  numeric. 40×10dp grip, 2dp wave line, four soft strata in Full and two in
  Lite. Haptic every 10% only while the rounded step changes. Hint
  `Drag to deepen` 12.5sp disappears after first drag and does not return.
- Color selector: 48dp high row, 20dp orb plus 12.5sp label per color, active
  option gets a `SurfaceHigher` wash and cream label. The color orbs remain the
  only saturated element in this part of the screen.
- Tabs: 48dp high, 13sp, `Body`, `Air`, `Water`, `Motion`. The active tab is a
  cream pill with ink text; the container is a recessed 16dp track. Selected
  semantics are announced.
- Parameter card: one opaque surface, 20dp radius. Each row is 18dp padding,
  no fixed height. Title 15sp SemiBold, value 12.5sp numeric, description 13sp.
  Slider is 44dp tall with a 6dp recessed track, brass fill, tactile thumb, no
  tick marks. Start/end labels 12.5sp. Group contents stay exactly as today:
  Body: Rumble, Width. Air: Air, Wind, Fan. Water: Rain, Drops, Plink. Motion:
  Swell, Drift.
- Bottom player: same component as home. Title is `Untitled sound` or the draft
  name; subtitle is `Green noise`. The trailing readout after the subtitle is
  `Preview` / `Previewing` at 12.5sp when no timer is set, or `12 min left` when
  one is; tapping it opens Playback settings over the editor. The player body is
  inert here (there is nowhere to open); only the 52dp play switch toggles
  preview. The 2dp ring around the switch shows timer progress. The one-time
  preview hint is a static 13sp tooltip that fades in once and auto-hides after
  8 seconds; it does not pulse forever. It points at the play switch.
- Save: if the name is blank, open the name sheet; otherwise save. A newly
  created sound becomes first in the list; editing an existing sound replaces it
  in place and keeps the user's custom order. Success returns home and shows the
  toast.

#### Sheets and dialog

- Bottom sheets: 28dp top radius, warm `SurfaceHigh` to `Ground` gradient,
  scrim 50%, 40×4dp handle. Titles 24sp Fraunces, subtitles 13sp, 20dp gaps.
- Sound menu: 60dp action rows, 15sp labels, 20dp icons, grouped surface, 1dp
  hairline between Edit and Rename. Delete is its own `DangerPanel` panel with a
  clay-red rim and `DangerInk` text.
- Playback: Volume slider 44dp high with 12.5sp value; sleep timer choices
  `Off, 15 min, 30 min, 1 hour, 2 hours`, 44dp high, 13sp; fade in choices
  `Off, 1 s, 2 s, 5 s`; sleep fade `30 s, 1 min, 5 min, 10 min, 20 min`.
  Active choices are cream fills with ink text. All choices set selected
  semantics and haptic feedback. Keep `Level, timer and how the sound enters
  and leaves.`
- Name sheet: title `Name your sound` or `Rename sound`, subtitle 13sp,
  56dp field, 48dp cream `Save sound` / `Save changes` button. Fix the rename
  placeholder from `Placeholder text` to `Sound name`. Auto-focus, select all
  when editing, done on the keyboard saves when valid, back/drag dismisses.
- Confirm dialog: 28dp radius, 22sp Fraunces title, 14sp body, 48dp buttons.
  Cancel is neutral, delete is clay red. Scrim and scale/fade exit only; no
  bounce.

### Motion and haptics

Single motion language in `Theme.kt`:

| Token | Value | Use |
|---|---|---|
| `PressMs` | 90ms | press-down scale |
| `StateMs` | 220ms | selection, color, labels |
| `EnterMs` | 320ms | screen and player entrance |
| `ExitMs` | 200ms | dismissal |
| `BloomMs` | 700ms | aura warm-up after play |
| `BreathSeconds` | 8s | one slow orb breath while playing |
| `EaseOut` | cubic-bezier(0.22, 1, 0.36, 1) | entrances, release |
| `EaseInOut` | cubic-bezier(0.65, 0, 0.35, 1) | color and light changes |

- Press: scale 0.96 for buttons, 0.98 for rows, 0.94 for color stones; no ripple,
  no flash. Press feedback starts on pointer-down, not on release.
- Home → editor: incoming fades and rises 24dp over 280ms; outgoing fades over
  160ms. Editor → home: outgoing drops 16dp over 240ms. No horizontal slide.
- Player entrance: fade + 12dp rise over 260ms; exit fade + 8dp over 160ms.
- Color change: light and orb colors settle over 500ms; no 1.2s lag.
- Playback: pressing play gives immediate visual feedback. The play switch
  scales to 0.92 and the orb begins a soft 8s breath; the aura warms over
  700ms. If the engine has not reported playing yet, show a 2dp arc or a small
  `Starting…` line in the player after 250ms; clear on state or after 4s.
  Pause settles everything over 300ms and leaves the screen completely still.
- Audio modulation: while playing only, the orb's halo can vary by ±4% scale
  and ±5% alpha at 30fps Full or 20fps Lite. The full-screen aura only changes
  its opacity/scale on a graphics layer; it does not repaint the screen content.
- Reorder: lift 1.02 over 100ms, haptic at start and swaps, settle on release.
- Timer: ring draws in over 400ms when a timer is set; countdown text updates
  once per second. At expiry the UI returns to paused.
- Reduce motion: when system animator duration scale is 0, the app is in power
  save, or the device reports low RAM, use 150ms fades, no breathing, no aura
  drift, no particles and no hint pulse. Content still updates.
- Haptics: quick-color start, play/pause, preset apply, save, timer/fade choice,
  drag start/swap. Slider ticks only every 20% plus at the ends; depth every
  10%. Never vibrate on load or on a timer tick.

### Interaction details

- Quick color: tapping starts that sound; tapping the playing active color
  pauses; tapping the paused active color resumes. The selected stone is
  reflected immediately (optimistic) and corrected by service state. A saved
  sound lights its matching stone passively but does not select it; tapping that
  stone still starts a quick sound of its color.
- Saved row: tapping the body plays/pauses; the overflow button opens the menu.
  The active row shows a play/pause glyph, not a decorative pulsing dot.
- Player: on home, the card body opens the editor, the play switch toggles, and
  the timer readout opens Playback settings. In the editor, the card body is
  inert and only the switch controls preview; the timer readout (when set) opens
  Playback settings over the editor.
- Timer: both players show `12 min left` at 12.5sp; tapping that text (48dp
  target) opens Playback settings. The ring around the play switch is the
  secondary cue. In the editor the timer readout replaces the `Preview` label
  while a timer is active; the switch icon already communicates preview state.
  Timer state remains visible while the app is open.
- Reorder: long-press, lift, drag; auto-scroll at the edges; accessibility
  actions remain. The hint is shown once and is larger.
- Rename: placeholder corrected; select-all; keyboard action saves; disabled
  save until non-blank.
- Delete: confirmation with explicit copy; no accidental swipe deletion.
- Save: toast `Saved · <name>`; a newly created sound appears first, while
  editing an existing sound keeps its place. If it was being previewed,
  playback becomes the saved sound without a seam.
- Errors: keep the existing Toast for service errors; do not add a modal.

### Performance

- Static art is drawn once. Use `drawWithCache` for background pools, panel
  gradients, depth strata and slider grooves. No per-frame `Brush`/`Path`
  allocation on static layers.
- At most one animated full-screen layer. The aura layer is transformed with
  `graphicsLayer` (alpha/scale); it does not trigger recomposition of the list,
  header or player content.
- Audio visuals sample the existing scope/bands at 30fps Full and 20fps Lite;
  stop the loop entirely when paused, hidden or not loaded. Do not animate when
  the screen is off (Compose/Activity already stops the frame clock).
- Lite tier when `isLowRamDevice`, power save is on, or animators are disabled.
  Add a lightweight frame-time guard: if the average frame time over 2 seconds
  exceeds 28ms, drop to Lite for the session. No new dependency.
- Avoid large `Modifier.shadow` values on redrawn content. Only the floating
  player and sheets get a shadow; rows/cards use hairline rims.
- Remove continuous infinite transitions. The only recurring animation is the
  playing breath, and it is the first thing disabled in Lite/reduced motion.
- Keep the APK free of new assets; no bitmaps, no runtime fonts.

### Accessibility

- Every interactive element is at least 48×48dp: quick colors, chips, tabs,
  timer choices, player timer text, overflow, add, gear, dialog buttons.
- Body text 15sp, metadata 12.5sp minimum; support fontScale ≥1.3 without
  clipping. Use `heightIn(min=...)` rather than fixed heights on text rows.
- Contrast: all text ≥4.5:1 on its surface; control boundaries and focus rings
  ≥3:1. Re-check the final tokens.
- Do not rely on color alone: active states also use size, wash, label weight,
  outline or a glyph.
- TalkBack: announce selected state on quick-color stones only while a quick
  sound of that color plays, plus tabs, timer and fade choices. A passive color
  presence for a saved sound is not announced as selected. Give the home player
  a clear "Open <sound>" description, the switch a separate play/pause
  description, and the timer readout a "Playback settings" description; mark
  section titles as headings; keep the reorder custom actions. Add a polite live
  region for Saved and timer expiry.
- Reduced motion is honoured automatically, not only through a setting.
- Focus order follows reading order; settings gear and player switch are
  reachable; no focus traps in sheets.
- Haptics are enhancement only; no essential information is haptic-only.

### Copy

- "My sounds" count becomes `6 sounds` / `1 sound`; remove the leading zero.
- Rename placeholder becomes `Sound name`.
- Reorder hint becomes `Hold a sound to move it`.
- Player subtitle uses `Green noise` (sentence case), not `Green Noise`.
- Keep `Nothing saved yet`, `Pick a color to start listening, or shape a sound
  from a preset.`, `Made on this phone. No internet, no loops.`, and all sound
  control names and descriptions.
- No exclamation marks, no hype, no all-caps labels.

### What stays exactly the same

- All four noise colors and their parameters.
- Saving, editing, renaming, deleting and reordering sounds. New sounds are
  added at the top; editing a sound replaces it in place. Quick-color taps
  always start or pause a quick sound, never a saved sound.
- Quick play, lock-screen/media-session controls, background service.
- The editor's preset list, parameter groups and values, random surprise.
- Live preview and adopting preview into a saved sound.
- Volume, sleep timer, fade in, sleep fade, service behavior.
- No internet permission, no accounts, no analytics.

## Acceptance

- Existing saved sounds load unchanged and play exactly as before.
- Home, editor, sheets, dialog and empty state use the new visual system with no
  10/11sp text and no target below 48dp.
- While paused, no decorative animation runs. While playing, only the sound
  light and player orb breathe.
- On the emulator, a 30-second home scroll and a 30-second editor preview show
  no sustained frame over 32ms; on the A27, interactions feel immediate and
  scrolling is smooth. (Device result is confirmed by the user.)
- Dark-room check: no pure white surfaces and no sudden bright flash; the
  screen remains comfortable at low brightness.
- TalkBack can reach every control, announces selected states, and the player
  exposes separate open and play/pause actions.
- The app builds with `./gradlew assembleDebug` and the existing JVM tests pass.

## Left to the builder

- Exact Compose decomposition and whether to extract shared components
  (`SoundList`, `PlayerBar`, `SettingSection`) or keep the current files.
- The precise implementation of the starting state (local pending flag vs a
  service sequence id) without changing audio behavior.
- How to implement the frame-time guard cleanly, if it proves worth the
  complexity on the A27.
- Fine-tuning the 8-second breath and aura alpha to taste, within the stated
  limits.
- Whether the old `LivingAura` is reused with static drawing or replaced by a
  simpler light layer.
- Test additions for pure helpers (contrast not code-testable; layout not unit
  testable). Existing DSP tests must stay green.
