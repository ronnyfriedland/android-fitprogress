# UC04: Machine Details

## 1. Description
The user views the comprehensive detail view of a selected machine. Navigation back to the overview is performed via swipe gesture (aligned with Android 17 gesture navigation standards) rather than a text link. The screen presents the equipment name, the machine photo (with fullscreen modal viewer), a prominent summary card of the latest workout record, a toggleable progress chart, and the chronological history of all recorded training sets.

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
3. The screen renders:
   - **Back Navigation (Gesture-based):** No textual link; navigation back is handled via:
     - Android system back swipe gesture (predictive back / edge swipe handled via `BackHandler`).
     - Screen horizontal swipe-right gesture on the upper header area.
   - **Title:** Equipment name in prominent 28 sp bold text. A long-press on the equipment name opens the rename dialog described below.
   - **Machine Image:** If the machine has an assigned image, it is rendered below the title (full width, ~180 dp height, cropped). Tapping it opens a fullscreen modal dialog (`usePlatformDefaultWidth = false`) showing the image fitted to the screen (`ContentScale.Fit`) on the dark `Bg` background; tapping anywhere on the modal or the system back gesture dismisses it.
   - **Latest Performance Card:**
     - Header: `last_entry`.
     - Date of the most recent workout set.
     - Metrics: Two large figures showing `weight` (with "kg") and `repetitions` displayed together with `rounds` (e.g. `"12 reps × 3 rounds"`).
     - If no entries exist: Displays `no_training_data`.
   - **Chart Toggle Button:** Allows displaying or hiding the visual progress chart (`UC07`).
   - **History Section:**
     - Header: `history`.
     - Reverse-chronological list of workout entries showing date, weight in kg, and repetitions together with rounds.
     - If no entries exist: Displays placeholder text (`entries_here`).
4. The user can tap the Floating Action Button (`+`) to add a new workout entry (`UC05`).
5. The user can swipe any history row to reveal the delete action (`UC06`).
6. The user swipes back (or performs Android back gesture) to return to `OverviewScreen`.

---

## 5. Acceptance Criteria
- [ ] No static text link is shown for back navigation.
- [ ] Android system back gesture (edge swipe) seamlessly returns the user to the overview screen via `BackHandler`.
- [ ] Horizontal swipe-to-right gesture on the detail header section navigates back.
- [ ] The "Latest Entry" card automatically reflects the highest date entry.
- [ ] History list is sorted in descending chronological order (newest on top).
- [ ] Number formatting adheres to locale standards (e.g., German decimal comma).
- [ ] The machine image is shown on the detail screen when an image exists; machines without an image show no broken image area.
- [ ] Tapping the image opens a fullscreen modal; tapping anywhere on the modal dismisses it, and the system back gesture closes the modal before navigating back.
- [ ] Long-pressing the image opens the image chooser; selecting a new photo updates the machine image on the detail screen and persists it.
- [ ] Repetitions are always displayed together with rounds in the latest card and history list.
- [ ] Long-pressing the equipment name opens a dialog containing the current name in a text field.
- [ ] The rename dialog offers "Save" and "Cancel"; saving persists the new name and updates the title, canceling discards changes.
- [ ] Saving an empty name is rejected with a validation message.
