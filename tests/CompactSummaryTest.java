package sedgeworks.district;
public final class CompactSummaryTest {
    static void check(boolean ok, String msg) { if(!ok) throw new AssertionError(msg); }
    public static void main(String[] args) {
        Totals t=new Totals(); t.work(112,140,162); t.home(120,104); t.unfinished=6;
        CompactSummary s=CompactSummary.of(t,DistrictBounds.fromEndpoints(1,1,4,5));
        check(s.jobs().equals("112 / 140 / 162"),s.jobs());
        check(s.jobInfo().equals("Open 28 | unfinished 6"),s.jobInfo());
        check(s.beds().equals("104 / 120 | free 16"),s.beds());
        check(s.bedInfo().equals("Beds needed: 20")&&s.shortage(),s.bedInfo());
        check(s.dimensions().equals("4 x 5 = 20"),s.dimensions());
        check(s.distance().equals("dx 3 | dy 4 | line 5.00"),s.distance());
        t.home(30,0);
        s=CompactSummary.of(t,DistrictBounds.fromEndpoints(4,5,1,1));
        check(s.bedInfo().equals("Surplus beds: 10")&&!s.shortage(),s.bedInfo());
        check(CompactSummary.of(null,null).dimensions().equals("Drag to inspect"),"empty");
        for(int width : new int[]{640,800,1024,1280,1920,2560,3840}) {
            var l=CompactSummary.layout(width);
            check(l.total()<=width-64&&l.total()<=780,"overflow "+width);
            check(l.jobs()>0&&l.beds()>0&&l.measurement()>0&&l.actions()>0,"invalid width");
            check(l.bedsX()>l.jobs()&&l.measurementX()>l.bedsX()+l.beds(),"column overlap");
            check(l.actionsX()+l.actions()==l.total(),"action position");
        }
        System.out.println("District Inspector compact summary and layout tests passed.");
    }
}

