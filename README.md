# DJ Music

## Project overview

`DJ Music` is an Android UI implementation based on the provided design references for a mobile technical test.  
The project focuses on visual accuracy, screen-to-screen navigation, reusable Compose components, and basic interaction handling using static/mock data.

This build currently includes:

- A home screen with entry points to the main features
- A DJ mixer screen with custom control components
- A shared library picker screen for multiple home actions
- A settings screen
- A scan library result sub-screen under settings

## Screens implemented

- `Home`
  - Feature hub screen with DJ Mixer hero card and shortcut tiles
- `DJ Mixer`
  - Dual-deck mixer layout
  - Landscape-only immersive mode
  - Custom buttons, sliders, waveform areas, pad section, and repeat-mode cycling
- `Library`
  - Shared picker screen used by:
    - Drum Pad
    - Ringtone Cutter
    - Audio Mixer
    - Sound Merger
    - My Library
  - Multi-select item state
  - Bottom action bar shown when files are selected
- `Setting`
  - Grouped settings layout with navigate/value/toggle rows
- `Scan Library`
  - Sub-screen launched from `Setting > Scan Library`
  - Uses Coil to display the local `finish.gif`
  - Landscape-only immersive mode

## Tech stack

- Kotlin
- Jetpack Compose
- Android Navigation Compose
- AndroidX Lifecycle Compose
- Coil (`coil-compose`, `coil-gif`)
- Gradle Kotlin DSL

## Project structure

```text
app/src/main/java/com/enable_startup/dj_music/
├── MainActivity.kt
├── ui/
│   ├── navigation/
│   │   ├── AppNavigation.kt
│   │   └── Screen.kt
│   └── theme/
├── features/
│   ├── home/
│   │   └── presentation/
│   ├── dj_mixer/
│   │   └── presentation/
│   │       └── components/
│   ├── library/
│   │   └── presentation/
│   ├── setting/
│   │   └── presentation/
│   │       └── components/
│   └── utils/
```

## How to run the app

1. Open the project in Android Studio.
2. Let Gradle sync complete.
3. Use an emulator or Android device running Android 9.0 (API 28) or above.
4. Run the `app` module.

Useful environment details:

- `minSdk = 28`
- `targetSdk = 34`
- `compileSdk = 35`
- `jvmTarget = 11`

command line verification:

```bash
./gradlew compileDebugKotlin
```

On Windows:

```powershell
.\gradlew.bat compileDebugKotlin
```

## Assumptions

- Static/mock data is acceptable for this test, so the library list, scan results, and mixer data are hardcoded.
- Some feature tiles currently share the same library picker flow because no separate downstream designs or business rules were provided.
- Where the design did not fully specify behavior, navigation and selection behavior were kept simple and predictable.
- Interaction with wheel and slider is similar to real life (rotate and slide). 
- Existing image assets in `res/drawable` were used for icons and screen visuals.
- The scan result screen was implemented as a dedicated navigation destination even though it is only reachable from settings, because that keeps back-stack behavior clean and explicit.

## Limitations

- No backend, media engine, file system scanning, or persistence is implemented.
- The library screen `Next` action is UI-only and does not navigate to feature-specific processing screens yet.
- Design and UI do not match very closely.
- Settings toggles and value rows are local UI state only.
- The DJ mixer is a design-focused UI implementation and does not perform real audio mixing.
- The current project does not yet include automated screenshot generation or an in-repo demo video asset.

## Notes

- The codebase favors small feature folders and reusable UI pieces over heavy architecture, in line with the test scope.
- The app has been iterated with AI assistance, and that usage is documented in `AI_CHAT_LOG.md`.
