package geopair.demo;

import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;

public final class DivideAndConquerClosestPairDemo {

    private DivideAndConquerClosestPairDemo() {
    }

    public static void main(String[] args) {
        System.out.println("Cap diem gan nhat - Divide and Conquer O(n log n)");
        runExample(new DivideAndConquerClosestPair());
    }

    static void runExample(ClosestPairAlgorithm algorithm) {
        // Mỗi điểm được tạo theo thứ tự Point(id, x, y).
        Point[] points = {
                new Point(1, 1, 1),
                new Point(2, 2, 7),
                new Point(3, 4, 4),
                new Point(4, 6, 6),
                new Point(5, 7, 5),
                new Point(6, 9, 1),
                new Point(7, 10, 8),
                new Point(8, 13, 4)
        };

        System.out.println("Các điểm đầu vào:");
        for (Point point : points) {
            System.out.printf(
                    "P%d = (%d, %d)%n", point.id(), point.x(), point.y()
            );
        }

        // Gọi solve để tìm cặp gần nhất. Bộ đếm ghi lại số phép toán.
        OperationCounter counter = new OperationCounter();
        PairResult result = algorithm.solve(points, counter);

        int a = result.first().id();
        int b = result.second().id();
        System.out.printf("%nCap gan nhat: P%d và P%d%n", Math.min(a, b), Math.max(a, b));
        System.out.println("BBinh phuong khoang cach d²: " + result.squaredDistance());
        System.out.println("So lan tinh khoang cach: " + counter.getDistanceEvaluations());
        System.out.println("So lan so sanh khi sap xep: " + counter.getSortComparisons());
    }
}
