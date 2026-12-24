package geopair.util;
import geopair.model.Point;
import java.util.Objects;

public final class Distance {

    private Distance() {

    }
    public static long squared(Point a, Point b) {
        Objects.requireNonNull(a, "First point must not be null");
        Objects.requireNonNull(b, "Second point must not be null");

        long dx = (long) a.x() - b.x();
        long dy = (long) a.y() - b.y();

        return Math.addExact(Math.multiplyExact(dx, dx), Math.multiplyExact(dy, dy));
    }
}
