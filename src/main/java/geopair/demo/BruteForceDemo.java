package geopair.demo;

import geopair.algo.BruteForceClosestPair;
import geopair.algo.ClosestPairAlgorithm;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;

import java.util.Locale;

public final class BruteForceDemo {

    private BruteForceDemo() {
    }

    public static void main(String[] args) {
        Point[] points = {
                new Point(0, 0, 0),
                new Point(1, 3, 4),
                new Point(2, 4, 4),
                new Point(3, 20, 20)
        };

        System.out.println("DEMO BRUTE FORCE - CLOSEST PAIR");
        System.out.println("Các điểm đầu vào:");
        for (Point point : points) {
            System.out.printf(
                    "P%d = (%d, %d)%n", point.id(), point.x(), point.y()
            );
        }

        ClosestPairAlgorithm algorithm = new BruteForceClosestPair();
        OperationCounter counter = new OperationCounter();
        PairResult result = algorithm.solve(points, counter);

        System.out.printf(
                "%nCặp gần nhất: P%d và P%d%n",
                result.first().id(), result.second().id()
        );
        System.out.println("Bình phương khoảng cách: " + result.squaredDistance());
        System.out.printf(
                Locale.ROOT, "Khoảng cách: %.6f%n",
                Math.sqrt(result.squaredDistance())
        );
        System.out.println("Số lần tính khoảng cách: " + counter.getDistanceEvaluations());
        System.out.println("Số lần so sánh khi sắp xếp: " + counter.getSortComparisons());
        System.out.println("Số cặp theo n(n - 1) / 2: " + (long) points.length * (points.length - 1) / 2);
    }
}
