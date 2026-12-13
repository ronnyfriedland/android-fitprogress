# UC04: Machine Details

## 1. Description
The user views the comprehensive detail view of a selected machine. Navigation back to the overview is performed via swipe gesture (aligned with Android 17 gesture navigation standards) rather than a text link. The screen presents the equipment name, the machine photo (with fullscreen modal viewer), a prominent summary card of the latest workout record, a toggleable progress chart, and the chronological history of all recorded training sets in a scrollable view.

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- A machine is selected from the overview screen.

---

## 4. Main Flow
1. The user taps a machine tile on the overview screen.
2. The system transitions to `DetailScreen` and queries `EntryRepository.getEntries(selectedId)`.
3. The screen renders a unified scrollable view (`LazyColumn`):
   - **Back Navigation (Gesture-based):** No textual link; navigation back is handled via:
     - Android system back swipe gesture (predictive back / edge swipe handled via `BackHandler`).
     - Screen horizontal swipe-right gesture on the upper header area.
   - **Title:** Equipment name in prominent 28 sp bold text. A long-press on the equipment name or machine image opens `MachineDialog` pre-filled with the current name and photo.
   - **Machine Image:** If the machine has an assigned image, it is rendered below the title (full width, ~180 dp height, cropped). Tapping it opens a fullscreen modal dialog (`usePlatformDefaultWidth = false`) showing the image fitted to the screen (`ContentScale.Fit`) on the dark `Bg` background; tapping anywhere on the modal or the system back gesture dismisses it. Long-pressing the machine image (or the equipment name) opens `MachineDialog`.
   - **Latest Performance Card:**
     - Header: `last_entry`.
     - Date and metrics of the most recent workout set (when multiple entries exist on the same date, the last recorded entry is displayed).
     - Metrics: Two large figures showing `weight` (with "kg", or `–` when the entry has no weight) and `repetitions` displayed together with `rounds` (e.g. `"12 reps × 3 rounds"`).
     - If no entries exist: Displays `no_training_data`.
   - **Chart Toggle Button:** Allows displaying or hiding the visual progress chart (`UC07`).
   - **History Section:**
     - Header: `history`.
     - Reverse-chronological list of workout entries showing date, weight in kg (or `–` when absent), and repetitions together with rounds. Entries on the same date are ordered with the most recent entry on top.
     - If no entries exist: Displays placeholder text (`entries_here`).
4. The user can tap the Floating Action Button (`+`) to add a new workout entry (`UC05`).
5. The user can long-press the latest entry card or any history row to edit the entry (`UC13`).
6. The user can swipe any history row to reveal the delete action (`UC06`).
7. The user swipes back (or performs Android back gesture) to return to `OverviewScreen`.

---

## 5. Acceptance Criteria
- [ ] No static text link is shown for back navigation.
- [ ] Android system back gesture (edge swipe) seamlessly returns the user to the overview screen via `BackHandler`.
- [ ] Horizontal swipe-to-right gesture on the detail header section navigates back.
- [ ] The "Latest Entry" card automatically reflects the most recent entry (the latest recorded entry when multiple entries exist on the same date).
- [ ] The entire entries view (header, latest entry card, chart, and history items) is scrollable within a single unified `LazyColumn` scroll container.
- [ ] History list is sorted in descending chronological order (newest on top; for multiple entries on the same date, newer entries appear above older entries).
- [ ] Number formatting adheres to locale standards (e.g., German decimal comma).
- [ ] The machine image is shown on the detail screen when an image exists; machines without an image show no broken image area.
- [ ] Tapping the image opens a fullscreen modal; tapping anywhere on the modal dismisses it, and the system back gesture closes the modal before navigating back.
- [ ] Long-pressing the machine image or equipment name opens `MachineDialog` pre-filled with the current name and photo, showing the picture in the box.
- [ ] `MachineDialog` allows editing the equipment name, selecting or changing the machine photo (via camera or gallery), and removing the photo via a red `×` icon button (styled like the add FAB) partially overlaying the bottom-right corner of the image rather than a text link.
- [ ] Saving persists both the updated name and photo, immediately updating the detail screen; canceling discards changes.
- [ ] Saving an empty name is rejected with a validation message.

