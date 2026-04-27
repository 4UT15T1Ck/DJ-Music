# AI Chat Log

## What I asked AI to do

- Widget implementation: build reusable Compose components such as buttons, cards, rows, sliders, and control panels.
- Screen implementation: create screens from design references, including home, library, setting, scan library, and DJ mixer screens.
- Technical implementation: set up app navigation, route handling, state wiring, and dependencies such as Coil for GIF rendering.
- UI refinement: adjust spacing, alignment, icons, background, orientation, and system bar behavior to match the design.
- Logic refinement: improve interaction behavior such as selection state, navigation callbacks, and DJ repeat button state cycling.
- Debug: diagnose crashes, fix incorrect Compose usage, and verify builds after changes.

## Key prompts used

Below is the prompt format used for each category, followed by examples.

### 1. Widget implementation

Format:

```text
[Image]
Create this widget in [feature/file].
Requirements:
- visual/structure detail
- icon/image usage
- interaction and logic
- reuse constraints
```

Examples:

```text
[Image x2]
Rotary knob widget. Params: size, knob image, knob size ratio, title (below knob).
- Knob image, arrow, and colored border all rotate together.
- Range: ±150° max, with a 60° gap at the bottom.
- Returns -100 (left) to 0 (center) to 100 (right).
- Arrow renders on top of the knob if knob size ratio > 90%; otherwise arrow is outside.
- Border color fills from the start point up to the current angle (ref img 2 for style).
```

```text
[Image x2]
Color rail slider widget. Params: knob image, color rail, orientation (horizontal/vertical),
start mode (middle → returns -50..50, start → returns 0..100), show border + dark background,
title (nullable).
- Rail fills with color from the origin to the knob position.
- In middle-start mode, support a negative color for the left/bottom half and a positive color
  for the right/top half; knob line color rendered at the knob position.
- In start mode, rail fills from the left/bottom end to the knob using the primary color.
```

### 2. Screen implementation

Format:

```text
[Image]
Create this screen in [feature].
- Match the reference design.
- Support the listed actions/buttons.
- Connect to the correct previous/next screen.
```

Examples:

```text
Create this screen as a subscreen under settings: triggered by tapping Scan.
Use Coil to display finish.gif on completion.
```

```text
[Image]
Fix the center panel layout. Overall structure is a column of three components:
1. Top row — four equal-size buttons with labels.
2. Middle row — three columns:
   - Left: EQ knob + bass button.
   - Center top: two VU meters + volume knob (top-aligned); center bottom: two vertical,
     borderless DJ sliders.
   - Right: EQ knob + bass button (mirror of left).
3. Bottom column — two rows:
   - Top: three equal-size buttons with single-line labels.
   - Bottom: the DJ slider.
```

### 3. Technical implementation

Format:

```text
Implement [feature] wiring.
- Navigation and routes.
- State/data model changes.
- Dependencies.
- Back-stack behavior.
```

Example:

```text
Use Coil for finish.gif.
https://developer.android.com/design/ui/mobile/guides/foundations/system-bars#set-status
As this guide said, implement the white color icon for status bar.
```

### 4. UI refinement

Format:

```text
Refine this UI to match the design.
Update: background, app bar, spacing/alignment, icons, orientation, system bars.
```

Examples:

```text
Lock to landscape, hide system bars. DJ background for the scan library screen.
App bar: transparent background, dark 2 dp bottom border.
```

```text
Fix center panel sizing:
- Top row knobs are squished — ensure they render as proper circles.
- VU meter row and volume knob should align to the top.
- Shrink EQ column knobs to fit, keep top-row knobs at normal size.
- Show the bass button with a music note icon (currently missing).
- EQ button: use tune icon from res (not "EQ" label).
- Headphone button: use bolt icon from res (not "Headphone" label).
```

### 5. Logic refinement

Format:

```text
Fix/refine [feature/control] logic.
- State list.
- Click behavior.
- Icon/UI result per state.
```

Example:

```text
Repeat button: 4 circular states — repeat all → in-order → single play → repeat current.
Each tap advances to the next state; wrap around after the last.
```

### 6. Debug

Format:

```text
Error/crash: [paste log].
How to reproduce: [steps].
Likely cause: [guess].
Limit fix to [screen/component] if possible.
```

Example:

```text
FATAL EXCEPTION: main — clickable only supports IndicationNodeFactory.
Happens when tapping any home button except Settings and DJ Mixer.
Likely: routing issue in app navigation or a Compose component conflict in the library.
```

---

## Accepted / Rejected

### Accepted

- Feature-based folder structure for screens and components.
- `Navigation Compose` for screen transitions instead of local state switching.
- Coil for rendering `finish.gif` from local drawable resources.
- Static/mock data for library list and scan results (backend out of scope).
- Dedicated `RepeatMode` enum for the DJ repeat button instead of a loose integer.

### Rejected

- Malformed library route string → replaced with a properly encoded navigation route.
- Scan library embedded in settings → moved to a proper navigation destination for correct back-stack behavior.
- Default plain `clickable` → replaced with explicit clickable setup to avoid Compose crash.
- 3-state integer toggle for DJ repeat → replaced with 4-state circular enum to match the design.

---

## What I modified

- Adjusted AI-generated screen code to fit the project structure and existing assets.
- Replaced default vector icons with drawable resources from `res/drawable`.
- Refined scan library: landscape lock, hidden system bars, correct app bar styling.
- Refined DJ repeat logic and icon mapping for the four-state cycle.
- add/move systempadding for proper status style.
- Fixed navigation route handling where initial generation was incorrect.

---

## How I verified the output

Rebuilt after major changes:

```powershell
.\gradlew.bat compileDebugKotlin
```

Manual checks:

- New screens compile correctly.
- Navigation routes resolve correctly.
- Coil renders GIF correctly.
- UI/state changes compile through the affected flow.
- Repeat-mode state maps correctly to UI.

---

## Final note

AI was used as an implementation assistant and drafting tool. Final decisions, detail adjustments, application layout building, interaction logic design, and verification were done manually.