# UC11: Theming, UI/UX & Design Guidelines

## 1. Description
FitProgress features a sleek, high-contrast dark theme optimized for gym environments and low-light conditions, utilizing an athletic green/gray/black color palette and custom vector artwork.

> **Design reference:** This document is superseded by [Design System](design-system.md) for tokens and conventions. The color palette below is kept for historical context; the canonical token definitions live in `ui/theme/Theme.kt`.

---

## 2. Color Palette & Semantics

| Token | Hex Value | Semantic Usage |
| :--- | :--- | :--- |
| `Bg` | `#111513` | Primary screen background, status bar, and navigation bar. |
| `Surface` | `#202723` | Card container background, dialog background, top bars. |
| `Surface2` | `#29332D` | Secondary surface, button containers, image placeholders. |
| `Accent` | `#28734C` | Primary brand accent, floating action button, letter headers. |
| `TextMain` | `#F1F4F1` | High-contrast body text, headings, prominent numbers. |
| `Muted` | `#AAB5AD` | Subtitles, labels, secondary information, footnotes. |
| `MetricGreen` | `#8BC6A0` | Positive trend highlights, weight metric value, back arrow. |
| `WarningRed` | `#B3261E` / `#FF6B6B` | Delete actions, swipe-to-reveal button, destructive confirm. |

---

## 3. High-Contrast Input Fields (`readableFieldColors`)
To avoid legibility issues in dark mode, text fields use custom explicit color definitions:
- Focused text color: `#F7FAF7`
- Unfocused label color: `#D0D8D2`
- Focused border & cursor: `#9AD6AE`
- Unfocused border: `#9AA69E`
- Error supporting text: `#FF8A80`

---

## 4. App Icon & Brand Vector Artwork (`@drawable/ic_fitprogress`)
The official application icon is a vector drawable (`res/drawable/ic_fitprogress.xml`, 512×512 viewport) featuring a flexed bicep / muscle arm:
- Background: `#030503` (near-black).
- Outer green frame: `#39F000` stroke, inner green ring: `#168B08` stroke.
- Arm silhouette: `#161616` fill with `#39F000` stroke.
- Forearm/biceps highlights: `#737373`, `#BDBDBD`, `#858585`, `#B5B5B5`, `#777777`, `#C5C5C5`.
- Muscle separation and knuckle details: `#292929`.
- Used as `android:icon` and `android:roundIcon` in `AndroidManifest.xml`, and in `SplashScreen` via `painterResource(R.drawable.ic_fitprogress)`.

---

## 5. Acceptance Criteria
- [ ] Consistent dark theme applied across all screens, dialogs, and cards.
- [ ] Status bar and navigation bar match the `#111513` dark background (set in `styles.xml`).
- [ ] Input fields maintain WCAG AA contrast standards for dark mode.
- [ ] Vector drawables scale crisply across all screen densities without rasterization artifacts.

---

## 6. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Added design-system reference, corrected icon color details, added changelog | `specs/uc11-theming-and-styling.md` |
