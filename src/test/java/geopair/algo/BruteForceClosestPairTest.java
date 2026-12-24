package geopair.algo;

import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.Distance;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BruteForceClosestPairTest {

    private final ClosestPairAlgorithm algorithm =
            new BruteForceClosestPair();

    @Test
    void shouldFindClosestPairAndCountAllPairs() {
        Point a = new Point(0, 0, 0);
        Point b = new Point(1, 3, 4);
        Point c = new Point(2, 4, 4);
        Point d = new Point(3, 20, 20);

        Point[] points = {a, b, c, d};
        Point[] original = points.clone();
        OperationCounter counter = new OperationCounter();

        PairResult result = algorithm.solve(points, counter);

        assertTrue(isPair(result, b, c));
        assertEquals(1L, result.squaredDistance());

        assertEquals(6L, counter.getDistanceEvaluations());
        assertEquals(0L, counter.getSortComparisons());
        assertArrayEquals(original, points);
    }

    @Test
    void shouldHandleExactlyTwoPoints() {
        Point a = new Point(0, 2, 3);
        Point b = new Point(1, 5, 7);
        OperationCounter counter = new OperationCounter();

        PairResult result = algorithm.solve(
                new Point[]{a, b}, counter
        );

        assertTrue(isPair(result, a, b));
        assertEquals(25L, result.squaredDistance());
        assertEquals(1L, counter.getDistanceEvaluations());
        assertEquals(0L, counter.getSortComparisons());
    }

    @Test
    void shouldHandleDistinctPointsWithIdenticalCoordinates() {
        Point a = new Point(0, 5, 10);
        Point b = new Point(1, 5, 10);
        Point c = new Point(2, 20, 30);
        OperationCounter counter = new OperationCounter();

        PairResult result = algorithm.solve(
                new Point[]{a, b, c}, counter
        );

        assertTrue(isPair(result, a, b));
        assertEquals(0L, result.squaredDistance());
        assertEquals(3L, counter.getDistanceEvaluations());
    }

    @Test
    void shouldReturnAnyClosestPairWhenDistancesAreTied() {
        Point a = new Point(0, 0, 0);
        Point b = new Point(1, 1, 0);
        Point c = new Point(2, 2, 0);

        PairResult result = algorithm.solve(
                new Point[]{a, b, c},
                new OperationCounter()
        );

        assertEquals(1L, result.squaredDistance());
        assertTrue(
                isPair(result, a, b) || isPair(result, b, c)
        );
    }

    @Test
    void shouldHandleNegativeCoordinates() {
        Point a = new Point(0, -5, -4);
        Point b = new Point(1, -2, 0);
        Point c = new Point(2, 10, 10);

        PairResult result = algorithm.solve(
                new Point[]{a, b, c},
                new OperationCounter()
        );

        assertTrue(isPair(result, a, b));
        assertEquals(25L, result.squaredDistance());
    }

    @Test
    void shouldHandleLargeCoordinatesWithinSupportedRange() {
        Point a = new Point(
                0, -1_000_000_000, -1_000_000_000
        );
        Point b = new Point(
                1, 1_000_000_000, 1_000_000_000
        );

        PairResult result = algorithm.solve(
                new Point[]{a, b},
                new OperationCounter()
        );

        assertTrue(isPair(result, a, b));
        assertEquals(
                8_000_000_000_000_000_000L,
                result.squaredDistance()
        );
    }

    @Test
    void shouldRejectNullArray() {
        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(
                        null, new OperationCounter()
                )
        );
    }

    @Test
    void shouldRejectNullCounter() {
        Point[] points = {
                new Point(0, 0, 0),
                new Point(1, 1, 1)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(points, null)
        );
    }

    @Test
    void shouldRejectNullElement() {
        Point[] points = {
                new Point(0, 0, 0),
                null,
                new Point(1, 1, 1)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                )
        );
    }

    @Test
    void shouldRejectEmptyArray() {
        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(
                        new Point[0], new OperationCounter()
                )
        );
    }

    @Test
    void shouldRejectSinglePoint() {
        Point[] points = {
                new Point(0, 2, 3)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                )
        );
    }

    @Test
    void shouldAccumulateCountsWithoutResettingCounter() {
        Point[] points = {
                new Point(0, 0, 0),
                new Point(1, 3, 4),
                new Point(2, 4, 4)
        };
        OperationCounter counter = new OperationCounter();
        counter.incrementDistanceEvaluations();
        counter.incrementSortComparisons();

        algorithm.solve(points, counter);

        assertEquals(4L, counter.getDistanceEvaluations());
        assertEquals(1L, counter.getSortComparisons());

        algorithm.solve(points, counter);

        assertEquals(7L, counter.getDistanceEvaluations());
        assertEquals(1L, counter.getSortComparisons());
    }

    @Test
    void shouldRejectDuplicateIds() {
        Point[] points = {
                new Point(1, 0, 0),
                new Point(2, 10, 0),
                new Point(1, 20, 0),
                new Point(3, 30, 0)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, new OperationCounter())
        );
    }

    @Test
    void shouldThrowOnDistanceOverflow() {
        Point[] points = {
                new Point(1, Integer.MIN_VALUE, 0),
                new Point(2, Integer.MAX_VALUE, 0)
        };

        assertThrows(
                ArithmeticException.class,
                () -> algorithm.solve(points, new OperationCounter())
        );
    }

    @Test
    void shouldReturnTrueMinimumOnRandomData() {
        // Kiểm tra độc lập: duyệt lại mọi cặp trong test,
        // khẳng định không cặp nào nhỏ hơn kết quả trả về
        // và cặp trả về thực sự có khoảng cách đúng.
        for (long seed = 1; seed <= 5; seed++) {
            Point[] points = randomPoints(50, seed);
            OperationCounter counter = new OperationCounter();

            PairResult result = algorithm.solve(points, counter);

            long min = Long.MAX_VALUE;
            for (int i = 0; i < points.length; i++) {
                for (int j = i + 1; j < points.length; j++) {
                    long d2 = Distance.squared(points[i], points[j]);
                    if (d2 < min) {
                        min = d2;
                    }
                }
            }

            assertEquals(min, result.squaredDistance(), "seed=" + seed);
            assertEquals(
                    result.squaredDistance(),
                    Distance.squared(result.first(), result.second()),
                    "seed=" + seed
            );
        }
    }

    // Sinh n điểm ngẫu nhiên xác định theo seed, id từ 1 đến n.
    private static Point[] randomPoints(int n, long seed) {
        Random random = new Random(seed);
        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(i + 1,
                    random.nextInt(2001) - 1000,
                    random.nextInt(2001) - 1000);
        }
        return points;
    }

    private static boolean isPair(
            PairResult result, Point a, Point b
    ) {
        return (a.equals(result.first())
                && b.equals(result.second()))
                || (b.equals(result.first())
                && a.equals(result.second()));
    }
}
