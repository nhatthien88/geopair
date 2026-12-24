package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;
import geopair.util.ClosestPairInput;
import geopair.util.Distance;

import java.util.*;

public final class RandomizedHashing implements ClosestPairAlgorithm {
    // Chi so o luoi, dung lam khoa cua bang bam
    private record Cell(long x, long y) {}
    private final Random random;

    public RandomizedHashing() {
        this.random = new Random();
    }

    // Dung seed co dinh de lap lai thu tu xao tron khi do.
    public RandomizedHashing(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        ClosestPairInput.validate(points, counter);
        Point[] p = points.clone();

        // 1. Xao tron ngau nhien (Fisher-Yates)
        for (int i = p.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Point tmp = p[i];
            p[i] = p[j];
            p[j] = tmp;
        }
        // 2. Khoi tao bang 2 diem dau
        PairResult best = better(null, p[0], p[1], counter);
        if (best.squaredDistance() == 0) {
            return best;
        }
        double side = cellSide(best);
        Map<Cell, Point> grid = buildGrid(p, 2, side);

        // 3. Them tung diem con lai
        for (int i = 2; i < p.length; i++) {
            Point a = p[i];
            Cell c = cellOf(a, side);
            PairResult candidate = best;
            // Kiem tra 5 x 5 = 25 o xung quanh
            for (long dx = -2; dx <= 2; dx++) {
                for (long dy = -2; dy <= 2; dy++) {
                    Point b = grid.get(new Cell(c.x() + dx, c.y() + dy));
                    if (b != null) {
                        candidate = better(candidate, a, b, counter);
                    }
                }
            }
            if (candidate != best) {
                // Tim duoc cap gan hon: xay lai luoi
                best = candidate;
                if (best.squaredDistance() == 0) {
                    return best;
                }
                side = cellSide(best);
                grid = buildGrid(p, i + 1, side);
            } else {
                grid.put(c, a);
            }
        }
        return best;
    }
    // Canh o = d / 2
    private double cellSide(PairResult best) {
        return Math.sqrt(best.squaredDistance()) / 2.0;
    }
    private Cell cellOf(Point p, double side) {
        return new Cell(
                (long) Math.floor(p.x() / side),
                (long) Math.floor(p.y() / side)
        );
    }
    // Dua count diem dau tien vao bang bam
    private Map<Cell, Point> buildGrid(Point[] p, int count, double side) {
        Map<Cell, Point> grid = new HashMap<>();
        for (int i = 0; i < count; i++) {
            grid.put(cellOf(p[i], side), p[i]);
        }
        return grid;
    }
    private PairResult better(
            PairResult best, Point a, Point b,
            OperationCounter counter
    ) {
        long distance = Distance.squared(a, b);
        counter.incrementDistanceEvaluations();
        return best == null || distance < best.squaredDistance()
                ? new PairResult(a, b, distance)
                : best;
    }
}