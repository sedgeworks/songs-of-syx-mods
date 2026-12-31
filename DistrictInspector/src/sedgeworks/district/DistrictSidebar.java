package sedgeworks.district;

import init.sprite.UI.UI;
import snake2d.SPRITE_RENDERER;
import snake2d.util.gui.GuiSection;
import snake2d.util.gui.Hoverable.HOVERABLE;
import snake2d.util.gui.renderable.RENDEROBJ;
import util.gui.misc.GButt;
import util.gui.misc.GStat;
import util.gui.misc.GText;
import util.gui.table.GScrollRows;
import view.interrupter.ISidePanel;

/** Native settlement side panel. Snapshot data is immutable after release/refresh. */
final class DistrictSidebar extends ISidePanel {
    private static final int WIDTH = 400;
    private static final int ROW = 25;
    private final java.util.List<RENDEROBJ> rows = new java.util.ArrayList<>();

    DistrictSidebar(Totals t, DistrictBounds b, Runnable refresh, Runnable clear) {
        titleSet("District Inspector");
        GuiSection actions = new GuiSection();
        actions.add(new GButt.ButtPanel("Refresh") {
            @Override protected void clickA() { refresh.run(); }
        }.setDim(110,30),0,0);
        actions.add(new GButt.ButtPanel("Clear") {
            @Override protected void clickA() { clear.run(); }
        }.setDim(100,30),114,0);
        actions.add(cell("Selection snapshot",170,false,false),225,4);
        section.add(actions,0,0);

        heading("Workforce");
        pair("Employed / staffing target", t.employed+" / "+t.requested, false);
        pair("Open permanent positions", Integer.toString(t.vacancies()),t.vacancies()>0);
        pair("Housing capacity / occupied", t.beds+" / "+t.residents,false);
        pair(t.deficit()>0?"Additional beds needed":"Beds above staffing target",
            Integer.toString(t.deficit()>0?t.deficit():t.surplus()),t.deficit()>0);
        heading("Industry / room type");
        table("Type", "Now", "Target", "Open", "Max", false);
        for (Totals.Industry industry : t.industries()) {
            table(industry.name+" ("+industry.rooms+")", String.valueOf(industry.employed),
                String.valueOf(industry.requested), String.valueOf(industry.vacancies),
                String.valueOf(industry.maximum),industry.vacancies>0);
        }
        if (t.industries().isEmpty()) pair("No completed workplaces","",false);
        heading("Housing");
        pair("Housing capacity",String.valueOf(t.beds),false);
        pair("Occupied / vacant beds",t.residents+" / "+t.vacantBeds(),false);
        heading("Species");
        for (var entry : t.species.entrySet()) {
            pair(entry.getKey()+" (workers / residents)",entry.getValue()[0]+" / "+entry.getValue()[1],false);
        }
        if (t.species.isEmpty()) pair("No workers or residents","",false);
        heading("Odd jobs (tile orders, not workers)");
        pair("Queued task tiles",String.valueOf(t.queuedTasks()),false);
        pair("In unfinished rooms",String.valueOf(t.constructionTasks),false);
        pair("Other tile orders",String.valueOf(t.otherTasks),false);
        pair("Dormant harvest markers",String.valueOf(t.dormantHarvestTasks),false);
        pair("Unfinished rooms",String.valueOf(t.unfinished),false);
        heading("Measurement");
        pair("Dimensions",b.width()+" x "+b.height(),false);
        pair("Selected tile area",String.valueOf(b.tileArea()),false);
        pair("Horizontal / vertical distance",b.horizontalDelta()+" / "+b.verticalDelta(),false);
        pair("Straight-line distance (tiles)",b.straightLineText(),false);
        var scroll = new GScrollRows(rows, Math.max(ROW*2,HEIGHT-60),WIDTH+20);
        section.add(scroll.view(),0,40);
        scroll.init();
    }

    private void heading(String title) {
        GuiSection row = new GuiSection();
        row.add(cell(title,WIDTH,true,false),0,0);
        rows.add(row);
    }
    private void pair(String label,String value,boolean warn) {
        GuiSection row = new GuiSection();
        row.add(cell(label,280,false,false),0,0);
        row.add(cell(value,120,false,warn),280,0);
        rows.add(row);
    }
    private void table(String name,String now,String target,String open,String max,boolean warn) {
        GuiSection row = new GuiSection();
        row.add(cell(name,176,false,false),0,0);
        row.add(cell(now,52,false,false),176,0);
        row.add(cell(target,60,false,false),228,0);
        row.add(cell(open,56,false,warn),288,0);
        row.add(cell(max,56,false,false),344,0);
        row.hoverInfoSet(name+" | Now: "+now+" | Target: "+target+" | Open: "+open+" | Theoretical max: "+max);
        rows.add(row);
    }
    private static HOVERABLE cell(String value,int width,boolean header,boolean warn) {
        GText text = new GText(UI.FONT().S,128);
        text.setMaxWidth(width-4);
        text.setMultipleLines(false);
        GStat stat = new GStat(text) {
            @Override public void update(GText t) {
                if (header) t.lablify();
                else if (warn) t.errorify();
                else t.normalify();
                t.add(value);
            }
        };
        stat.adjust();
        return new HOVERABLE.HoverableAbs(width,ROW) {
            @Override protected void render(SPRITE_RENDERER r,float ds,boolean hovered) {
                stat.render(r,body.x1(),body.x2(),body.y1(),body.y2());
            }
        };
    }
}