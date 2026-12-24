package geopair.demo;

import geopair.algo.BruteForceClosestPair;
import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquer;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.algo.RandomizedHashing;
import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.PointFileIO;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public final class CompareAlgorithmsDemo {
    private static final String ROW = "%-25s %-14s %14s %12s %12s %15s%n";

    public static void main(String[] args) throws IOException {
        Path file = Path.of("tests/random/random_n10000_s1.txt");
        Point[] points = PointFileIO.read(file);

        System.out.printf("File: %s (n = %s)%n%n", file.getFileName(), format(points.length));
        System.out.printf(ROW, "Giai thuat", "Cap gan nhat", "d^2", "Thoi gian",
                "Tinh k/cach", "So sanh sap xep");
        System.out.println("-".repeat(97));

        long brute = run("Vet can", new BruteForceClosestPair(), points);
        long normal = run("Chia de tri O(n log^2 n)", new DivideAndConquerClosestPair(), points);
        long improved = run("Chia de tri O(n log n)", new DivideAndConquer(), points);
        // Co dinh seed de thu tu xao tron giong nhau moi lan quay.
        long grid = run("Luoi bam O(n) ky vong", new RandomizedHashing(1), points);

        if (brute != normal || brute != improved || brute != grid) {
            throw new IllegalStateException("Ket qua d^2 khong khop.");
        }
        System.out.println("\nKet qua d^2 cua ca 4 giai thuat khop nhau.");
    }

    private static long run(String name, ClosestPairAlgorithm algorithm, Point[] points) {
        OperationCounter counter = new OperationCounter();
        long start = System.nanoTime();
        PairResult result = algorithm.solve(points, counter);
        double ms = (System.nanoTime() - start) / 1_000_000.0;

        int a = result.first().id();
        int b = result.second().id();
        String pair = "P" + Math.min(a, b) + " - P" + Math.max(a, b);
        System.out.printf(ROW, name, pair, format(result.squaredDistance()),
                String.format(Locale.ROOT, "%.3f ms", ms),
                format(counter.getDistanceEvaluations()), format(counter.getSortComparisons()));
        return result.squaredDistance();
    }

    private static String format(long number) {
        return String.format(Locale.ROOT, "%,d", number).replace(',', ' ');
    }
}
