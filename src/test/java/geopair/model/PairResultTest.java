package geopair.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PairResultTest {

    @Test
    void shouldCreateValidPairResult() {
        Point a = new Point(0, 2, 3);
        Point b = new Point(1, 5, 7);

        PairResult result = new PairResult(a, b, 25);

        assertEquals(a, result.first());
        assertEquals(b, result.second());
        assertEquals(25L, result.squaredDistance());
    }

    @Test
    void shouldRejectSamePointId() {
        Point a = new Point(0, 2, 3);
        Point b = new Point(0, 5, 7);

        assertThrows(IllegalArgumentException.class,
                () -> new PairResult(a, b, 25));
    }

    @Test
    void shouldRejectNullPoint() {
        Point a = new Point(0, 2, 3);

        assertThrows(NullPointerException.class,
                () -> new PairResult(a, null, 25));
    }

    @Test
    void shouldRejectNegativeSquaredDistance() {
        Point a = new Point(0, 2, 3);
        Point b = new Point(1, 5, 7);

        assertThrows(IllegalArgumentException.class,
                () -> new PairResult(a, b, -1));
    }
}
