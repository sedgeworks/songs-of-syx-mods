# Songs of Syx mods — Sedge

## District Inspector (V71)

A read-only neighborhood planning tool. Open **Tools (cog) → District Inspector**, then drag a rectangle over the city. The selection tooltip reports staffing, bed capacity, occupied and vacant beds, housing deficit/surplus, and queued odd-job tile count. Release to retain the cyan area outline with only Details and Clear controls in the native tool panel. The snapshot persists as you move the cursor and pan/zoom. Drag again to replace it; Clear selection removes the snapshot; right-click/Close exits the tool. Click Details to open a dismissible native popup with exact totals, unfinished rooms, and actual workers and residents grouped by species. Species data is sampled only when the rectangle is released. By default the District Inspector shortcut is unbound. Hover the Tools menu entry and press the normal Assign-hotkey command (Ctrl+H by default), or bind District Inspector under settlement keyboard controls. The game stores your binding.

The inspector also measures inclusive rectangle width × height and tile area, horizontal/vertical distance in tiles between the selected endpoints, and straight-line Euclidean distance. For example, a 4 × 5 tile rectangle covers 20 tiles and its endpoints are 3 tiles apart horizontally, 4 vertically, and 5 in a straight line. A single tile has area one and zero endpoint distance. This is geometric distance, not a pathfinding or walking-distance estimate. Measurements appear during the drag and in the Details popup. A building intersecting the rectangle counts once in full. Requested jobs are the existing workplace's staffing slider (active buildings only); maximum jobs includes installed workplace capacity, even for inactive rooms. Beds are regular homes, not noble chambers. The housing gap is requested jobs minus beds, an area planning indicator rather than the number of homeless residents. It doesn't account for commuting, species restrictions or non-workers. Odd jobs (such as construction, clearing and roads) are counted separately as selected tile orders, not employee positions. The queued count includes reserved, blocked, dormant and available job-map entries: it is not a count of available tasks or workers. The breakdown identifies those within unfinished rooms and all other orders; wild harvest markers without a current job-map entry are listed separately. Dedicated builder-office staffing, like other assigned room positions, remains part of permanent employment. The game may require more than one action to finish a tile; task tiles do not contribute to the housing gap. The public read-only marker API does not expose job reservation state or unique assigned oddjobbers. Unfinished buildings are counted separately, never as completed jobs or beds. Their eventual staffing and bed counts are not estimated yet, since the engine establishes capacity on completion and different room types calculate it differently.

### Build

Requires Songs of Syx V71, Polyphon, and Java 21 (JDK or the game's bundled runtime plus Eclipse ECJ). The build is local only; it does not modify your installation, saves, Steam Workshop, or Zomboid repositories.

```powershell
.\build.ps1
```

Customize `-Game`, `-Polyphon`, `-JavaHome`, or `-Ecj` as needed. The build creates `dist\DistrictInspector` containing only the mod, and runs independent aggregation tests. For manual installation, after approval and with the game closed, copy the folder into the game's local mod folder, enable Polyphon and District Inspector in the launcher, then restart. Test on a disposable save before using an established city.

### Continuous integration

GitHub-hosted Ubuntu runners execute the dependency-free district aggregation, geometric measurement, and live preview formatting tests on every push and pull request. Full mod compilation and in-game tests remain local because the installed Songs of Syx and Polyphon JARs are not distributed in this repository. No Steam publication or deployment runs automatically.

### Credits and license

This game mod includes game sources licensed by Gamatron AB under the Game Modding License. No game source or binary is bundled. Uses the public Polyphon API; Polyphon is separately distributed by VizardAlpha. The tool-menu extension pattern is documented by LordApcom's MIT-licensed [Songs of Syx mods](https://github.com/LordApcom/songs-of-syx-mods); no proprietary Polyphon code was inspected.

