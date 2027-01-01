package sedgeworks.district;
public final class TotalsTest {
    static void equal(int actual, int expected) {
        if (actual != expected) throw new AssertionError(actual + " != " + expected);
    }
    public static void main(String[] args) {
        Totals t = new Totals();
        for (int tile=0; tile<20; tile++) if (t.visit(101)) t.work(8,12,15);
        for (int tile=0; tile<15; tile++) if (t.visit(102)) t.home(10,7);
        if (t.visit(103)) t.unfinished++;
        if (t.visit(103)) throw new AssertionError("duplicate unfinished");
        equal(t.workplaces,1); equal(t.homes,1); equal(t.employed,8);
        equal(t.requested,12); equal(t.maximum,15); equal(t.beds,10);
        equal(t.vacancies(),4); equal(t.vacantBeds(),3); equal(t.deficit(),2);
        equal(t.surplus(),0); equal(t.unfinished,1);
        if(t.visit(104)) t.home(5,0);
        equal(t.deficit(),0); equal(t.surplus(),3); equal(t.vacantBeds(),8);
        if(t.visit(105)) t.work(7,2,7);
        equal(t.vacancies(),4); // overstaff elsewhere cannot cancel a vacant job
        t.species("Garthimi",true); t.species("Garthimi",false); t.species("Garthimi",true);
        equal(t.species.get("Garthimi")[0],2); equal(t.species.get("Garthimi")[1],1);
        for (int i=0;i<20;i++) t.oddJobTile(true,true,false); // one room, many tile orders
        t.oddJobTile(true,false,false);
        t.oddJobTile(true,false,true); // queued marker wins over harvest flag
        t.oddJobTile(false,false,true); // dormant harvest only
        t.oddJobTile(false,true,false); // unfinished tile without current order
        equal(t.queuedTasks(),22); equal(t.constructionTasks,20); equal(t.otherTasks,2);
        equal(t.dormantHarvestTasks,1); equal(t.unfinished,1);
        equal(t.requested,14); equal(t.employed,15); equal(t.maximum,22);
        equal(t.vacancies(),4); equal(t.deficit(),0); equal(t.surplus(),1);
        Totals empty=new Totals(); equal(empty.deficit(),0); equal(empty.vacantBeds(),0);
        Totals grouped = new Totals();
        grouped.industry("warehouse", "Warehouse", 12, 14, 200);
        grouped.industry("warehouse", "Warehouse", 4, 2, 40);
        grouped.industry("fishery", "Fishery", 4, 10, 14);
        equal(grouped.industries().size(),2); equal(grouped.industries().get(0).vacancies,6);
        var warehouse = grouped.industries().get(1);
        equal(warehouse.rooms,2); equal(warehouse.employed,16); equal(warehouse.requested,16);
        equal(warehouse.maximum,240); equal(warehouse.vacancies,2);
        equal(grouped.employed,20); equal(grouped.requested,26); equal(grouped.vacancies(),8);
        equal(Totals.estimateTarget(50,100,20,2),10);
        if (Totals.estimateTarget(50,0,0,0)!=null) throw new AssertionError("No comparables must be unknown");
        grouped.home(20,12);
        grouped.plan("fishery","Fishery",10,0,2);
        grouped.plan("home","Home",0,5,0);
        equal(grouped.projectedTarget(),36); equal(grouped.projectedBeds(),25);
        equal(grouped.projectedBalance(),-11);
        if (!grouped.projectionComplete()) throw new AssertionError("Complete projection expected");
        grouped.plan("new","New",null,0,0);
        grouped.plan("unknown home","Home",0,null,0);
        if (grouped.projectionComplete()) throw new AssertionError("Unknown projections must stay unknown");
        equal(grouped.unknownJobRooms,1); equal(grouped.unknownBedRooms,1);
        equal(grouped.requested,26); equal(grouped.beds,20); equal(grouped.deficit(),6);
        grouped.service("market","Market",20,0,15,1,.9);
        grouped.service("market","Market",30,10,10,.5,1);
        grouped.service("market","Market",10,9,5,1,1); // invalid counters
        grouped.service("well","Well",4,4,0,0,0);
        grouped.service("spectator","Spectator",10,0,10,Double.NaN,Double.NaN);
        var market=grouped.services().get(0);
        equal(market.facilities,3); equal(market.slots,50); equal(market.available,10);
        equal(market.reserved,25); equal(market.needsWork,15); equal(market.invalid,1);
        equal(market.fullNow,1); equal(market.dailyFull,1); equal(market.seasonalFull,1);
        equal(market.peakSamples,2);
        if (market.dailyPeak!=1 || market.seasonalPeak!=1) throw new AssertionError("Peak is max, not average");
        equal(grouped.services().get(1).peakSamples,0);
        equal(grouped.requested,26); equal(grouped.beds,20);
        System.out.println("District Inspector aggregation tests passed.");
    }
}

