package geopair.algo;

import geopair.bench.DataGenerator;
import geopair.bench.DataType;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.Distance;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DivideAndConquerClosestPairTest {

    private final ClosestPairAlgorithm algorithm = new DivideAndConquerClosestPair();

    @Test
    void shouldHandleExactlyTwoPoints() {
        // 1. Chuẩn bị hai điểm lệch nhau 3 đơn vị theo x và 4 đơn vị theo y.
        Point[] points = {new Point(1, 2, 3), new Point(2, 5, 7)};
        OperationCounter counter = new OperationCounter();

        // 2. Chạy thuật toán.
        PairResult result = algorithm.solve(points, counter);

        // 3. So sánh đáp án tính tay (3 * 3 + 4 * 4 = 25) với kết quả chương trình.
        assertEquals(25L, result.squaredDistance());
        assertEquals(1L, counter.getDistanceEvaluations());
        assertEquals(1L, counter.getSortComparisons());
    }

    @Test
    void shouldHandleTwoDistinctPointsWithIdenticalCoordinates() {
        Point[] points = {new Point(2, 5, 10), new Point(1, 5, 10)};

        PairResult result = algorithm.solve(points, new OperationCounter());

        assertEquals(0L, result.squaredDistance());
        assertNotEquals(result.first().id(), result.second().id());
    }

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

    @Test
    void shouldUseLongForLargeCoordinates() {
        Point[] points = {
                new Point(1, -1_000_000_000, -1_000_000_000),
                new Point(2, 1_000_000_000, 1_000_000_000)
        };

        PairResult result = algorithm.solve(points, new OperationCounter());

        assertEquals(8_000_000_000_000_000_000L, result.squaredDistance());
    }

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

        // Mảng bắt đầu từ 0 nên P4 ở vị trí 3, P5 ở vị trí 4.
        assertEquals(points[3], result.first());
        assertEquals(points[4], result.second());
        assertEquals(2L, result.squaredDistance());
        // Bảng 2.4: 4 cặp ở đáy đệ quy và 2 + 5 + 1 cặp trong ba dải.
        assertEquals(12L, counter.getDistanceEvaluations());
        assertTrue(counter.getSortComparisons() > points.length - 1);
    }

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

    @Test
    void shouldMatchBruteForceOnGeneratedData() {
        // Cùng một bộ điểm, hai thuật toán phải cho cùng khoảng cách nhỏ nhất.
        // Khi nhiều cặp cùng độ dài, hai thuật toán có thể trả về cặp khác nhau
        // nên chỉ so sánh khoảng cách.
        int[] sizes = {2, 3, 10, 50, 200};
        for (int n : sizes) {
            for (int seed : DataGenerator.SEEDS) {
                compareWithBruteForce(randomPoints(n, seed), "local, n=" + n + ", seed=" + seed);
            }
        }
    }

    @Test
    void shouldMatchBruteForceForEachDataType() {
        int[] sizes = {4, 5, 9, 32, 101};
        for (DataType type : DataType.values()) {
            for (int n : sizes) {
                for (int seed : DataGenerator.SEEDS) {
                    compareWithBruteForce(DataGenerator.generate(type, n, seed),
                            type.label() + ", n=" + n + ", seed=" + seed);
                }
            }
        }
    }

    private void compareWithBruteForce(Point[] points, String testCase) {
        ClosestPairAlgorithm bruteForce = new BruteForceClosestPair();
        PairResult expected = bruteForce.solve(points, new OperationCounter());
        PairResult actual = algorithm.solve(points, new OperationCounter());

        assertEquals(expected.squaredDistance(), actual.squaredDistance(), testCase);
        long d2 = Distance.squared(actual.first(), actual.second());
        assertEquals(actual.squaredDistance(), d2, testCase);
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

    @Test
    void shouldAccumulateCountsWhenCounterIsReused() {
        Point[] points = {new Point(1, 3, 0), new Point(2, 1, 0)};
        OperationCounter counter = new OperationCounter();

        algorithm.solve(points, counter);
        algorithm.solve(points, counter);

        assertEquals(2L, counter.getDistanceEvaluations());
        assertEquals(2L, counter.getSortComparisons());
    }

    @Test
    void shouldRejectNullArray() {
        // assertThrows kiểm tra xem hàm solve có báo đúng lỗi hay không.
        assertThrows(NullPointerException.class,
                () -> algorithm.solve(null, new OperationCounter()));
    }

    @Test
    void shouldRejectNullCounter() {
        Point[] points = {new Point(1, 0, 0), new Point(2, 1, 1)};
        assertThrows(NullPointerException.class, () -> algorithm.solve(points, null));
    }

    @Test
    void shouldRejectNullPoint() {
        Point[] points = {new Point(1, 0, 0), null};
        assertThrows(NullPointerException.class,
                () -> algorithm.solve(points, new OperationCounter()));
    }

    @Test
    void shouldRejectEmptyArray() {
        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(new Point[0], new OperationCounter()));
    }

    @Test
    void shouldRejectSinglePoint() {
        Point[] points = {new Point(1, 0, 0)};
        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(points, new OperationCounter()));
    }
}
