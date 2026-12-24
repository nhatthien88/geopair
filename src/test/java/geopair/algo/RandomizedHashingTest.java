package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RandomizedHashingTest {

    private final RandomizedHashing algorithm =
            new RandomizedHashing();

    // Test 1: Chi co hai diem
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
                "Khoang cach binh phuong phai bang 25");
    }

    // Test 2: Ba diem co mot cap gan nhat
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
                "Khoang cach binh phuong phai bang 2");
    }

    // Test 3: Hai diem trung toa do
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
                "Hai diem trung nhau phai co khoang cach bang 0");
    }

    // Test 4: Cac diem co toa do am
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
                "Thuat toan phai xu ly dung toa do am");
    }

    // Test 5: Cac diem nam tren cung duong ngang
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
                "Khoang cach binh phuong phai bang 1");
    }

    // Test 6: Cac diem nam tren cung duong doc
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
                "Khoang cach binh phuong phai bang 4");
    }

    // Test 7: Co nhieu cap cung khoang cach nho nhat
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
                "Phai tim duoc mot trong cac cap gan nhat");
    }

    // Test 8: Nhieu diem nam rai rac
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
                "Phai tim duoc cap diem (10,10) va (11,11)");
    }

    // Test 9: Mang chi co mot diem
    @Test
    void testSinglePoint() {
        Point[] points = {
                new Point(1, 0, 0)
        };

        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                ),
                "Phai bao loi khi co it hon hai diem");
    }

    // Test 10: Mang rong
    @Test
    void testEmptyArray() {
        Point[] points = {};

        assertThrows(IllegalArgumentException.class,
                () -> algorithm.solve(
                        points, new OperationCounter()
                ),
                "Phai bao loi khi mang diem rong");
    }
}