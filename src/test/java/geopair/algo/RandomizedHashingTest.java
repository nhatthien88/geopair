package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RandomizedHashingTest {

    private final RandomizedHashing algorithm =
            new RandomizedHashing();

    // Test 1: Chỉ có hai điểm
    @Test
    void testTwoPoints() {
        Point[] points = {
                new Point(1, 0, 0),
                new Point(2, 3, 4)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(25L, result.squaredDistance(),
                "Khoảng cách bình phương phải bằng 25");
    }

    // Test 2: Ba điểm có một cặp gần nhất
    @Test
    void testThreePoints() {
        Point[] points = {
                new Point(1, 0, 0),
                new Point(2, 1, 1),
                new Point(3, 10, 10)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(2L, result.squaredDistance(),
                "Khoảng cách bình phương phải bằng 2");
    }

    // Test 3: Hai điểm trùng tọa độ
    @Test
    void testDuplicatePoints() {
        Point[] points = {
                new Point(1, 2, 3),
                new Point(2, 5, 6),
                new Point(3, 2, 3)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(0L, result.squaredDistance(),
                "Hai điểm trùng nhau phải có khoảng cách bằng 0");
    }

    // Test 4: Các điểm có tọa độ âm
    @Test
    void testNegativeCoordinates() {
        Point[] points = {
                new Point(1, -5, -5),
                new Point(2, -4, -4),
                new Point(3, 10, 10),
                new Point(4, -20, -20)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(2L, result.squaredDistance(),
                "Thuật toán phải xử lý đúng tọa độ âm");
    }

    // Test 5: Các điểm nằm trên cùng đường ngang
    @Test
    void testSameY() {
        Point[] points = {
                new Point(1, 0, 5),
                new Point(2, 4, 5),
                new Point(3, 5, 5),
                new Point(4, 20, 5)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(1L, result.squaredDistance(),
                "Khoảng cách bình phương phải bằng 1");
    }

    // Test 6: Các điểm nằm trên cùng đường dọc
    @Test
    void testSameX() {
        Point[] points = {
                new Point(1, 5, 0),
                new Point(2, 5, 4),
                new Point(3, 5, 6),
                new Point(4, 5, 20)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(4L, result.squaredDistance(),
                "Khoảng cách bình phương phải bằng 4");
    }

    // Test 7: Có nhiều cặp cùng khoảng cách nhỏ nhất
    @Test
    void testMultipleClosestPairs() {
        Point[] points = {
                new Point(1, 0, 0),
                new Point(2, 2, 0),
                new Point(3, 0, 2),
                new Point(4, 2, 2)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(4L, result.squaredDistance(),
                "Phải tìm được một trong các cặp gần nhất");
    }

    // Test 8: Nhiều điểm nằm rải rác
    @Test
    void testMultiplePoints() {
        Point[] points = {
                new Point(1, 0, 0),
                new Point(2, 20, 20),
                new Point(3, 10, 10),
                new Point(4, 50, 50),
                new Point(5, 11, 11),
                new Point(6, -10, -10),
                new Point(7, 30, 30),
                new Point(8, 100, 100)
        };

        PairResult result = algorithm.solve(
                points, new OperationCounter()
        );

        assertEquals(2L, result.squaredDistance(),
                "Phải tìm được cặp điểm (10,10) và (11,11)");
    }

    // Test 9: Mảng chỉ có một điểm
    @Test
    void testSinglePoint() {
        Point[] points = {
                new Point(1, 0, 0)
        };

        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                ),
                "Phải báo lỗi khi có ít hơn hai điểm");
    }

    // Test 10: Mảng rỗng
    @Test
    void testEmptyArray() {
        Point[] points = {};

        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                ),
                "Phải báo lỗi khi mảng điểm rỗng");
    }
}