# UC04: Machine Details

## 1. Description
The user views the detail view of a selected machine. Navigation back to the overview is performed via gestures (Android 17 standard) instead of a text link. The screen shows the machine name, machine photo (with fullscreen viewer), a summary card of the latest workout, a toggleable progress chart, and the chronological history of all workout entries in a scrollable view.

> **Design reference:** Colors/layouts see [Design System](design-system.md), gestures see [Design System](design-system.md#4-interaction-patterns-gestures).

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- A machine is selected on the overview screen (`selectedId != null`).

---

## 4. Main Flow
1. The user taps a machine tile on the overview screen.
2. `FitProgressApp` sets `selectedId` → `DetailScreen` is rendered.
3. `LaunchedEffect(selectedId)` loads `entryRepository.getEntries(selectedId)` into `entriesForSelected`.
4. The screen renders a unified scroll view (`LazyColumn`):
   - **Back navigation (gesture-based):** No text link; navigation back via:
     - Android system back gesture (edge swipe / predictive back via `BackHandler`).
     - Horizontal swipe-right on the header area (> 70px `dragDistance`).
   - **Title:** Machine name in `28.sp`, `FontWeight.Bold`, `TextMain`. Long-press opens `MachineDialog` (edit, pre-filled).
   - **Machine image:** If present, `fillMaxWidth`, `180.dp` height, `ContentScale.Crop`, `padding(top=14.dp)`. Tap → fullscreen dialog; long-press → `MachineDialog`.
   - **Latest performance card:**
     - Header: `last_entry` (`Muted`, `11.sp`, `Bold`, `letterSpacing 1.sp`).
     - Date: `formatDate(latestEntry.date)` (`Muted`, `13.sp`).
     - Metrics: `Metric(weight, "{fmt} kg" or "–")` and `Metric(repetitions, "{reps} {reps_unit} × {rounds} {rounds_unit}")`.
     - Long-press on the card → `EntryDialog` (edit, pre-filled) — only when `latestEntry != null`.
     - If no entries: `no_training_data`.
   - **Chart toggle button:** `Button` with `Surface2` background, `TextMain` text, `RoundedCornerShape(14.dp)`, `fillMaxWidth`, `padding(top=14.dp)`. Text: `show_chart`/`hide_chart`.
   - **Chart:** When `showChart && entries.isNotEmpty()` → `ChartCard(entries)` (see [UC07](uc07-progress-chart.md)).
   - **History section:**
     - Header: `history` (`Muted`, `12.sp`, `Bold`, `letterSpacing 1.5.sp`).
     - Sorting: `compareByDescending(parseDate(date)).thenByDescending(timestamp)` — newest first.
     - Per entry: `Card` (`Surface`, `RoundedCornerShape(14.dp)`) with date (`TextMain`, `SemiBold`), weight (`#8BC6A0`, `13.sp`, or `–`), reps×rounds (`TextMain`, `Bold`).
     - Long-press → `EntryDialog` (edit, pre-filled).
     - Horizontal drag left < -35px → delete button (`#B3261E`, `64×66.dp`, `TrashIcon`) appears; tap → `onDeleteEntry`.
     - Horizontal drag right > 35px → delete button disappears.
     - If no entries: `entries_here`.
5. The user can tap FAB `+` → `EntryDialog` (add, see [UC05](uc05-add-workout-entry.md)).
6. The user can system-back or header-swipe → `onBack()` → `selectedId = null`, `showChart = false`.

---

## 5. Alternative Flows
- **Machine name/image long-press:** Opens `MachineDialog` with `initialName = machine.name`, `initialImage = machine.image`. Save → `onUpdateMachine(name, image)` → `machineRepository.updateMachine`.
- **Image fullscreen:** `Dialog` with `usePlatformDefaultWidth = false`, `Bg` background, `ContentScale.Fit`, `fillMaxSize`. Tap anywhere → `showImageFullscreen = false`.
- **Latest-entry long-press:** Only active when `latestEntry != null`; opens `EntryDialog` with `initialEntry = latestEntry`.
- **History row long-press:** Opens `EntryDialog` with `initialEntry = entry`.
- **History row swipe:** See [UC06](uc06-delete-workout-entry.md).

---

## 6. Acceptance Criteria
- [ ] No static text link for back navigation.
- [ ] Android system back gesture (edge swipe) seamlessly returns to overview via `BackHandler`.
- [ ] Horizontal swipe-right on detail header navigates back (> 70px).
- [ ] The "Latest Entry" card automatically shows the newest entry (for multiple entries on the same day, the last recorded one).
- [ ] The entire entry view (header, latest-entry card, chart, history items) is scrollable in a single `LazyColumn`.
- [ ] History list is sorted descending chronologically (newest on top; for same dates, newer entries on top).
- [ ] Number formatting follows locale standards (e.g. German decimal comma via `fmt`).
- [ ] Machine image is shown when present; machines without image show no placeholder.
- [ ] Tapping the image opens fullscreen modal; tapping anywhere dismisses it; system back closes modal before navigating.
- [ ] Long-press on machine image or name opens `MachineDialog` pre-filled with current name and photo.
- [ ] `MachineDialog` allows editing name and photo (camera/gallery), removal via red `×` button.
- [ ] Saving persists name and photo immediately; canceling discards changes.
- [ ] Empty name is rejected with validation error.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: swipe-back >70px, fullscreen image dialog, long-press edit for machine/entry, delete swipe ±35px, correct sorting and formatting | `specs/uc04-machine-details.md` |

