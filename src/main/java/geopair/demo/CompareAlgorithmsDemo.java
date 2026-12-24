package geopair.demo;

import geopair.algo.BruteForceClosestPair;
import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.algo.ImprovedDivideAndConquerClosestPair;
import geopair.metrics.OperationCounter;
import geopair.model.Point;
import geopair.util.PointFileIO;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public final class CompareAlgorithmsDemo {
    private static final String ROW = "%-25s %-20s %20s %14s %18s %20s%n";

    private CompareAlgorithmsDemo() {}

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length == 0 ? "tests/random/random_n1000_s1.txt" : args[0]);
        Point[] points = PointFileIO.read(file);
        System.out.printf("Dữ liệu: %s | n = %d%n", file, points.length);
        if (points.length > 10_000) {
            System.out.println("Vét cạn sẽ xét " + (long) points.length * (points.length - 1) / 2
                    + " cặp. Có thể mất nhiều thời gian.");
        }
        System.out.printf(ROW, "Giải thuật", "Cặp gần nhất", "d²", "Thời gian (ms)",
                "Tính khoảng cách", "So sánh sắp xếp");
        long brute = measure("Vét cạn", new BruteForceClosestPair(), points);
        long divide = measure("Chia để trị O(n log² n)", new DivideAndConquerClosestPair(), points);
        long improved = measure("Chia để trị O(n log n)", new ImprovedDivideAndConquerClosestPair(), points);
        if (brute != divide || brute != improved) {
            throw new IllegalStateException("Khoảng cách nhỏ nhất KHÔNG KHỚP");
        }
        System.out.println("Khoảng cách nhỏ nhất: KHỚP");
    }

    private static long measure(String name, ClosestPairAlgorithm algorithm, Point[] points) {
        var counter = new OperationCounter();
        long start = System.nanoTime();
        var result = algorithm.solve(points, counter);
        long elapsed = System.nanoTime() - start;
        String pair = "P" + result.first().id() + " – P" + result.second().id();
        System.out.printf(ROW, name, pair, result.squaredDistance(),
                String.format(Locale.ROOT, "%.3f", elapsed / 1e6),
                counter.getDistanceEvaluations(), counter.getSortComparisons());
        return result.squaredDistance();
    }
}
