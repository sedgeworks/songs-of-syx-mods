package sedgeworks.district;

/** Compact live-drag readout: pure formatting with no game dependencies. */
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

}
