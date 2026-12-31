package sedgeworks.district;

/** A selection's immutable tile bounds, with exclusive right/bottom edges. */
record DistrictBounds(int x1, int y1, int x2, int y2) {
    int width() { return Math.max(0, x2-x1); }
    int height() { return Math.max(0, y2-y1); }
    boolean empty() { return width()==0 || height()==0; }
    boolean contains(int x, int y) { return x>=x1 && x<x2 && y>=y1 && y<y2; }
    @FunctionalInterface interface TileConsumer { void accept(int x, int y); }

    /** Visit each visible border tile once, even for a one-tile-wide selection. */
    void visibleBorder(int vx1, int vy1, int vx2, int vy2, TileConsumer consumer) {
        if (empty() || vx2<=vx1 || vy2<=vy1) return;
        int fromX=Math.max(x1,vx1), toX=Math.min(x2,vx2);
        if (y1>=vy1 && y1<vy2) for (int x=fromX; x<toX; x++) consumer.accept(x,y1);
        if (y2-1!=y1 && y2-1>=vy1 && y2-1<vy2)
            for (int x=fromX; x<toX; x++) consumer.accept(x,y2-1);
        int fromY=Math.max(y1+1,vy1), toY=Math.min(y2-1,vy2);
        if (x1>=vx1 && x1<vx2) for (int y=fromY; y<toY; y++) consumer.accept(x1,y);
        if (x2-1!=x1 && x2-1>=vx1 && x2-1<vx2)
            for (int y=fromY; y<toY; y++) consumer.accept(x2-1,y);
    }
}

