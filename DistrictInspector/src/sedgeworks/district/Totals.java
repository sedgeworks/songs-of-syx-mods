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

