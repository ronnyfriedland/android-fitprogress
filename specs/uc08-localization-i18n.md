# UC08: Localization & Multi-Language Support (i18n)

## 1. Description
The app supports multiple languages dynamically based on device settings by reading string resources from localized property files in `app/src/main/assets/` — without hardcoded translation dictionaries in code.

> **Design reference:** Date formats see [Design System](design-system.md#6-date--number-formatting).

---

## 2. Supported Locales
- **German (`de`):** `assets/i18n_de.properties`
- **English (`en`):** `assets/i18n_en.properties` (default & fallback)
- **Spanish (`es`):** `assets/i18n_es.properties`

---

## 3. Resolution Mechanism
The `@Composable fun localized(context: Context, key: String): String` executes the following algorithm:

1. Detects device language via `Locale.getDefault().language.lowercase(Locale.ROOT)`.
2. Checks against supported languages (`de`, `es`); if no match → `en`.
3. Loads and caches the language property file `i18n_{lang}.properties` via `remember(language)`.
4. If active language is not `en`: loads `i18n_en.properties` as fallback parent (`Properties(fallbackProps).apply { putAll(localizedProps) }`).
5. Resolves the requested key:
   - Key exists in active language → translation.
   - Key missing in active language → English translation.
   - Key missing in both → raw key as safeguard.

---

## 4. Key Catalog
All translation files contain identical key sets (as of 2026-12-27):

| Category | Keys |
| :--- | :--- |
| Navigation & Header | `your_training`, `machines_count`, `last_entry`, `history`, `entry_title`, `splash_tagline` |
| Labels & Fields | `weight`, `repetitions`, `date`, `weight_kg`, `reps`, `reps_unit`, `rounds`, `rounds_unit`, `machine_name`, `own_image` |
| Actions | `upload_image`, `remove_image`, `save`, `cancel`, `delete`, `yes`, `no`, `show_chart`, `hide_chart` |
| Chart | `chart_title` |
| Prompts & Validation | `no_machines`, `add_first`, `no_entries`, `no_training_data`, `entries_here`, `please_name`, `please_weight`, `please_reps`, `please_rounds`, `delete_machine_title`, `delete_machine_message` |
| Machine Dialog | `add_machine`, `edit_machine`, `rename_machine` |

> **Note:** `chart_weight` and `chart_reps` do **not** exist in the properties files — they were removed when the chart switched to bar rendering.

---

## 5. Date & Number Formatting
- **Storage format:** ALWAYS `dd.MM.yyyy` (canonical), regardless of display language.
- **Display format:** `formatDate(date, locale)` → `de`/`es`: `dd.MM.yyyy`, otherwise `MM/dd/yyyy`.
- **Date+time:** `formatDateTime(date, timestamp, locale)` → `formatDate` + `HH:mm`.
- **Weight:** `fmt(value)` → `%.1f` with `Locale.GERMANY`, trailing `,0` removed (e.g. `75,5` → `75,5`, `80,0` → `80`).

---

## 6. Acceptance Criteria
- [ ] No hardcoded translation maps in Kotlin source code.
- [ ] Switching system language dynamically updates UI strings.
- [ ] Any unsupported language automatically resolves to English.
- [ ] Format specifiers (e.g. `%1$d`, `%1$s`) work correctly with `String.format(locale, ...)`.
- [ ] Dates render in `MM/dd/yyyy` for English and `dd.MM.yyyy` for German/Spanish.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: key catalog corrected (`chart_weight`/`chart_reps` removed, `rounds`/`rounds_unit`/`rename_machine` added), date formatting clarified | `specs/uc08-localization-i18n.md` |
