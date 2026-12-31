package sedgeworks.district;

import init.constant.C;
import init.sprite.SPRITES;
import settlement.main.ON_TOP_RENDERABLE;
import snake2d.MButt;
import snake2d.Renderer;
import snake2d.SPRITE_RENDERER;
import snake2d.util.color.COLOR;
import snake2d.util.color.ColorImp;
import snake2d.util.datatypes.AREA;
import snake2d.util.datatypes.DIR;
import snake2d.util.gui.GUI_BOX;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.sets.ArrayList;
import snake2d.util.sets.LIST;
import util.gui.misc.GBox;
import util.gui.misc.GButt;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import util.rendering.RenderData;
import util.rendering.ShadowBatch;
import view.main.VIEW;
import view.subview.GameWindow;
import view.tool.PLACER_TYPE;
import view.tool.PlacableMulti;

final class InspectorTool extends PlacableMulti {
    private Totals last;
    private DistrictBounds selected;
    private Totals preview;
    private DistrictBounds previewBounds;
    private long previewAt;
    private final LIST<CLICKABLE> panel;
    private static final COLOR BORDER = new ColorImp(40, 115, 127);

    // Added only while this tool is active; consume its one-frame render registration
    // even when no settlement map is visible or the tool has just been switched.
    private final ON_TOP_RENDERABLE outline = new ON_TOP_RENDERABLE() {
        @Override protected void render(Renderer renderer, ShadowBatch batch, RenderData data, double ds) {
            try {
                DistrictBounds bounds = selected;
                if (bounds == null || !VIEW.s().tools.is(InspectorTool.this) || MButt.LEFT.isDown()) return;
                BORDER.bind();
                try {
                    bounds.visibleBorder(data.tx1(), data.ty1(), data.tx2()+1, data.ty2()+1, (tx,ty) -> {
                        int mask = 0;
                        for (int i=0; i<DIR.ORTHO.size(); i++) {
                            DIR d = DIR.ORTHO.get(i);
                            if (bounds.contains(tx+d.x(),ty+d.y())) mask |= d.mask();
                        }
                        int x = data.x1() + (tx-data.tx1()) * C.TILE_SIZE;
                        int y = data.y1() + (ty-data.ty1()) * C.TILE_SIZE;
                        SPRITES.cons().BIG.outline.render(renderer, mask, x, y);
                    });
                } finally { COLOR.unbind(); }
            } catch (RuntimeException | LinkageError ex) {
                InspectorScript.logFailure(ex);
            } finally {
                remove();
            }
        }
    };

    InspectorTool() {
        super(InspectorHotkey.NAME, InspectorHotkey.DESC, SPRITES.icons().m.citizen);
        GuiSection stats = new GuiSection() {
            @Override public void hoverInfoGet(GUI_BOX box) {
                if (last != null) show((GBox) box, last, selected);
                else box.text("Drag a rectangle to measure a district.");
            }
        };
        stats.addDown(0, new GStat() {
            @Override public void update(GText text) {
                if (last == null || selected == null) text.add("Drag to inspect a district");
                else text.add(selected.width()).add(" x ").add(selected.height()).add(" = ").add(String.valueOf(selected.tileArea())).add(" tiles");
            }
        }.increase().r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (selected == null) text.add("Distance: --");
                else text.add("Horizontal: ").add(selected.horizontalDelta()).add(" | Vertical: ").add(selected.verticalDelta()).add(" tiles");
            }
        }.r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (selected == null) text.add("Straight-line: --");
                else text.add("Straight-line: ").add(selected.straightLineText()).add(" tiles");
            }
        }.r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (last == null) text.add("Jobs: --");
                else text.add("Jobs: ").add(last.employed).add(" / ").add(last.requested).add(" requested | max ").add(last.maximum);
            }
        }.r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (last == null) text.add("Beds: --");
                else text.add("Beds: ").add(last.residents).add(" / ").add(last.beds).add(" occupied | ").add(last.vacantBeds()).add(" free");
            }
        }.r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (last == null) text.add("Measure before expanding");
                else {
                    text.add("Open jobs: ").add(last.vacancies()).add(" | ");
                    if (last.deficit() > 0) text.errorify().add("Beds needed: ").add(last.deficit());
                    else text.add("Surplus beds: ").add(last.surplus());
                }
            }
        }.r());
        stats.addDown(3, new GStat() {
            @Override public void update(GText text) {
                if (last == null) text.add("Unfinished rooms: --");
                else text.add("Unfinished rooms: ").add(last.unfinished).add(" (excluded)");
            }
        }.r());
        stats.addDown(4, new GButt.ButtPanel("Clear selection") {
            @Override protected void clickA() { clearSelection(); }
            @Override protected void renAction() { activeSet(selected != null); }
        }.hoverInfoSet("Clear the outline and stats without leaving the inspector."));
        stats.body().setWidth(420);
        panel = new ArrayList<CLICKABLE>(stats);
    }
    private void clearSelection() {
        selected = null;
        last = null;
        preview = null;
        previewBounds = null;
        outline.remove();
    }
    private static DistrictBounds bounds(AREA a) {
        DistrictBounds b = new DistrictBounds(a.body().x1(),a.body().y1(),a.body().x2(),a.body().y2());
        return b.empty() ? b : DistrictBounds.fromEndpoints(b.x1(),b.y1(),b.x2()-1,b.y2()-1);
    }
    @Override public boolean canBePlacedAs(PLACER_TYPE type) { return type == PLACER_TYPE.SQUARE; }
    @Override public CharSequence isPlacable(int x, int y, AREA a, PLACER_TYPE type) { return null; }
    @Override public void place(int x, int y, AREA a, PLACER_TYPE type) { /* inspection only */ }
    @Override public LIST<CLICKABLE> getAdditionalButt() { return panel; }
    @Override public void updateRegardless(GameWindow window, AREA a) {
        if (selected != null && !MButt.LEFT.isDown()) outline.add();
        else outline.remove();
    }
    @Override public void finishPlacing(AREA a) {
        try {
            DistrictBounds next = bounds(a);
            if (next.empty()) return;
            Totals nextTotals = DistrictScanner.scan(a, true);
            selected = next;
            last = nextTotals;
            outline.add();
        } catch (RuntimeException | LinkageError ex) {
            InspectorScript.logFailure(ex);
        }
    }
    @Override public void renderPlaceHolder(SPRITE_RENDERER r, int mask, int x, int y, int tx, int ty, AREA a, PLACER_TYPE type, boolean isPlacable, boolean areaIsPlacable) {
        // Hovering a single tile after a completed drag must not displace the selection.
        if (selected == null || MButt.LEFT.isDown())
            super.renderPlaceHolder(r,mask,x,y,tx,ty,a,type,isPlacable,areaIsPlacable);
    }
    @Override public void placeInfo(GBox box, int okTiles, AREA a) {
        if (selected != null && !MButt.LEFT.isDown()) return;
        try {
            long now = System.nanoTime();
            DistrictBounds next = bounds(a);
            if (preview == null || !next.equals(previewBounds) || now-previewAt > 250_000_000L) {
                preview = DistrictScanner.scan(a);
                previewAt = now;
                previewBounds = next;
            }
            show(box, preview, previewBounds);
        } catch (RuntimeException | LinkageError ex) {
            box.error("District Inspector could not read this area.");
            InspectorScript.logFailure(ex);
        }
    }
    private static void row(GBox box, String label, int value) {
        box.textLL(label); box.tab(6); box.add(box.text().add(value)); box.NL();
    }
    static void show(GBox box, Totals t, DistrictBounds b) {
        box.title("District Inspector"); box.NL();
        if (b != null) {
            box.textLL("Selected dimensions"); box.tab(6);
            box.add(box.text().add(b.width()).add(" x ").add(b.height())); box.NL();
            box.textLL("Selected tile area"); box.tab(6);
            box.add(box.text().add(String.valueOf(b.tileArea()))); box.NL();
            row(box, "Horizontal distance (tiles)", b.horizontalDelta());
            row(box, "Vertical distance (tiles)", b.verticalDelta());
            box.textLL("Straight-line distance"); box.tab(6);
            box.add(box.text().add(b.straightLineText()).add(" tiles")); box.NL();
            box.textSL("Distance is between tile centers, not a walking route."); box.NL();
            box.sep();
        }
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

