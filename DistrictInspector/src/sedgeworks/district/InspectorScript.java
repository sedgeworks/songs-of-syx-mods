package sedgeworks.district;
import script.SCRIPT;
import snake2d.LOG;
import snake2d.util.file.FileGetter;
import snake2d.util.file.FilePutter;
public final class InspectorScript implements SCRIPT {
    private static boolean logged;
    static void logFailure(Throwable ex) {
        if (!logged) { logged = true; LOG.err("[District Inspector] "+ex); }
    }
    @Override public CharSequence name() { return "District Inspector"; }
    @Override public CharSequence desc() { return "Read-only jobs and housing inspection."; }
    @Override public boolean isSelectable() { return false; }
    @Override public boolean forceInit() { return true; }
    @Override public SCRIPT_INSTANCE createInstance() {
        logged = false;
        return new SCRIPT_INSTANCE() {
            @Override public void update(double ds) {}
            @Override public void save(FilePutter file) {}
            @Override public void load(FileGetter file) {}
        };
    }
}

