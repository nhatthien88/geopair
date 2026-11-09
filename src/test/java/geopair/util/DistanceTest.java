package geopair.util;

import geopair.model.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DistanceTest {

    @Test
    void shouldCalculateSquaredDistance() {
        Point a = new Point(0, 2, 3);
        Point b = new Point(1, 5, 7);

        assertEquals(25L, Distance.squared(a, b));
    }

    @Test
    void shouldReturnZeroForIdenticalCoordinates() {
        Point a = new Point(0, 5, 10);
        Point b = new Point(1, 5, 10);

        assertEquals(0L, Distance.squared(a, b));
    }

    @Test
    void shouldHandleLargeCoordinatesWithoutOverflow() {
        Point a = new Point(0, 1_000_000, 1_000_000);
        Point b = new Point(1, -1_000_000, -1_000_000);

        assertEquals(8_000_000_000_000L, Distance.squared(a, b));
    }

    @Test
    void shouldBeSymmetric() {
        Point a = new Point(0, -3, 4);
        Point b = new Point(1, 6, -8);

        assertEquals(Distance.squared(a, b),
                Distance.squared(b, a));
    }
}
