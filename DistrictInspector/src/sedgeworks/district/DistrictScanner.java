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
import snake2d.util.datatypes.COORDINATE;

final class DistrictScanner {
    static Totals scan(AREA selection) { return scan(selection, false); }
    static Totals scan(AREA selection, boolean species) {
        Totals result = new Totals();
        for (COORDINATE tile : selection.body()) {
            if (!SETT.IN_BOUNDS(tile.x(), tile.y()) || !selection.is(tile)) continue;
            // Read the marker predicate only: getter.get can delete stale game jobs.
            // Count selected tiles independently of whole-room deduplication.
            int x = tile.x(), y = tile.y();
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
                result.work(employees.employed(), employees.needed(), employees.max());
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

