package sedgeworks.district;

/** Compact selected-area readout: pure formatting and space budgeting, with no game dependencies. */
record CompactSummary(String jobs, String jobInfo, String beds, String bedInfo,
                      String dimensions, String distance, boolean shortage) {
    static CompactSummary of(Totals t, DistrictBounds b) {
        if (t == null || b == null) return new CompactSummary("-- / -- / --", "Open -- | unfinished --",
                "-- / -- | free --", "Housing gap --", "Drag to inspect", "dx -- | dy -- | line --", false);
        return new CompactSummary(
            t.employed+" / "+t.requested+" / "+t.maximum,
            "Open "+t.vacancies()+" | unfinished "+t.unfinished,
            t.residents+" / "+t.beds+" | free "+t.vacantBeds(),
            t.deficit()>0 ? "Beds needed: "+t.deficit() : "Surplus beds: "+t.surplus(),
            b.width()+" x "+b.height()+" = "+b.tileArea(),
            "dx "+b.horizontalDelta()+" | dy "+b.verticalDelta()+" | line "+b.straightLineText(),
            t.deficit()>0);
    }

    /** The game guarantees a 1280-wide virtual UI; reserve generous room for side HUDs. */
    record Layout(int jobs,int beds,int measurement,int actions,int gap) {
        int total() { return jobs+beds+measurement+actions+3*gap; }
        int bedsX() { return jobs+gap; }
        int measurementX() { return bedsX()+beds+gap; }
        int actionsX() { return measurementX()+measurement+gap; }
    }
    static Layout layout(int screenWidth) {
        // Normal width 700 on the minimum supported UI; cap at 780 on large screens.
        // The fallback remains within the screen if a mod lowers the virtual resolution.
        int w = Math.max(360,Math.min(780,screenWidth-580));
        w = Math.min(w,Math.max(1,screenWidth-64));
        int actions = Math.min(86,Math.max(42,w/8));
        int gap = Math.min(10,Math.max(3,w/70));
        int content = w-actions-3*gap;
        int jobs = Math.max(1,(content*33)/100);
        int beds = Math.max(1,(content*32)/100);
        int measurement = Math.max(1,content-jobs-beds);
        return new Layout(jobs,beds,measurement,actions,gap);
    }
}

