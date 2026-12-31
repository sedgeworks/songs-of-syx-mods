package sedgeworks.district;

import init.sprite.SPRITES;
import snake2d.util.datatypes.AREA;
import snake2d.util.gui.GUI_BOX;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.sets.ArrayList;
import snake2d.util.sets.LIST;
import util.gui.misc.GBox;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import view.tool.PLACER_TYPE;
import view.tool.PlacableMulti;

final class InspectorTool extends PlacableMulti {
    private Totals last;
    private Totals preview;
    private long previewAt;
    private int x1, y1, x2, y2;
    private final LIST<CLICKABLE> panel;

    InspectorTool() {
        super("District Inspector", "Drag a rectangle to measure jobs and housing; no changes are made.", SPRITES.icons().m.citizen);
        GuiSection stats = new GuiSection() {
            @Override public void hoverInfoGet(GUI_BOX box) {
                if (last != null) show((GBox) box, last);
                else box.text("Drag a rectangle to measure a district.");
            }
        };
        stats.addDown(0, new GStat() {
            @Override public void update(GText text) {
                text.add(last == null ? "Drag to inspect a district" : "Jobs: " + last.requested + " | Beds: " + last.beds);
            }
        }.increase().r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (last == null) text.add("Measure before expanding");
                else if (last.deficit() > 0) text.errorify().add("Beds needed: ").add(last.deficit());
                else text.add("Surplus beds: ").add(last.surplus());
            }
        }.r());
        stats.body().setWidth(320);
        panel = new ArrayList<CLICKABLE>(stats);
    }
    @Override public boolean canBePlacedAs(PLACER_TYPE type) { return type == PLACER_TYPE.SQUARE; }
    @Override public CharSequence isPlacable(int x, int y, AREA a, PLACER_TYPE type) { return null; }
    @Override public void place(int x, int y, AREA a, PLACER_TYPE type) { /* inspection only */ }
    @Override public LIST<CLICKABLE> getAdditionalButt() { return panel; }
    @Override public void finishPlacing(AREA a) {
        try { last = DistrictScanner.scan(a, true); }
        catch (RuntimeException | LinkageError ex) { last = null; InspectorScript.logFailure(ex); }
    }
    @Override public void placeInfo(GBox box, int okTiles, AREA a) {
        try {
            long now = System.nanoTime();
            if (preview == null || x1 != a.body().x1() || y1 != a.body().y1() ||
                x2 != a.body().x2() || y2 != a.body().y2() || now-previewAt > 250_000_000L) {
                preview = DistrictScanner.scan(a);
                previewAt = now;
                x1 = a.body().x1(); y1 = a.body().y1(); x2 = a.body().x2(); y2 = a.body().y2();
            }
            show(box, preview);
        } catch (RuntimeException | LinkageError ex) {
            box.error("District Inspector could not read this area.");
            InspectorScript.logFailure(ex);
        }
    }
    private static void row(GBox box, String label, int value) {
        box.textLL(label); box.tab(6); box.add(box.text().add(value)); box.NL();
    }
    static void show(GBox box, Totals t) {
        box.title("District Inspector"); box.NL();
        row(box, "Current employees", t.employed);
        row(box, "Requested jobs", t.requested);
        row(box, "Maximum jobs", t.maximum);
        row(box, "Job vacancies", t.vacancies());
        box.sep();
        row(box, "Housing capacity", t.beds);
        row(box, "Occupied beds", t.residents);
        row(box, "Vacant beds", t.vacantBeds());
        if (t.deficit() > 0) row(box, "Additional beds needed", t.deficit());
        else row(box, "Beds above requested jobs", t.surplus());
        row(box, "Unfinished rooms (excluded)", t.unfinished);
        if (!t.species.isEmpty()) {
            box.sep(); box.textLL("Species: workers / residents"); box.NL();
            for (var entry : t.species.entrySet()) {
                box.textLL(entry.getKey()); box.tab(6);
                box.add(box.text().add(entry.getValue()[0]).add(" / ").add(entry.getValue()[1])); box.NL();
            }
        }
        box.textSL("Whole intersecting rooms; regular beds only. Gap is a planning estimate.");
    }
}

