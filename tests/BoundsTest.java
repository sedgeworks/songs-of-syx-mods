package sedgeworks.district;
import java.util.HashSet;
import java.util.Set;
public final class BoundsTest {
    private static Set<String> outline(DistrictBounds b,int x1,int y1,int x2,int y2) {
        Set<String> s=new HashSet<>();
        b.visibleBorder(x1,y1,x2,y2,(x,y)->{
            if (!b.contains(x,y)) throw new AssertionError("outside bounds");
            if (!s.add(x+","+y)) throw new AssertionError("duplicate");
        });
        return s;
    }
    private static void count(Set<String> actual,int n) {
        if(actual.size()!=n) throw new AssertionError(actual + " not " + n);
    }
    public static void main(String[] args) {
        DistrictBounds b=new DistrictBounds(3,4,6,8);
        count(outline(b,0,0,20,20),10);
        count(outline(b,4,5,5,7),0); // interior only
        count(outline(b,4,4,6,6),3); // visible top and right edges
        count(outline(b,20,20,30,30),0);
        count(outline(new DistrictBounds(2,2,3,3),0,0,9,9),1);
        count(outline(new DistrictBounds(2,2,3,7),0,0,9,9),5);
        count(outline(new DistrictBounds(2,2,7,3),0,0,9,9),5);
        count(outline(new DistrictBounds(2,2,2,7),0,0,9,9),0);
        if(b.contains(6,7)||b.contains(5,8)||!b.contains(5,7)) throw new AssertionError("exclusive edge");
        System.out.println("District Inspector persistent rectangle tests passed.");
    }
}

