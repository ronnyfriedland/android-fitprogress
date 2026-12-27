# UC13: Edit Workout Entry

## 1. Description
The user modifies an existing workout entry for the selected exercise machine. Performing a long press (long click) on an entry in the history list or the latest entry summary card opens the entry popup dialog pre-filled with the entry's existing weight (if any), repetitions, and rounds values. The user can update any of these fields and save the modifications, which immediately updates the persistence store, history list, latest metrics card, and progress chart while retaining the entry's original date and timestamp.

> **Design reference:** Validation rules identical to [UC05](uc05-add-workout-entry.md), colors see [Design System](design-system.md#8-error-handling--validation).

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is viewing the `DetailScreen` for a machine with at least one workout entry.

---

## 4. Main Flow
1. The user long-presses (long clicks) on a workout entry card in the history list or on the latest entry summary card.
2. `DetailScreen` calls `onEditEntry(entry)` → `FitProgressApp` sets `entryPendingEdit = entry`, `showEntryDialog = true`.
3. `EntryDialog` opens with `initialEntry = entry` and the same labels/texts as adding a new entry (`UC05`):
   - Title: `entry_title` ("Training entry" / "Trainingseintrag" / "Registro de entrenamiento").
   - Static date line: Prefilled with the entry's original date formatted for the active locale (`MM/dd/yyyy` for English, `dd.MM.yyyy` for German/Spanish) via `formatDate(initialEntry.date, locale)`.
   - Outlined text field for **Weight (kg)**: Pre-filled with `fmt(initialEntry.weight)` when weight exists, or left empty when `weight == null` (weight is optional, see `UC05`).
   - Outlined text field for **Repetitions**: Pre-filled with `initialEntry.reps.toString()`.
   - Outlined text field for **Rounds**: Pre-filled with `initialEntry.rounds.toString()`.
   - Cancel and Save buttons.
4. The user edits the weight, repetitions, or rounds.
5. The user taps "Save".
6. The system validates the input fields (identical to `UC05`):
   - Weight is either empty (stored as no weight) or a valid non-negative number (`>= 0`).
   - Repetitions is a valid non-negative integer (`>= 0`), not empty.
   - Rounds is either empty (treated as `1`) or a valid integer `>= 1`.
7. If validation passes:
   - `onSave(weight, reps, rounds)` → `FitProgressApp` creates `updatedEntry = editing.copy(weight = weight, reps = reps, rounds = rounds)` — **retaining original `date` and `timestamp`**.
   - `entryRepository.updateEntry(selected.id, editing, updatedEntry)` is called.
   - The dialog closes; `entryPendingEdit = null`.
   - `entriesForSelected` is updated; history list, latest stats card, and progress chart immediately reflect the updated metrics.

---

## 5. Alternative Flows
- **User Cancels:** Tapping "Cancel" or outside the dialog dismisses the dialog without making any changes.
- **Validation Failure:** If invalid inputs are submitted, error messages and red borders are displayed as in `UC05: Add Workout Entry`, and the dialog remains open.

---

## 6. Acceptance Criteria
- [ ] Long-pressing any entry in the history list opens the entry dialog pre-filled with that entry's weight (empty when the entry has no weight), reps, and rounds.
- [ ] Long-pressing the latest entry summary card opens the entry dialog pre-filled with the latest entry's values.
- [ ] The dialog uses the same localized texts as adding an entry (title `entry_title`, field labels, and buttons).
- [ ] The static date line displays the original entry's date.
- [ ] Weight field is pre-filled with formatted weight (`fmt()`, e.g. `75,5` for German locale) or left empty for weightless entries.
- [ ] Repetitions and rounds fields are pre-filled with current values.
- [ ] Saving updates the entry in local storage via `EntryRepository.updateEntry()`.
- [ ] The updated entry retains its original `date` and `timestamp` (via `Entry.copy()`).
- [ ] Updated values immediately refresh the UI (latest entry card, history list, and chart).

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Added design-system reference, corrected validation rules (reps not empty), `Entry.copy()` timestamp retention, pre-fill details, changelog | `specs/uc13-edit-workout-entry.md` |
