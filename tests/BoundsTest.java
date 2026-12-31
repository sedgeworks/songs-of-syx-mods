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
        DistrictBounds point=DistrictBounds.fromEndpoints(7,9,7,9);
        if(point.width()!=1||point.height()!=1||point.tileArea()!=1||
            point.horizontalDelta()!=0||point.verticalDelta()!=0||point.straightLine()!=0)
            throw new AssertionError("single tile measurement");
        DistrictBounds diag=DistrictBounds.fromEndpoints(2,3,5,7);
        if(diag.width()!=4||diag.height()!=5||diag.tileArea()!=20||
            diag.horizontalDelta()!=3||diag.verticalDelta()!=4||diag.straightLine()!=5)
            throw new AssertionError("3-4-5 measurement");
        if(!diag.equals(DistrictBounds.fromEndpoints(5,7,2,3))||!diag.equals(DistrictBounds.fromEndpoints(5,3,2,7)))
            throw new AssertionError("reverse drag");
        DistrictBounds horizontal=DistrictBounds.fromEndpoints(9,12,3,12);
        if(horizontal.width()!=7||horizontal.height()!=1||horizontal.tileArea()!=7||horizontal.straightLine()!=6)
            throw new AssertionError("horizontal measurement");
        DistrictBounds vertical=DistrictBounds.fromEndpoints(9,12,9,3);
        if(vertical.width()!=1||vertical.height()!=10||vertical.tileArea()!=10||vertical.straightLine()!=9)
            throw new AssertionError("vertical measurement");
        System.out.println("District Inspector persistent rectangle and measurement tests passed.");
    }
}

