# UC05: Add Workout Entry

## 1. Description
The user logs a completed exercise set on the currently selected machine, recording the number of repetitions and optionally the weight in kilograms and the number of rounds. The weight field may be left empty (e.g. for bodyweight exercises); in that case the entry is stored without a weight. Multiple workout entries per day are fully supported and ordered chronologically with creation timestamps. Incomplete or invalid fields are visually highlighted with red borders and localized error labels, identical to the machine creation dialog.

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is currently viewing the machine's `DetailScreen`.

---

## 4. Main Flow
1. The user taps the `+` Floating Action Button on the detail screen.
2. The system opens `EntryDialog` with:
   - Title: `entry_title` ("Training entry").
   - Static date line: Prefilled with current system date formatted for the active locale (`MM/dd/yyyy` for English, `dd.MM.yyyy` for German/Spanish), while stored internally in `dd.MM.yyyy` format.
   - Outlined text field for **Weight (kg)** with decimal numeric keyboard (optional, may be left empty).
   - Outlined text field for **Repetitions** with integer numeric keyboard.
   - Outlined text field for **Rounds** with integer numeric keyboard (optional, defaults to 1).
   - Cancel and Save buttons.
3. The user inputs repetitions, optionally weight (supports both comma `,` and period `.` decimal separators), and optionally rounds. The weight field may be left empty.
4. The user taps "Save".
5. The system validates:
   - Weight is either empty (stored as no weight) or a valid positive non-negative number (`>= 0`).
   - Repetitions is a valid positive non-negative integer (`>= 0`).
   - Rounds is either empty (treated as `1`) or a valid integer `>= 1`; non-numeric or `< 1` input is rejected.
6. If any field is invalid or missing:
   - Sets `isError = true` on the invalid field(s).
   - Displays supporting error text in warning color (`0xFFFF8A80`):
     - For weight: `please_weight` ("Please enter a valid weight.") — only shown when a non-empty invalid value was entered.
     - For repetitions: `please_reps` ("Please enter repetitions.").
     - For rounds: `please_rounds` ("Please enter the rounds.").
   - Typing into an error-flagged field clears the error state immediately.
   - The dialog remains open.
7. If all fields are valid:
   - System calls `EntryRepository.addEntry(machineId, Entry(date, weight, reps, rounds))` where `weight` is `null` when the field was left empty.
   - Dialog closes.
   - Detail screen history list, latest stats card, and chart instantly update.

---

## 5. Alternative Flows
- **User Cancels:** Tapping "Cancel" or outside the dialog dismisses it without modifications.

---

## 6. Acceptance Criteria
- [ ] Date is automatically populated with the current date.
- [ ] The weight field is optional; leaving it empty saves the entry without a weight.
- [ ] Both German comma (`75,5`) and standard dot (`75.5`) decimal formats are correctly parsed.
- [ ] Empty or invalid fields are highlighted with red outlines and clear localized supporting error text.
- [ ] Error highlighting matches the visual style and behavior of `MachineDialog`.
- [ ] Entries are persisted immediately to local storage via `EntryRepository`, including the rounds value.
- [ ] Entries stored before the rounds feature load with `rounds = 1`.
- [ ] Empty rounds input defaults to `1`; values `< 1` or non-numeric input show a validation error.
- [ ] Multiple entries per day are supported; newly added entries on the same day automatically become the latest entry on top of the history list and in the latest performance card.
