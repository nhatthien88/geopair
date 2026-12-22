package geopair.demo;

import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;

public final class DivideAndConquerDemo {

    private DivideAndConquerDemo() {
    }

    public static void main(String[] args) {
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

        System.out.println("CẶP ĐIỂM GẦN NHẤT - CHIA ĐỂ TRỊ O(n log² n)");
        System.out.println("Các điểm đầu vào:");
        for (Point point : points) {
            System.out.printf(
                    "P%d = (%d, %d)%n", point.id(), point.x(), point.y()
            );
        }

        // Gọi solve để tìm cặp gần nhất. Bộ đếm ghi lại số phép toán.
        ClosestPairAlgorithm algorithm = new DivideAndConquerClosestPair();
        OperationCounter counter = new OperationCounter();
        PairResult result = algorithm.solve(points, counter);

        Point a = result.first();
        Point b = result.second();
        System.out.printf("%nCặp gần nhất: P%d và P%d%n", a.id(), b.id());
        System.out.println("Bình phương khoảng cách d²: " + result.squaredDistance());
        System.out.println("Số lần tính khoảng cách: " + counter.getDistanceEvaluations());
        System.out.println("Số lần so sánh khi sắp xếp: " + counter.getSortComparisons());
    }
}
