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

        heading("Current district");
        pair("Employed / staffing target", t.employed+" / "+t.requested, false);
        pair("Open permanent positions", Integer.toString(t.vacancies()),t.vacancies()>0);
        pair("Housing capacity / occupied", t.beds+" / "+t.residents,false);
        pair(t.deficit()>0?"Additional beds needed":"Beds above staffing target",
            Integer.toString(t.deficit()>0?t.deficit():t.surplus()),t.deficit()>0);
        heading("Industry / room type");
        table("Type", "Now", "Target", "Open", "Max capacity", false);
        for (Totals.Industry industry : t.industries()) {
            table(industry.name+" ("+industry.rooms+")", String.valueOf(industry.employed),
                String.valueOf(industry.requested), String.valueOf(industry.vacancies),
                String.valueOf(industry.maximum),industry.vacancies>0);
        }
        if (t.industries().isEmpty()) pair("No completed workplaces","",false);
        heading("Service bottlenecks (unavailable)");
        serviceRow("Service","Free / slots","Day / season","100% day",false,
            "Worst unavailable-slot peak by service type. 100% day = facilities with no free slots at peak today or yesterday. Not denied visits.");
        for (Totals.Service s : t.services()) {
            String daily = s.peakSamples==0?"--":percent(s.dailyPeak);
            String season = s.peakSamples==0?"--":percent(s.seasonalPeak);
            String counts = s.available+" / "+s.slots+(s.invalid>0?"*":"");
            String full = s.peakSamples==0?"--":s.dailyFull+"/"+s.peakSamples;
            serviceRow(s.name+" ("+s.facilities+")",counts,daily+" / "+season,full,s.dailyFull>0||s.fullNow>0,
                s.name+" | Facilities: "+s.facilities+" | Free: "+s.available+" | Reserved: "+s.reserved
                +" | Unavailable / needs work: "+s.needsWork+" | Native slots: "+s.slots
                +" | No free slots now: "+s.fullNow+" | 100% daily: "+s.dailyFull+" | 100% seasonal: "+s.seasonalFull
                +" | Peak-reporting facilities: "+s.peakSamples+" | Invalid counts skipped: "+s.invalid
                +". Unavailable includes unstocked or otherwise unready slots. Peaks are worst selected facility, not simultaneous district usage. Denied attempts are not tracked.");
        }
        if (t.services().isEmpty()) pair("No completed service facilities","",false);
        heading("Projected district (after completion)");
        pair("Unfinished rooms",String.valueOf(t.unfinished),false);
        pair("New estimated staff",estimate(t.plannedJobs,t.unknownJobRooms),false);
        pair("New planned beds",known(t.plannedBeds,t.unknownBedRooms),false);
        pair("Future staffing target",estimate(t.projectedTarget(),t.unknownJobRooms),false);
        pair("Future housing capacity",known(t.projectedBeds(),t.unknownBedRooms),false);
        if (!t.projectionComplete()) pair("Unknown job / bed plans",t.unknownJobRooms+" / "+t.unknownBedRooms,true);
        if (t.projectionComplete()) pair(t.projectedBalance()<0?"Estimated beds needed":"Estimated bed surplus",
            "~"+Math.abs(t.projectedBalance()),t.projectedBalance()<0);
        else pair("Estimated bed gap","Unknown",true);
        for (var p : t.planned.values()) {
            GuiSection row = new GuiSection();
            row.add(cell(p.name+" ("+p.rooms+")",180,false,false),0,0);
            row.add(cell("Jobs "+estimate(p.jobs,p.jobUnknown),110,false,false),180,0);
            row.add(cell("Beds "+known(p.beds,p.bedUnknown),110,false,false),290,0);
            row.hoverInfoSet(p.name+" | Planned rooms: "+p.rooms+" | Staffing estimate from "+p.samples+" active same-type rooms (target per tile); unknown if no comparable room. Planned beds use base layout.");
            rows.add(row);
        }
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

    private static String percent(double value) { return Math.round(value*100)+"%"; }
    private void serviceRow(String name,String free,String peak,String full,boolean warn,String tooltip) {
        GuiSection row = new GuiSection();
        row.add(cell(name,155,false,false),0,0);
        row.add(cell(free,88,false,false),155,0);
        row.add(cell(peak,105,false,warn),243,0);
        row.add(cell(full,52,false,warn),348,0);
        row.hoverInfoSet(tooltip);
        rows.add(row);
    }
    private static String estimate(int known, int unknown) {
        return unknown>0 && known==0 ? "Unknown" : "~"+known+(unknown>0?" + ?":"");
    }
    private static String known(int known, int unknown) {
        return unknown>0 && known==0 ? "Unknown" : known+(unknown>0?" + ?":"");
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
        row.add(cell(name,220,false,false),0,0);
        row.add(cell(now,60,false,false),220,0);
        row.add(cell(target,60,false,false),280,0);
        row.add(cell(open,60,false,warn),340,0);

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