# UC06: Delete Workout Entry

## 1. Description
The user deletes an individual workout entry from the machine's history list via a horizontal swipe gesture that reveals a red delete button with a trash icon.

> **Design reference:** Gestures see [Design System](design-system.md#4-interaction-patterns-gestures), colors see [Design System](design-system.md#2-design-tokens-colors).

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is on `DetailScreen` and at least one workout entry exists in the history list.

---

## 4. Main Flow
1. In the history list, the user swipes a workout entry card horizontally to the left (`dragDistance < -35f`).
2. `showDeleteButton` becomes `true` → red `Surface` button (`#B3261E`, `RoundedCornerShape(12.dp)`, `64×66.dp`) with `TrashIcon` (`25.dp`, `Color.White`) appears at the right edge of the row.
3. The user taps the red delete button.
4. `onDeleteEntry(entry)` → `FitProgressApp` calls `entryRepository.deleteEntry(selected.id, entry)`.
5. `entriesForSelected` is reassigned with the updated list.
6. The entry disappears; latest-entry card and chart update automatically.

---

## 5. Alternative Flows
- **Swipe back:** Horizontal drag right (`dragDistance > 35f`) → `showDeleteButton = false`, delete button disappears, card returns to full width.
- **Swipe abort:** Release without tapping trash icon → delete button remains visible until swiped back or scrolled.
- **No entry:** History list shows `entries_here`, no swipe possible.

---

## 6. Acceptance Criteria
- [ ] Swiping left reveals delete button with smooth drag detection.
- [ ] Swiping right hides delete button.
- [ ] Tapping the revealed delete button deletes the entry immediately.
- [ ] If the deleted entry was the latest one, the "Latest Entry" card automatically updates to the previous newest entry (or empty state if no entries remain).

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: swipe thresholds ±35px, delete button details (#B3261E, 64×66dp, TrashIcon 25dp), `onDeleteEntry` callback flow | `specs/uc06-delete-workout-entry.md` |
