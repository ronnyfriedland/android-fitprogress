# UC12: Data Export

## 1. Description
`DataExporter` exports all stored workout data (machines and their entries) as a single JSON file. The user selects a save location via the system file picker; the app streams the JSON to the destination and reports success or failure via the return value.

> **Design reference:** Persistence details see [UC09](uc09-data-persistence.md#4-dataexporter), domain model see [Design System](design-system.md#7-domain-model).

> **Status:** Implemented. Triggered via a download-style icon button (`DownloadIcon`, arrow down onto a line) in the `OverviewScreen` header. Tapping it launches `ActivityResultContracts.CreateDocument("application/json")`; the chosen `Uri` is passed to `DataExporter.export()` and success/failure is shown via a localized `Toast`.

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- `DataExporter.export()` is called with `context`, `uri`, `machines` and `entriesProvider`.
- The user has obtained a `Uri` via `ActivityResultContracts.CreateDocument` or equivalent.

---

## 4. Main Flow
1. Caller provides `machines: List<Machine>` and `entriesProvider: (Long) -> List<Entry>`.
2. `DataExporter.export(context, uri, machines, entriesProvider)` is invoked.
3. `context.contentResolver.openOutputStream(uri)` opens the stream; on `null` → `false`.
4. `OutputStreamWriter(stream, Charsets.UTF_8)` wraps the stream (streaming, no in-memory buffering).
5. JSON document is written:
   ```json
   {
     "version": 1,
     "exportedAt": 1700000000000,
     "machines": [
       {
         "id": 1700000000000,
         "name": "Bench Press",
         "image": "iVBORw0KGgoAAAANSUhEUg...",
         "entries": [
           { "date": "14.11.2026", "weight": 82.5, "reps": 10, "rounds": 1 }
         ]
       }
     ]
   }
   ```
   - `weight` is `null` when the entry has no weight.
   - `image` contains the machine image **base64-encoded** (`Base64.NO_WRAP`), read from the stored file path; it is `null` when the machine has no image (`""`, `"none"`) or the file cannot be read.
   - `timestamp` is **not** exported.
   - `rounds` is always exported (default `1`).
6. `writer.write(root.toString(2))` — pretty-printed with 2-space indent.
7. `writer.flush()` and `use` blocks close stream + writer.
8. Returns `true` on success, `false` on exception or `null` stream.

---

## 5. Alternative & Exception Flows
- **`openOutputStream` → `null`:** Returns `false`, no exception.
- **Exception during write:** Returns `false`, stream/writer closed via `use`.
- **Empty dataset:** Export is allowed; `machines` is `[]` or machines without `entries`.
- **Missing/unreadable image file:** `image` is exported as `null`; export continues.

---

## 6. Acceptance Criteria
- [ ] `DataExporter.export` returns `Boolean` (`true`/`false`).
- [ ] JSON is written via `OutputStreamWriter` (streaming), not via `String.toByteArray()`.
- [ ] Export contains `version`, `exportedAt`, `machines` with `id`, `name`, `image`, `entries`.
- [ ] `image` is the base64-encoded image content (not a file path) or `null` when absent/unreadable.
- [ ] Entries contain `date`, `weight` (`null` when absent), `reps`, `rounds` — **no `timestamp`**.
- [ ] `weight` is exported as `JSONObject.NULL` when `null`.
- [ ] Errors are returned as `false`, no exceptions propagate.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: `DataExporter` object instead of UI flow, no export button exists, JSON structure corrected (no `timestamp`, `weight` as `NULL`), streaming via `OutputStreamWriter` | `specs/uc12-data-export.md` |
| 2026-12-28 | `image` now exports the base64-encoded image content instead of the file path; `null` when no image or unreadable | `app/src/main/java/de/ronnyfriedland/data/DataExporter.kt`, `specs/uc12-data-export.md` |
