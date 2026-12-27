# UC05: Add Workout Entry

## 1. Description
The user logs a completed exercise set on the currently selected machine by entering the number of repetitions and optionally the weight in kilograms and the number of rounds. The weight field may be left empty (e.g. for bodyweight exercises); in that case the entry is stored without a weight. Multiple workout entries per day are fully supported and sorted chronologically with creation timestamps. Invalid or incomplete fields are visually highlighted with red borders and localized error messages, identical to the machine creation dialog.

> **Design reference:** Colors/validation see [Design System](design-system.md#8-error-handling--validation), date formats see [Design System](design-system.md#6-date--number-formatting).

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is on `DetailScreen` for a machine.

---

## 4. Main Flow
1. The user taps the FAB `+` on the detail screen.
2. `FitProgressApp` sets `entryPendingEdit = null`, `showEntryDialog = true`.
3. `EntryDialog` opens with:
   - Title: `entry_title` ("Training entry" / "Trainingseintrag" / "Registro de entrenamiento")
   - Static date line: `formatDate(currentStorageDate(), locale)` — locale-formatted (`MM/dd/yyyy` for en, `dd.MM.yyyy` for de/es), stored internally as `dd.MM.yyyy`.
   - `OutlinedTextField` for **Weight (kg)**: `KeyboardType.Decimal`, optional (may be empty).
   - `OutlinedTextField` for **Repetitions**: `KeyboardType.Number`, required.
   - `OutlinedTextField` for **Rounds**: `KeyboardType.Number`, optional (default `1`).
   - Buttons: `cancel` / `save`.
4. The user enters values. Weight supports comma `,` and dot `.` (via `replace(',', '.')`).
5. The user taps "Save".
6. Validation:
   - `weight`: empty OR valid non-negative number (`>= 0`). Empty → `null`.
   - `reps`: valid non-negative integer (`>= 0`), **not empty**.
   - `rounds`: empty OR valid integer `>= 1`; empty → `1`.
7. On invalid fields:
   - `isError = true` on affected fields.
   - `supportingText` in `#FF8A80`: `please_weight` / `please_reps` / `please_rounds`.
   - Dialog stays open.
8. On valid fields:
   - `onSave(weight, reps, rounds)` → `FitProgressApp` calls `entryRepository.addEntry(selected.id, Entry(date, weight, reps, rounds))`.
   - `date = currentStorageDate()` (today, `dd.MM.yyyy`).
   - `timestamp = System.currentTimeMillis()` (default in `Entry` constructor).
   - Dialog closes; `entriesForSelected` is updated.
   - Detail screen (history, latest card, chart) updates immediately.

---

## 5. Alternative Flows
- **User cancels:** `cancel` button or tapping outside → `onDismiss`, no changes.
- **Edit mode:** See [UC13](uc13-edit-workout-entry.md) — `initialEntry != null` → fields pre-filled, `onSave` calls `updateEntry` instead of `addEntry`.
- **Weight empty:** Stored as `null`; display shows `–`.
- **Rounds empty:** Stored as `1`.

---

## 6. Acceptance Criteria
- [ ] Date is automatically pre-filled with the current date.
- [ ] Weight field is optional; empty field saves entry without weight (`null`).
- [ ] German comma (`75,5`) and dot (`75.5`) decimal formats are correctly parsed.
- [ ] Empty or invalid fields are highlighted with red borders and clear localized error messages.
- [ ] Error highlighting matches `MachineDialog` visually and behaviorally.
- [ ] Entries are persisted immediately via `EntryRepository`, including rounds value.
- [ ] Entries stored before the rounds feature load with `rounds = 1`.
- [ ] Empty rounds field defaults to `1`; values `< 1` or non-numeric show validation error.
- [ ] Multiple entries per day are supported; newly added entries on the same day automatically become the latest entry on top of history and latest card.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: `EntryDialog` signature, validation rules (weight optional, rounds default 1), date format, `Entry` constructor with `timestamp` | `specs/uc05-add-workout-entry.md` |
