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

