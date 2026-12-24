package geopair.algo;

import geopair.bench.DataGenerator;
import geopair.bench.DataType;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.Distance;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DivideAndConquerClosestPairTest {

    private final ClosestPairAlgorithm algorithm = new DivideAndConquerClosestPair();

    @Test
    void shouldHandleExactlyTwoPoints() {
        // chi co 2 diem, ket qua la khoang cach giua 2 diem do
        Point[] points = {new Point(1, 2, 3), new Point(2, 5, 7)};
        OperationCounter counter = new OperationCounter();

        
        PairResult result = algorithm.solve(points, counter);

        
        assertEquals(25L, result.squaredDistance());
        assertEquals(1L, counter.getDistanceEvaluations());
        assertEquals(1L, counter.getSortComparisons());
    }
        //	Hai diem trung toa do
    @Test
    void shouldHandleTwoDistinctPointsWithIdenticalCoordinates() {
        Point[] points = {new Point(2, 5, 10), new Point(1, 5, 10)};
        PairResult result = algorithm.solve(points, new OperationCounter());
        assertEquals(0L, result.squaredDistance());
        assertNotEquals(result.first().id(), result.second().id());
    }
        // toa do am 
    @Test
    void shouldCheckAllThreePairsWithNegativeCoordinates() {
        Point[] points = {
                new Point(1, -5, -4), new Point(2, -2, 0), new Point(3, -20, -30)
        };
        OperationCounter counter = new OperationCounter();

        PairResult result = algorithm.solve(points, counter);

        assertEquals(25L, result.squaredDistance());
        assertEquals(3L, counter.getDistanceEvaluations());
    }
        // 	Toa do lon ±10^9
    @Test
    void shouldUseLongForLargeCoordinates() {
        Point[] points = {
                new Point(1, -1_000_000_000, -1_000_000_000),
                new Point(2, 1_000_000_000, 1_000_000_000)
        };

        PairResult result = algorithm.solve(points, new OperationCounter());

        assertEquals(8_000_000_000_000_000_000L, result.squaredDistance());
    }
        // 	8 diem trong bao cao
    @Test
    void shouldFindClosestPairAcrossTheSplitInReportExample() {
        Point[] points = {
                new Point(1, 1, 1), new Point(2, 2, 7),
                new Point(3, 4, 4), new Point(4, 6, 6),
                new Point(5, 7, 5), new Point(6, 9, 1),
                new Point(7, 10, 8), new Point(8, 13, 4)
        };
        OperationCounter counter = new OperationCounter();

        PairResult result = algorithm.solve(points, counter);

        // Mang bat dau tu 0 nen P4 o vi tri 3, P5 o vi tri 4.
        assertEquals(points[3], result.first());
        assertEquals(points[4], result.second());
        assertEquals(2L, result.squaredDistance());
        // Bang 2.4: 4 cap o day de quy va 2 + 5 + 1 cap trong ba dai.
        assertEquals(12L, counter.getDistanceEvaluations());
        assertTrue(counter.getSortComparisons() > points.length - 1);
    }
        // Hai diem trung nhau nam o hai nua
    @Test
    void shouldFindDuplicateAcrossTheSplitAndPreserveInputOrder() {
        Point[] points = {
                new Point(4, 0, 15), new Point(3, 0, 7),
                new Point(1, 0, -5), new Point(2, 0, 7)
        };
        Point[] original = points.clone();

        PairResult result = algorithm.solve(points, new OperationCounter());

        assertEquals(0L, result.squaredDistance());
        assertEquals(2, result.first().id());
        assertEquals(3, result.second().id());
        assertArrayEquals(original, points);
    }
        // so sanh voi thuat toan vet can 
    @Test
    void shouldMatchBruteForceOnGeneratedData() {
        // Cung mot bo diem, hai thuat toan phai cho cung khoang cach nho nhat.
        int[] sizes = {4, 5, 9, 32, 101};
        for (DataType type : DataType.values()) {
            for (int n : sizes) {
                for (int seed : DataGenerator.SEEDS) {
                    compareWithBruteForce(type, n, seed);
                }
            }
        }
    }

    private void compareWithBruteForce(DataType type, int n, int seed) {
        Point[] points = DataGenerator.generate(type, n, seed);
        ClosestPairAlgorithm bruteForce = new BruteForceClosestPair();
        PairResult expected = bruteForce.solve(points, new OperationCounter());
        PairResult actual = algorithm.solve(points, new OperationCounter());

        String testCase = "Du lieu " + type.label() + ", " + n + " diem, ma khoi tao " + seed;
        assertEquals(expected.squaredDistance(), actual.squaredDistance(), testCase);
        long d2 = Distance.squared(actual.first(), actual.second());
        assertEquals(actual.squaredDistance(), d2, testCase);
    }
       // bo dem duoc su dung lai
    @Test
    void shouldAccumulateCountsWhenCounterIsReused() {
        Point[] points = {new Point(1, 3, 0), new Point(2, 1, 0)};
        OperationCounter counter = new OperationCounter();

        algorithm.solve(points, counter);
        algorithm.solve(points, counter);

        assertEquals(2L, counter.getDistanceEvaluations());
        assertEquals(2L, counter.getSortComparisons());
    }
         // mang point = null
    @Test
    void shouldRejectNullArray() {
        // assertThrows kiem tra xem ham solve co bao dung loi hay khong.
        assertThrows(NullPointerException.class,
                () -> algorithm.solve(null, new OperationCounter()));
    }
        // 	Counter bang null
    @Test
    void shouldRejectNullCounter() {
        Point[] points = {new Point(1, 0, 0), new Point(2, 1, 1)};
        assertThrows(NullPointerException.class, () -> algorithm.solve(points, null));
    }
        // mot phan tu trong mang bang null 
    @Test
    void shouldRejectNullPoint() {
        Point[] points = {new Point(1, 0, 0), null};
        assertThrows(NullPointerException.class,
                () -> algorithm.solve(points, new OperationCounter()));
    }
        // mang rong 
    @Test
    void shouldRejectEmptyArray() {
        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(new Point[0], new OperationCounter()));
    }
        // mang chi co 1 diem 
    @Test
    void shouldRejectSinglePoint() {
        Point[] points = {new Point(1, 0, 0)};
        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(points, new OperationCounter()));
    }
}
