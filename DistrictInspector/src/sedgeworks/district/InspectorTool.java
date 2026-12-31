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
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.clickable.CLICKABLE;
import snake2d.util.sets.ArrayList;
import snake2d.util.sets.LIST;
import util.gui.misc.GBox;
import util.gui.misc.GButt;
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
        GuiSection controls = new GuiSection();
        controls.hoverInfoSet("Drag a rectangle to inspect it. Open Details after releasing.");
        final int buttonWidth = 86, buttonHeight = 26, gap = 4;
        GButt.ButtPanel details = new GButt.ButtPanel("Details") {
            @Override protected void clickA() { showDetails(this); }
            @Override protected void renAction() { activeSet(last != null); }
        };
        details.setDim(buttonWidth,buttonHeight).hoverInfoSet("Expand the exact totals, unfinished rooms, and actual species breakdown.");
        controls.add(details,0,0);
        GButt.ButtPanel clear = new GButt.ButtPanel("Clear") {
            @Override protected void clickA() { clearSelection(); }
            @Override protected void renAction() { activeSet(selected != null); }
        };
        clear.setDim(buttonWidth,buttonHeight).hoverInfoSet("Clear the snapshot and outline while keeping the tool open.");
        controls.add(clear,buttonWidth+gap,0);
        panel = new ArrayList<CLICKABLE>(controls);
    }
    private void showDetails(CLICKABLE trigger) {
        if (last == null) return;
        try {
            GBox box = new GBox();
            show(box,last,selected);
            GuiSection content = new GuiSection();
            content.add(box.asRenObj());
            content.addDownC(4,new GButt.ButtPanel("Close details") {
                @Override protected void clickA() { VIEW.inters().popup.close(); }
            });
            VIEW.inters().popup.show(content,trigger);
        } catch (RuntimeException | LinkageError ex) {
            InspectorScript.logFailure(ex);
        }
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
            showPreview(box,preview,previewBounds);
        } catch (RuntimeException | LinkageError ex) {
            box.error("District Inspector could not read this area.");
            InspectorScript.logFailure(ex);
        }
    }
    private static void showPreview(GBox box, Totals t, DistrictBounds b) {
        CompactSummary s = CompactSummary.of(t,b);
        box.title("District Inspector"); box.NL();
        box.textLL("Tiles: "+s.dimensions()); box.NL();
        box.textLL(s.distance()); box.NL();
        box.textLL("Room jobs (now / target / max): "+s.jobs()); box.NL();
        box.textLL("Beds (used / total): "+s.beds()); box.NL();
        box.add(s.shortage() ? box.text().errorify().add(s.bedInfo()) : box.text().add(s.bedInfo())); box.NL();
        box.textSL("Vacancies: "+t.vacancies()+" | Odd-job tiles: "+t.queuedTasks()); box.NL();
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
        box.textLL("Permanent room jobs"); box.NL();
        row(box, "Requested jobs", t.requested);
        row(box, "Maximum jobs", t.maximum);
        row(box, "Job vacancies", t.vacancies());
        box.sep();
        row(box, "Housing capacity", t.beds);
        row(box, "Occupied beds", t.residents);
        row(box, "Vacant beds", t.vacantBeds());
        if (t.deficit() > 0) row(box, "Additional beds needed", t.deficit());
        else row(box, "Beds above requested jobs", t.surplus());
        box.sep();
        box.textLL("Odd jobs (tile orders, not workers)"); box.NL();
        row(box, "Queued task tiles", t.queuedTasks());
        row(box, "  In unfinished rooms", t.constructionTasks);
        row(box, "  Other tile orders", t.otherTasks);
        row(box, "Dormant harvest markers", t.dormantHarvestTasks);
        row(box, "Unfinished rooms", t.unfinished);
        if (!t.species.isEmpty()) {
            box.sep(); box.textLL("Species: workers / residents"); box.NL();
            for (var entry : t.species.entrySet()) {
                box.textLL(entry.getKey()); box.tab(6);
                box.add(box.text().add(entry.getValue()[0]).add(" / ").add(entry.getValue()[1])); box.NL();
            }
        }
    }
}

