# UC02: Add Machine

## 1. Description
The user creates a new workout machine by entering a name and optionally selecting or taking a photo. Upon saving, the machine is persisted and immediately available on the overview grid.

> **Design reference:** Colors/validation see [Design System](design-system.md#8-error-handling--validation), image storage see [UC10](uc10-image-storage.md).

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is on the main overview screen.

---

## 4. Main Flow
1. The user taps the `+` Floating Action Button on the overview screen.
2. The system displays the `MachineDialog` with:
   - Title (`add_machine`).
   - Single-line text input for equipment name (`machine_name`).
   - Image placeholder button (`upload_image`) or photo preview.
   - Cancel and Save action buttons.
3. The user enters a non-blank name.
4. Optional image selection:
   - The user taps the image area.
   - System opens a unified chooser offering Camera (`IMAGE_CAPTURE`) and Gallery (`ACTION_GET_CONTENT` with `image/*`).
   - The user selects a picture or takes a photo.
   - `ImageStorage` saves the photo to internal app storage and returns the local file path.
   - The dialog displays the image thumbnail with a red `×` icon button (styled like the add FAB) partially overlaying the bottom-right corner of the image.
5. The user taps "Save".
6. The system validates the input:
   - If the name is blank, `isError = true` is set on the text field and `please_name` is shown as `supportingText` in `#FF8A80`.
   - If valid, `onSave(name.trim(), imagePath)` is called → `FitProgressApp` calls `machineRepository.addMachine(name, image)`.
7. The dialog closes, and the new machine appears in the overview grid.

---

## 5. Alternative & Exception Flows
- **User Cancels:** The user taps "Cancel" or outside the dialog. No changes are saved.
- **Empty Name Submission:** If the name is empty or consists only of whitespace, the text field indicates an error state (`isError = true`, `please_name` supporting text) and saving is blocked.
- **Image Removal:** The user taps the red `×` icon button (`SmallFloatingActionButton`, `#B3261E` background, `Color.White` text, `22.sp`) partially overlaying the bottom-right corner of the image (`offset(x=16.dp, y=16.dp)`). The internal file path is reset to empty string, and the placeholder is restored. No separate text link is shown.
- **Camera/Gallery Aborted:** If the user cancels the picker, the existing selection remains unchanged.
- **Image Aspect Ratio:** The preview image is displayed with `ContentScale.Crop` inside an `aspectRatio` box clamped to `[0.45f, 3f]`, centered in a `130.dp`-high container.

---

## 6. Acceptance Criteria
- [ ] Equipment cannot be saved with an empty name.
- [ ] Machine name is automatically trimmed of leading and trailing whitespace.
- [ ] Camera and Gallery intents are correctly invoked via `ActivityResultContracts.StartActivityForResult` with `Intent.createChooser` and `EXTRA_INITIAL_INTENTS` for camera.
- [ ] Selected photos are saved inside the app-internal `filesDir` (never in external cache) via `ImageStorage.copyImageToAppStorage` or `saveBitmapToAppStorage`.
- [ ] Newly added machines immediately appear in the UI without requiring an app restart.
- [ ] The dialog title switches between `add_machine` and `edit_machine` based on `initialName.isNotBlank()`.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Added design-system reference, corrected validation details, image removal button specifics, aspect ratio handling, dialog title logic, changelog | `specs/uc02-add-machine.md` |
