# UC09: Data Persistence & Repository Architecture

## 1. Description
The persistence layer manages storage and retrieval of workout machines and workout records using Android's private SharedPreferences with structured JSON serialization, clean interface abstraction, and seamless migration from legacy formats.

> **Design reference:** Domain model see [Design System](design-system.md#7-domain-model), date formats see [Design System](design-system.md#6-date--number-formatting).

---

## 2. Architecture & Contracts

### 2.1 MachineRepository
Interface for the `Machine` domain (complete, incl. update methods):
```kotlin
interface MachineRepository {
    fun getMachines(): List<Machine>
    fun getMachine(id: Long): Machine?
    fun addMachine(name: String, image: String): List<Machine>
    fun deleteMachine(id: Long): List<Machine>
    fun updateMachineImage(id: Long, image: String): List<Machine>
    fun updateMachineName(id: Long, name: String): List<Machine>
    fun updateMachine(id: Long, name: String, image: String): List<Machine>
}
```
- **Implementation:** `SharedPreferencesMachineRepository`
- **Storage key:** `"machines"` in private preference file `"fitprogress"` (`Context.MODE_PRIVATE`)
- **JSON structure:** `[{"id": 1700000000000, "name": "Bench Press", "image": "path/to/img.jpg"}]`
- **ID generation:** `System.currentTimeMillis()` on `addMachine`
- **Error handling:** `getMachines()` catches `Exception` → `emptyList()`; `optString("image", "none")` as default.

### 2.2 EntryRepository
Interface for workout records per machine (complete):
```kotlin
interface EntryRepository {
    fun getEntries(machineId: Long): List<Entry>
    fun getLatestEntry(machineId: Long): Entry?
    fun addEntry(machineId: Long, entry: Entry): List<Entry>
    fun updateEntry(machineId: Long, oldEntry: Entry, newEntry: Entry): List<Entry>
    fun deleteEntry(machineId: Long, entry: Entry): List<Entry>
    fun deleteEntriesForMachine(machineId: Long)
}
```
- **Implementation:** `SharedPreferencesEntryRepository`
- **Storage key:** `"entries_{machineId}"` in private preference file `"fitprogress"`
- **JSON structure:** `[{"date": "14.11.2026", "weight": 82.5, "reps": 10, "rounds": 1, "timestamp": 1700000000000}]` — `weight` is **omitted** when `null`.
- **Sorting:** `entryComparator = compareByDescending(parseDate(date)).thenByDescending(timestamp)` — newest first.
- **Timestamp handling:** Missing `timestamp` in JSON → `parseDate(date) + index` as fallback.
- **Rounds default:** `optInt("rounds", 1).coerceAtLeast(1)` — legacy data without `rounds` → `1`.
- **Error handling:** `deserializeEntries` catches `Exception` → `emptyList()`.

---

## 3. Migration Strategy
To avoid data loss when upgrading from older monolithic formats where entries were nested inside machine objects:
1. On `getEntries(machineId)`:
   - If `"entries_{machineId}"` exists → parse and return.
   - Not found → inspect legacy `"machines"` array for `machineId`.
   - Legacy entries found → transparently save to `"entries_{machineId}"` and return.
2. Subsequent writes only update the isolated `"entries_{machineId}"` key.

---

## 4. DataExporter
`object DataExporter` exports all machines and entries as a JSON document:
- **Method:** `export(context, uri, machines, entriesProvider): Boolean`
- **Format:** `{ "version": 1, "exportedAt": <epoch_ms>, "machines": [...] }`
- **Streaming:** `OutputStreamWriter` (UTF-8) — no full in-memory buffering.
- **Entry fields:** `date`, `weight` (`null` when absent), `reps`, `rounds` — **no `timestamp`** in export.
- **Return:** `true` on success, `false` on error (e.g. `openOutputStream` → `null`).

---

## 5. Acceptance Criteria
- [ ] Complete separation of storage keys for machines (`"machines"`) and entries (`"entries_{machineId}"`).
- [ ] SharedPreferences operations run in private mode (`Context.MODE_PRIVATE`).
- [ ] Legacy nested entries are seamlessly migrated on first read.
- [ ] Deleting a machine purges its specific `"entries_{machineId}"` key.
- [ ] `EntryRepository.updateEntry` replaces only the first matching entry (`replaced` flag), re-sorts and persists.
- [ ] `DataExporter` writes via `OutputStreamWriter` (streaming), not via `String.toByteArray()`.
- [ ] Export contains `version`, `exportedAt`, `machines` with `id`, `name`, `image`, `entries`.

---

## 6. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: complete interfaces (update methods added), timestamp fallback, rounds default, DataExporter section, error handling | `specs/uc09-data-persistence.md` |
