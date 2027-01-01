package sedgeworks.district;
import settlement.main.SETT;
import settlement.entity.ENTITY;
import settlement.entity.humanoid.Humanoid;
import settlement.stats.STATS;
import settlement.room.main.Room;
import settlement.room.main.RoomInstance;
import settlement.room.main.RoomBlueprintIns;
import settlement.room.service.module.ROOM_SERVICER;
import settlement.room.service.module.RoomService.ROOM_SERVICE_HASER;
import settlement.room.service.module.ROOM_SPECTATOR.ROOM_SPECTATOR_HASER;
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
        var samples = new java.util.HashMap<Integer, ComparableRooms>();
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
                if (species) project(result, room, x, y, samples);
                continue;
            }
            if (species && room instanceof RoomInstance serviceRoom && serviceRoom instanceof ROOM_SERVICER servicer
                && serviceRoom.blueprintI() instanceof ROOM_SERVICE_HASER) {
                var service = servicer.service();
                if (service != null) {
                    // Spectator services have special scheduling; vanilla excludes their peak from mini tooltips.
                    boolean peak = !(serviceRoom.blueprintI() instanceof ROOM_SPECTATOR_HASER);
                    result.service(String.valueOf(serviceRoom.blueprintI().index()),
                        String.valueOf(serviceRoom.blueprintI().info.names), service.total(), service.available(),
                        service.reserved(), peak?service.loadDaily():Double.NaN, peak?service.loadSeason():Double.NaN);
                }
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

    private record ComparableRooms(long area, long target, int count) {
        static ComparableRooms from(RoomBlueprintIns<?> blue) {
            long area = 0, target = 0;
            int count = 0;
            for (RoomInstance completed : blue.all()) {
                if (!completed.active() || completed.area() <= 0) continue;
                area += completed.area();
                target += completed.employees().needed();
                count++;
            }
            return new ComparableRooms(area, target, count);
        }
    }
    private static void project(Totals t, Room room, int x, int y,
                                java.util.Map<Integer, ComparableRooms> cache) {
        try {
            var furnisher = room.constructor();
            if (furnisher == null || furnisher.blue() == null) {
                t.plan("unknown", "Unidentified plan", null, null, 0);
                return;
            }
            var blue = furnisher.blue();
            String key = blue.info.name.toString()+":"+blue.getClass().getName();
            String name = blue.info.names.toString();
            if (blue == SETT.ROOMS().HOME) {
                t.plan(key,name,0,plannedHomeBeds(room),0);
            } else if (blue instanceof RoomBlueprintIns<?> workplace && workplace.employment() != null) {
                ComparableRooms sample = cache.computeIfAbsent(workplace.index(), k -> ComparableRooms.from(workplace));
                Integer jobs = Totals.estimateTarget(room.area(x,y), sample.area(), sample.target(), sample.count());
                t.plan(key,name,jobs,0,sample.count());
            } else {
                // Non-workplace rooms are not regular housing.
                t.plan(key,name,0,0,0);
            }
        } catch (RuntimeException | LinkageError ex) {
            t.plan("unknown", "Unidentified plan", null, null, 0);
            InspectorScript.logFailure(ex);
        }
    }
    private static Integer plannedHomeBeds(Room room) {
        // V71 regular construction explicitly starts at upgrade zero. The native
        // housing capacity table indexes layout group (apartment, house, longhouse).
        // A plan must contain exactly one identifiable home furnishing master.
        if (!(room instanceof AREA area)) return null;
        int masters = 0, capacity = 0;
        for (var tile : area.body()) {
            if (!area.is(tile) || !SETT.ROOMS().fData.isMaster.is(tile)) continue;
            var item = SETT.ROOMS().fData.item.get(tile);
            if (item == null) continue;
            masters++;
            capacity = switch (item.group.index()) { case 0 -> 3; case 1 -> 5; case 2 -> 10; default -> -1; };
        }
        return masters == 1 && capacity > 0 ? capacity : null;
    }
}