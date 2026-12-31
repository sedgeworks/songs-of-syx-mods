package sedgeworks.district;
import settlement.main.SETT;
import settlement.entity.ENTITY;
import settlement.entity.humanoid.Humanoid;
import settlement.stats.STATS;
import settlement.room.main.Room;
import settlement.room.main.RoomInstance;
import settlement.room.home.house.HomeInstance;
import settlement.room.main.employment.RoomEmploymentIns;
import snake2d.util.datatypes.AREA;

final class DistrictScanner {
    static Totals scan(AREA selection) { return scan(selection, false); }
    static Totals scan(AREA selection, boolean species) {
        var b = selection.body();
        return scan(new DistrictBounds(b.x1(), b.y1(), b.x2(), b.y2()), selection, species);
    }
    static Totals scan(DistrictBounds bounds, boolean species) {
        return scan(bounds, null, species);
    }
    private static Totals scan(DistrictBounds bounds, AREA selection, boolean species) {
        Totals result = new Totals();
        for (int y=bounds.y1(); y<bounds.y2(); y++) for (int x=bounds.x1(); x<bounds.x2(); x++) {
            if (!SETT.IN_BOUNDS(x,y) || (selection != null && !selection.is(x,y))) continue;
            // Read the marker predicate only: getter.get can delete stale game jobs.
            // Count selected tiles independently of whole-room deduplication.
            boolean unfinished = SETT.ROOMS().construction.isser.is(x, y);
            boolean queued = SETT.JOBS().getter.is(x, y);
            boolean dormantHarvest = !queued && SETT.TERRAIN().GROWABLES.get(0).job.is(x,y);
            result.oddJobTile(queued, unfinished, dormantHarvest);
            Room room = SETT.ROOMS().map.get(x, y);
            if (room == null || !result.visit(room.index())) continue;
            if (unfinished) {
                result.unfinished++;
                continue;
            }
            if (room instanceof HomeInstance home) {
                result.home(home.occupantsMax(), home.occupants());
                if (species) for (int i=0; i<home.occupants(); i++) {
                    Humanoid h = home.occupant(i);
                    if (h != null) result.species(String.valueOf(h.race().info.name), false);
                }
            }
            if (room instanceof RoomInstance workplace && workplace.blueprintI().employment() != null) {
                RoomEmploymentIns employees = workplace.employees();
                if (species) result.industry(String.valueOf(workplace.blueprintI().index()), String.valueOf(workplace.blueprintI().info.names), employees.employed(), employees.needed(), employees.max());
                else result.work(employees.employed(), employees.needed(), employees.max());
            }
        }
        if (species) for (ENTITY entity : SETT.ENTITIES().getAllEnts()) {
            if (!(entity instanceof Humanoid h)) continue;
            RoomInstance job = STATS.WORK().EMPLOYED.get(h);
            if (job != null && job.blueprintI().employment() != null && result.includes(job.index())) {
                result.species(String.valueOf(h.race().info.name), true);
            }
        }
        return result;
    }
}

