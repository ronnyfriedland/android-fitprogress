# UC07: Progress Chart

## 1. Description
The user toggles an interactive bar chart on the detail screen that visualizes the last 10 workout entries. Bar height represents **training volume** (`weight × reps × rounds` when weight is present, otherwise `reps × rounds`); **color** represents **intensity** (`weight × reps / rounds` when weight is present, otherwise `reps / rounds`). Higher intensity → darker green. The chart is implemented as a stacked bar chart with rounded corners, dashed grid lines, and a hover/tap tooltip.

> **Design reference:** Colors and tokens see [Design System](design-system.md#2-design-tokens-colors).

---

## 2. Actors
- Mobile App User / Athlete

---

## 3. Preconditions
- The user is on `DetailScreen` for a machine with at least one workout entry.
- `entries.isNotEmpty()` — otherwise `ChartCard` is not rendered.

---

## 4. Main Flow
1. On `DetailScreen` the user sees the toggle button:
   - Chart hidden: `show_chart` ("Show progress chart" / "Verlauf als Diagramm anzeigen" / "Mostrar gráfico de progreso")
   - Chart visible: `hide_chart` ("Hide chart" / "Diagramm ausblenden" / "Ocultar gráfico")
2. The user taps the button → `showChart` toggles in `FitProgressApp`.
3. When `showChart == true` and `entries.isNotEmpty()`:
   - `ChartCard(entries)` is rendered.
   - **Data preparation:**
     - `entries` are sorted: `compareBy(parseDate(date)).thenBy(timestamp)` (oldest first).
     - `useWeight = sortedEntries.any { it.weight != null }` — globally decides whether weight is considered.
     - `takeLast(10)` — only the last 10 entries (not days!).
     - Per entry:
       - `volume = if (useWeight) weight * reps * rounds else reps * rounds` (weight=null → 0.0)
       - `intensity = if (useWeight) weight * reps / rounds else reps / rounds`
       - `label = formatDateTime(date, timestamp)` (date + time, locale-formatted)
   - **Rendering (`Canvas`, height 150dp):**
     - `maxVolume = max(volume)` → scales bar height to max. 72% of canvas height (`CHART_HEIGHT_FRACTION = 0.72f`).
     - `minIntensity`/`maxIntensity` → normalizes intensity to `[0,1]` for color interpolation.
     - **Color per bar:** `lerp(ChartGreenLight #8BC6A0, ChartGreenDark #1E5C3B, fraction)` — higher intensity = darker green.
     - **Geometry:** `computeBarRects()` computes per entry `BarRect(centerX, topY, left, right)`; bar width = `slotWidth * 0.6`, max. `48.dp`; horizontal padding `6.dp`.
     - **Grid:** 3 dashed horizontal lines at 25%/50%/75% of usable height (`Color.White.copy(alpha=0.14f)`, `PathEffect.dashPathEffect(4dp, 6dp)`).
     - **Bars:** Rounded corners (`6.dp` radius), fill `color.copy(alpha=0.85f)`, outline `Color.White.copy(alpha=0.45f)` (`Stroke 1dp`).
     - **Hover/Tap tooltip:**
       - `pointerInput` captures `Enter`/`Move`/`Press`/`Exit`.
       - `findHoveredBarIndex()` hits bars via `slotIndex` + Y-range (`topY - 28dp` to `baselineY + 28dp`).
       - On hover: vertical guide line (`color.copy(alpha=0.5f)`), bar highlight (`Color.White.copy(alpha=0.35f)`), tooltip box (`Surface2` background, `activeColor` border, `TextMain` text 11sp SemiBold) with `label` (date + time).
       - Tooltip position: above the bar, below if no space; horizontally centered, clamped to canvas edges.
4. The user can tap the button again → chart is hidden.

---

## 5. Alternative Flows
- **No entries:** `ChartCard` is not rendered (`entries.isNotEmpty()` condition). The toggle button remains visible but has no effect.
- **Single entry:** `pointCount == 1` → `slotWidth = usableWidth`, one centered bar.
- **All entries without weight:** `useWeight = false` → `volume = reps * rounds`, `intensity = reps / rounds`, color based on intensity (not weight).
- **Hover leaves canvas:** `PointerEventType.Exit` → `hoveredIndex = null`, tooltip disappears.

---

## 6. Acceptance Criteria
- [ ] Toggle button text dynamically switches between `show_chart` and `hide_chart`.
- [ ] Chart shows at most the last 10 entries (not days), sorted oldest→newest left to right.
- [ ] Bar height = `weight × reps × rounds` (weight=null → 0) when at least one entry has weight, otherwise `reps × rounds`.
- [ ] Bar color interpolates from `#8BC6A0` (lowest intensity) to `#1E5C3B` (highest intensity) based on `weight × reps / rounds` (or `reps / rounds` without weight).
- [ ] When `minIntensity == maxIntensity` (identical intensity) → `fraction = 0` → `#8BC6A0`.
- [ ] Grid lines are dashed (`4dp/6dp`) at 25%/50%/75% height.
- [ ] Hover/Tap on a bar shows tooltip with `formatDateTime` (date + time, locale-formatted).
- [ ] Tooltip disappears on `Exit` or when pointer no longer hits a bar.
- [ ] No legend text or scale labels below the canvas.

---

## 7. Changelog
| Date | Change | Files |
| :--- | :--- | :--- |
| 2026-12-27 | Spec aligned with implementation: bar chart instead of area chart, `takeLast(10)` entries instead of days, intensity-based color instead of weight, tooltip with date+time | `specs/uc07-progress-chart.md` |
