package geopair.util;

import geopair.model.Point;

import java.util.Objects;

public final class Distance {

    private Distance() {

    }

    public static long squared(Point a, Point b) {
        Objects.requireNonNull(a, "Điểm thứ nhất không được null");
        Objects.requireNonNull(b, "Điểm thứ hai không được null");

        long dx = (long) a.x() - b.x();
        long dy = (long) a.y() - b.y();

        return Math.addExact(
                Math.multiplyExact(dx, dx),
                Math.multiplyExact(dy, dy)
        );
    }
}
