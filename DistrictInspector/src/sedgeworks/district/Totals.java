package sedgeworks.district;
import java.util.HashSet;
import java.util.TreeMap;
import java.util.Map;
final class Totals {
    private final HashSet<Integer> seen = new HashSet<>();
    int employed, requested, maximum, beds, residents, unfinished, workplaces, homes, openJobs;
    // Work orders are tile markers, not employee positions.
    int constructionTasks, otherTasks, dormantHarvestTasks;
    void oddJobTile(boolean queued, boolean inUnfinishedRoom, boolean dormantHarvest) {
        if (queued) {
            if (inUnfinishedRoom) constructionTasks++;
            else otherTasks++;
        } else if (dormantHarvest) dormantHarvestTasks++;
    }
    int queuedTasks() { return constructionTasks + otherTasks; }
    static final class Industry {
        final String name;
        int rooms, employed, requested, maximum, vacancies;
        Industry(String name) { this.name = name; }
    }
    private final Map<String, Industry> industries = new TreeMap<>();
    void industry(String key, String name, int actual, int wanted, int capacity) {
        Industry i = industries.computeIfAbsent(key, k -> new Industry(name));
        i.rooms++; i.employed += actual; i.requested += wanted; i.maximum += capacity;
        i.vacancies += Math.max(0, wanted-actual);
        work(actual, wanted, capacity);
    }
    java.util.List<Industry> industries() {
        var list = new java.util.ArrayList<>(industries.values());
        list.sort(java.util.Comparator.comparingInt((Industry i) -> i.vacancies).reversed()
            .thenComparing(java.util.Comparator.comparingInt((Industry i) -> i.requested).reversed())
            .thenComparing(i -> i.name));
        return list;
    }
    static final class Planned {
        final String name;
        int rooms, jobs, beds, jobUnknown, bedUnknown, samples;
        Planned(String name) { this.name = name; }
    }
    final Map<String, Planned> planned = new TreeMap<>();
    int plannedJobs, plannedBeds, unknownJobRooms, unknownBedRooms;
    void plan(String key, String name, Integer jobs, Integer capacity, int samples) {
        Planned p = planned.computeIfAbsent(key, k -> new Planned(name));
        p.rooms++; p.samples = Math.max(p.samples, samples);
        if (jobs == null) { unknownJobRooms++; p.jobUnknown++; }
        else { plannedJobs += jobs; p.jobs += jobs; }
        if (capacity == null) { unknownBedRooms++; p.bedUnknown++; }
        else { plannedBeds += capacity; p.beds += capacity; }
    }
    static Integer estimateTarget(int area, long sampleArea, long sampleTarget, int samples) {
        if (area <= 0 || sampleArea <= 0 || samples <= 0) return null;
        return (int)Math.min(Integer.MAX_VALUE, Math.round((double)area*sampleTarget/sampleArea));
    }
    int projectedTarget() { return requested + plannedJobs; }
    int projectedBeds() { return beds + plannedBeds; }
    boolean projectionComplete() { return unknownJobRooms == 0 && unknownBedRooms == 0; }
    int projectedBalance() { return projectedBeds()-projectedTarget(); }
    static final class Service {
        final String name;
        int facilities, slots, available, reserved, needsWork, fullNow, dailyFull, seasonalFull, peakSamples, invalid;
        double dailyPeak, seasonalPeak;
        Service(String name) { this.name = name; }
    }
    private final Map<String, Service> services = new TreeMap<>();
    void service(String key, String name, int total, int available, int reserved, double daily, double season) {
        Service s = services.computeIfAbsent(key,k -> new Service(name));
        s.facilities++;
        // Match native service counters; exclude inconsistent snapshots instead of inventing slots.
        if (total < 0 || available < 0 || reserved < 0 || (long)available+reserved > total) {
            s.invalid++;
            return;
        }
        s.slots += total; s.available += available; s.reserved += reserved;
        s.needsWork += total-available-reserved;
        if (total > 0 && available == 0) s.fullNow++;
        if (total > 0 && Double.isFinite(daily) && Double.isFinite(season)
            && daily>=0 && daily<=1 && season>=0 && season<=1) {
            s.peakSamples++;
            s.dailyPeak = Math.max(s.dailyPeak,daily);
            s.seasonalPeak = Math.max(s.seasonalPeak,season);
            if (daily >= 1) s.dailyFull++;
            if (season >= 1) s.seasonalFull++;
        }
    }
    java.util.List<Service> services() {
        var list = new java.util.ArrayList<>(services.values());
        list.sort(java.util.Comparator.comparingInt((Service s) -> s.dailyFull).reversed()
            .thenComparing(java.util.Comparator.comparingInt((Service s) -> s.fullNow).reversed())
            .thenComparing(java.util.Comparator.comparingDouble((Service s) -> s.dailyPeak).reversed())
            .thenComparing(s -> s.name));
        return list;
    }
    final Map<String, int[]> species = new TreeMap<>();
    boolean includes(int id) { return seen.contains(id); }
    void species(String name, boolean employee) { species.computeIfAbsent(name, k -> new int[2])[employee ? 0 : 1]++; }
    boolean visit(int id) { return seen.add(id); }
    void work(int actual, int wanted, int capacity) {
        workplaces++;
        employed += actual; requested += wanted; maximum += capacity;
        openJobs += Math.max(0, wanted-actual);
    }
    void home(int capacity, int occupied) {
        homes++; beds += capacity; residents += occupied;
    }
    int vacancies() { return openJobs; }
    int vacantBeds() { return Math.max(0, beds-residents); }
    int deficit() { return Math.max(0, requested-beds); }
    int surplus() { return Math.max(0, beds-requested); }
}

