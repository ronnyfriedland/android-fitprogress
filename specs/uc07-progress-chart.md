# UC07: Progress Chart

## 1. Description
The user toggles a visual area chart on the detail screen to observe recent performance trends. The chart renders one data point per training day connected as a filled area graph, where the vertical height represents the total daily training volume. When at least one entry has a weight, volume is computed as `weight × reps × rounds` summed over all entries of that day and weightless entries count as weight `0`. When no entry has a weight at all, the chart ignores weight entirely and volume is computed as `reps × rounds` summed per day with uniform coloring. Both height and color intensity are dynamically scaled within the viewed window: higher daily volumes produce taller points, and higher daily weights produce darker shades of green for that day.

---

## 2. Actors
- Mobile App User

---

## 3. Preconditions
- The user is on `DetailScreen` for a machine with at least one recorded workout entry.

---

## 4. Main Flow
1. On `DetailScreen`, the user views the toggle button:
   - If chart is hidden: displays localized text `show_chart` ("Show progress chart").
   - If chart is visible: displays localized text `hide_chart` ("Hide chart").
2. The user taps the button to toggle chart visibility.
3. When shown:
   - The system retrieves the workout entries, sorts them chronologically (oldest to newest), and determines the volume metric: if at least one entry has a weight, volume is `weight × reps × rounds` (weightless entries count as weight `0`); if no entry has a weight, volume is `reps × rounds` and weight is not considered. Entries are then grouped by date and up to the **last 10 training days** (`takeLast(10)`) are selected.
   - For each day:
     - Daily volume is computed as described above (see `UC05`).
     - Daily weight is computed as the maximum `weight` across all entries of that day (`0` for weightless entries; uniformly `0` when no entry has a weight, resulting in a single color).
   - Renders `ChartCard`:
     - Card title: localized `chart_title`.
     - **Canvas View (Area Chart):**
       - Computes `maxVolume = max(daily volume)` to scale each day's vertical height up to 72% of the canvas height from the bottom baseline.
       - Computes `minWeight` and `maxWeight` across the displayed days to normalize each day's weight to `[0, 1]`.
       - Maps each day's normalized weight to a green color gradient from light green (`#8BC6A0`) for the lowest weight to dark green (`#1E5C3B`) for the highest weight (higher weight = darker shade). When `minWeight == maxWeight`, `#8BC6A0` is used.
       - Orders days chronologically from left to right and renders:
         - A filled area under the graph line using a horizontal gradient of the per-day weight colors (semi-transparent).
         - A continuous stroke line connecting the daily points using the corresponding horizontal gradient of per-day weight colors.
         - Circular point markers at each day's coordinate in that day's weight-shaded color.
         - For a single day (`n == 1`), renders a flat horizontal area across the chart width with a centered point marker.
       - **Interactive Date Tooltip:**
         - Hovering (pointer move/enter) or tapping/scrubbing near a data point highlights that point, draws a vertical guide line to the baseline, and displays a tooltip above the point showing that day's date formatted for the active locale (`MM/dd/yyyy` for English, `dd.MM.yyyy` for German/Spanish).
         - Moving the pointer away, exiting the canvas, or tapping outside any point dismisses the tooltip.
4. The user can tap the toggle button again to collapse the chart and free up vertical screen space.

---

## 5. Acceptance Criteria
- [ ] Chart toggle button text updates dynamically between show and hide states.
- [ ] Chart displays up to the last 10 training days as an area chart (no bar chart), ordered chronologically from left to right.
- [ ] Each day's vertical value equals `weight × reps × rounds` (summed per day when multiple entries exist) when at least one entry has a weight — weightless entries count as weight `0` — or `reps × rounds` when no entry has a weight, scaled relative to the maximum daily volume in the displayed window.
- [ ] When no entry has a weight, the chart still renders all training days without weight-based coloring (uniform color).
- [ ] The color of the graph for each day becomes progressively darker as the day's weight increases, interpolated from light green (`#8BC6A0`) to dark green (`#1E5C3B`).
- [ ] Both the filled area and the top line/markers reflect the per-day weight shading.
- [ ] No explanatory scale note text is rendered underneath the chart canvas.
- [ ] Hovering or tapping a data point shows a tooltip with the point's date and highlights the point.
- [ ] Single-series legend/label reflects the volume metric (localized keys updated accordingly).
