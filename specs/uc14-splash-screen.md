# UC14: Animated Splash Screen

## 1. Description
When the application starts on a cold launch, FitProgress presents a dark-themed, animated splash screen that seamlessly bridges the OS launch window and the main `OverviewScreen`. The splash screen animates the FitProgress emblem, an emerald progress ring with completion pulse, the split-tone `FITPROGRESS` wordmark, an expanding accent divider, and a localized tagline before smoothly transitioning into the equipment overview.

> **Design reference:** Colors see [Design System](design-system.md#2-design-tokens-colors), localization see [UC08](uc08-localization-i18n.md).

---

## 2. Actors
- Mobile App User / Athlete

---

## 3. Preconditions
- The application is launched from the device launcher (`MainActivity`).

---

## 4. Main Flow
1. **Seamless Cold-Start Window:**
   - `AppTheme` in `values/styles.xml` defines `android:windowBackground`, `android:windowSplashScreenBackground`, and `android:windowSplashScreenIconBackgroundColor` as `#111513` (`Bg`) (supported directly with `minSdk = 35` / Android 15+) to prevent any light/white flash before the first Compose frame renders.
2. **Splash Screen Presentation (`SplashScreen`):**
   - `FitProgressApp` initializes `showSplash` as `true` using `rememberSaveable` so the splash screen plays on initial app launch and does not replay across navigation or configuration changes (e.g., screen rotation).
   - `SplashScreen` overlays the main content inside a full-screen `#111513` container.
3. **Choreographed Animation Sequence (~1.75 s):**
   - **Ambient Radial Glow:** A soft emerald radial gradient (`Accent` `#28734C`) fades in behind the emblem.
   - **Brand Emblem:** `@drawable/ic_fitprogress` scales in (`0.6f -> 1.0f`) with a medium-bouncy spring and fades in (`0f -> 1f`).
   - **Progress Ring & Completion Pulse:** A Canvas-drawn circular arc sweeps `0° -> 360°` around the emblem with a smooth gradient (`#8BC6A0` to `Accent`), followed by an expanding radial pulse ring upon completion.
   - **Brand Wordmark:** `FITPROGRESS` (`FIT` in `TextMain`, `PROGRESS` in `#8BC6A0`) slides upward and fades in.
   - **Accent Divider & Localized Tagline:** A horizontal emerald bar expands from the center and the localized `splash_tagline` fades in below.
4. **Exit Transition:**
   - Once the sequence completes (~1750 ms), `onFinished` sets `showSplash = false`.
   - `AnimatedVisibility` exits the splash overlay with a smooth fade-out (`400 ms`) and subtle scale-out (`1.0f -> 1.05f`), revealing `OverviewScreen`.

---

## 5. Alternative Flows
- **Tap to Skip:** Tapping anywhere on the splash screen immediately triggers `onFinished()` (guarded against duplicate invocation) to dismiss the splash overlay early without visual ripple interference.
- **Configuration Change:** Because `showSplash` is stored via `rememberSaveable`, rotating the device after dismissal does not re-trigger the splash animation.

---

## 6. UI Elements & Localization
- **Background:** `Bg` (`#111513`) with ambient `Accent` (`#28734C`) radial glow.
- **Emblem:** `@drawable/ic_fitprogress` clipped to `CircleShape` (`136.dp`) inside an `184.dp` animated Canvas ring.
- **Wordmark:** `FITPROGRESS` (`28.sp`, ExtraBold, `5.sp` letter spacing).
- **Localized Key (`splash_tagline`):**
  - `en`: `Track every rep. Build strength.`
  - `de`: `Jede Wiederholung zählt.`
  - `es`: `Registra cada repetición.`

---

## 7. Acceptance Criteria
- [ ] Cold launch renders dark `#111513` background immediately with no white flash on Android 15+ (API 35+).
- [ ] Splash screen plays smooth, non-blocking Compose animations for emblem, ring sweep, pulse, wordmark, divider, and tagline.
- [ ] Tagline resolves dynamically via `localized(context, "splash_tagline")` in `en`, `de`, and `es`.
- [ ] Splash automatically fades out to `OverviewScreen` after ~1.75 seconds without obstructing touch input afterward.
- [ ] Tapping the splash screen dismisses it immediately.
- [ ] Rotating the device or navigating between `OverviewScreen` and `DetailScreen` does not replay the splash screen.

---

## 8. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Added design-system reference and changelog | `specs/uc14-splash-screen.md` |
