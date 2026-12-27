# Design System & Cross-Cutting Concepts

Central reference for cross-cutting concepts referenced by multiple use-case specifications. All UC documents link here instead of duplicating values.

---

## 1. Tech Stack & Architecture

- **Platform:** Android, `minSdk = 35`, `targetSdk = 35`, `compileSdk = 35` (see `app/build.gradle.kts`).
- **UI Framework:** Jetpack Compose (Material 3), `compose-bom:2024.12.01`, Kotlin 2.0.21, AGP 8.7.3, Java/Kotlin bytecode target 17.
- **Architecture:** Single-Activity (`MainActivity` → `FitProgressApp`). No Navigation-Component graph; navigation between Overview and Detail is driven by local state (`selectedId`) in `FitProgressApp`.
- **State Management:** Local `remember`/`mutableStateOf` in the root composable; repositories are instantiated via `remember { ... }` and return lists that are reassigned after each mutation.
- **Persistence:** Android `SharedPreferences` (private, `MODE_PRIVATE`) with JSON serialization via `org.json` (see [UC09](uc09-data-persistence.md)).
- **Images:** Internal file storage `context.filesDir` via `ImageStorage` (see [UC10](uc10-image-storage.md)).

### Package Structure
```
de.ronnyfriedland
├── MainActivity.kt
├── model/          Machine.kt, Entry.kt
├── data/           MachineRepository.kt, EntryRepository.kt,
│                   ImageStorage.kt, DataExporter.kt
└── ui/
    ├── FitProgressApp.kt      Root composable, state, dialogs
    ├── screens/               OverviewScreen, DetailScreen, SplashScreen
    ├── components/            MachineTile, ChartCard, CommonUi (Metric, TrashIcon, CheckIcon)
    ├── dialogs/               MachineDialog, EntryDialog
    ├── theme/                 Theme.kt (colors, FitProgressTheme, readableFieldColors)
    └── util/                  Localization.kt (localized, date utils, fmt)
```

---

## 2. Design Tokens (Colors)

Defined in `ui/theme/Theme.kt`. **All UI elements must use these tokens** — no hardcoded colors except in `Theme.kt` and the exceptions listed below.

| Token | Hex | Usage |
| :--- | :--- | :--- |
| `Bg` | `#111513` | Screen background, Scaffold container, status/nav bar, splash background |
| `Surface` | `#202723` | Card container, dialog container (`AlertDialog.containerColor`) |
| `Surface2` | `#29332D` | Secondary surfaces: chart toggle button, image placeholder, tooltip background, splash ring track |
| `Accent` | `#28734C` | FAB container, `FITPROGRESS` brand header, primary button accent |
| `TextMain` | `#F1F4F1` | Primary text color |
| `Muted` | `#AAB5AD` | Secondary text, labels, placeholders |

### Allowed hardcoded color exceptions (semantic, not thematic)
These colors are **intentionally** not part of the theme tokens because they are semantic status colors:

| Hex | Usage | Locations |
| :--- | :--- | :--- |
| `#8BC6A0` | MetricGreen: weight display, CheckIcon, save button text, chart color gradient light end | `CommonUi.CheckIcon`, `DetailScreen`, `MachineTile`, `MachineDialog`, `EntryDialog`, `ChartCard`, `SplashScreen` |
| `#1E5C3B` | Chart color gradient dark end (highest intensity) | `ChartCard` |
| `#B3261E` | WarningRed: delete button, remove-image FAB | `DetailScreen`, `MachineDialog` |
| `#FF6B6B` | Destructive confirm button text ("Yes" on delete) | `FitProgressApp` |
| `#FF8A80` | Validation error text (`isError` supportingText) | `MachineDialog`, `EntryDialog` |
| `#F7FAF7` / `#D0D8D2` / `#9AD6AE` / `#9AA69E` / `#B8C2BB` | `readableFieldColors()` — high-contrast text field colors | `Theme.kt` |

> **Maintenance note:** When new semantic colors are needed, add them as `val` in `Theme.kt` and document them here.

---

## 3. Typography & Layout Conventions

- **Font:** System default (`sans`), no custom font.
- **Screen padding:** Horizontal `20.dp` on both screens (`OverviewScreen`, `DetailScreen`).
- **Card radii:** `18.dp` (MachineTile, latest-entry card), `16.dp` (ChartCard), `14.dp` (history entries, chart toggle button), `12.dp` (image placeholder, delete button).
- **Spacing:** Grid items `12.dp` apart; history items `8.dp`; dialog content `8–10.dp`.
- **Section headers:** `Muted`, `11–12.sp`, `FontWeight.Bold`, `letterSpacing 1–1.5.sp` (e.g. `last_entry`, `history`, `chart_title`).
- **FAB:** `FloatingActionButton` with `containerColor = Accent`, `contentColor = White`, text `"+"` at `30.sp`. Identical on Overview and Detail.
- **Empty state:** Centered in available space, `TextMain` for title, `Muted` for hint.

---

## 4. Interaction Patterns (Gestures)

| Gesture | Component | Behavior | Reference |
| :--- | :--- | :--- | :--- |
| Tap | `MachineTile` | Opens `DetailScreen` | [UC01](uc01-machine-overview.md) |
| Long-press | `MachineTile` | Delete confirmation (`AlertDialog`) | [UC03](uc03-delete-machine.md) |
| Tap | FAB `+` (Overview) | `MachineDialog` (Add) | [UC02](uc02-add-machine.md) |
| Tap | FAB `+` (Detail) | `EntryDialog` (Add) | [UC05](uc05-add-workout-entry.md) |
| Tap | Machine name/image (Detail) | `MachineDialog` (Edit, pre-filled) | [UC04](uc04-machine-details.md) |
| Long-press | Machine name/image (Detail) | `MachineDialog` (Edit, pre-filled) | [UC04](uc04-machine-details.md) |
| Tap | Machine image (Detail) | Fullscreen image dialog | [UC04](uc04-machine-details.md) |
| Horizontal drag right > 70px | Detail header | `onBack()` (swipe back) | [UC04](uc04-machine-details.md) |
| System back / edge swipe | DetailScreen | `BackHandler` → `onBack()` | [UC04](uc04-machine-details.md) |
| Long-press | Latest-entry card / history row | `EntryDialog` (Edit, pre-filled) | [UC13](uc13-edit-workout-entry.md) |
| Horizontal drag left < -35px | History row | Reveal delete button | [UC06](uc06-delete-workout-entry.md) |
| Horizontal drag right > 35px | History row | Hide delete button | [UC06](uc06-delete-workout-entry.md) |
| Tap | Chart canvas (Move/Press) | Tooltip with date/time | [UC07](uc07-progress-chart.md) |
| Tap | SplashScreen | Immediate `onFinished()` | [UC14](uc14-splash-screen.md) |

> **Important:** Swipe-back and swipe-to-delete use `detectHorizontalDragGestures` with accumulated `dragDistance`, not `animate*AsState`. The thresholds (70px / ±35px) are magic numbers documented in the UC specs.

---

## 5. Localization (i18n)

See [UC08](uc08-localization-i18n.md) for the full mechanism. In short:

- **Languages:** `de`, `en` (default/fallback), `es`.
- **Source:** `app/src/main/assets/i18n_{lang}.properties`.
- **Access:** `@Composable fun localized(context, key): String` — never hardcoded strings in UI code.
- **Fallback:** Missing key in active language → English; missing there too → raw key.
- **Formatting:** `String.format(Locale.getDefault(), localized(...), args)` for parameterized strings.

---

## 6. Date & Number Formatting

Defined in `ui/util/Localization.kt`:

| Function | Purpose | Format |
| :--- | :--- | :--- |
| `currentStorageDate()` | Today as string | `dd.MM.yyyy` (canonical storage) |
| `parseDate(date)` | String → epoch ms | `dd.MM.yyyy`, `isLenient = false` |
| `formatDate(date, locale)` | Display format | `de`/`es`: `dd.MM.yyyy`, otherwise `MM/dd/yyyy` |
| `formatDateTime(date, timestamp, locale)` | Date + time | `formatDate` + `HH:mm` |
| `fmt(value: Double)` | Weight | `%.1f` with `Locale.GERMANY`, trailing `,0` removed |

- **Storage format:** ALWAYS `dd.MM.yyyy` (canonical), regardless of display language.
- **Display format:** Locale-dependent via `formatDate`.
- **Weight:** `fmt()` produces e.g. `75,5` (de) or `75.5` (en via `Locale.GERMANY` → comma; NOTE: `fmt` uses fixed `Locale.GERMANY`, not the system locale — this is how it is implemented and specs must describe it as such).

---

## 7. Domain Model

```kotlin
data class Machine(val id: Long, val name: String, val image: String)
data class Entry(
    val date: String,          // dd.MM.yyyy
    val weight: Double?,       // null = no weight (e.g. bodyweight)
    val reps: Int,
    val rounds: Int = 1,       // default 1 for legacy data
    val timestamp: Long = System.currentTimeMillis()
)
```

- `Machine.id` = `System.currentTimeMillis()` on creation (unique enough for a single-user app).
- `Entry.timestamp` = creation time, serves as tiebreaker for identical dates.
- `Entry.weight = null` is explicitly allowed (bodyweight exercises).

---

## 8. Error Handling & Validation

- **Dialog validation:** `isError = true` on the `OutlinedTextField` + `supportingText` in `#FF8A80`. Error resets on typing (`onValueChange` → `error = false`).
- **Repository errors:** All repository methods catch `Exception` and return `emptyList()`/`null`/`false` — no exceptions propagate to the UI.
- **ImageStorage errors:** Returns `""` (empty string) on failure; `loadImageBitmap` returns `null`.
- **DataExporter errors:** Returns `Boolean` (`true`/`false`).

---

## 9. Testing & Quality

- **Unit tests:** Currently none (`app/src/test` is empty).
- **Preview:** `SplashScreenContent` has a `@Preview` with `initialSettled = true`.
- **Build:** `./gradlew assembleDebug` or `assembleRelease`.

---

## 10. Changelog Convention

Each UC file has a **Changelog** section at the end. When making changes:
1. Date + short description + affected files.
2. Version bump in the UC file (if present).
3. Update index if a new UC file is added.
