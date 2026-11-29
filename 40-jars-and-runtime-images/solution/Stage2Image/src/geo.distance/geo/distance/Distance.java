package geo.distance;

public final class Distance {
    private Distance() {
    }

    /** Distance in whole kilometres between two points given in kilometres on a flat map. */
    public static int km(int x1, int y1, int x2, int y2) {
        return (int) Math.round(Math.hypot(x2 - x1, y2 - y1));
    }
}
