package geopair.algo;

import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.Distance;

import java.util.Arrays;
import java.util.Objects;

public final class DivideAndConquerClosestPair implements ClosestPairAlgorithm {

    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        Objects.requireNonNull(points, "Points must not be null");
        Objects.requireNonNull(counter, "Counter must not be null");
        if (points.length < 2) {
            throw new IllegalArgumentException("At least two points are required");
        }
        for (Point point : points) {
            Objects.requireNonNull(point, "Points must not be null");
        }

        Point[] px = points.clone();
        Arrays.sort(px, (a, b) -> {
            counter.incrementSortComparisons();
            int byX = Integer.compare(a.x(), b.x());
            return byX != 0 ? byX : Integer.compare(a.id(), b.id());
        });

        // Hai nửa được xử lý lần lượt nên có thể dùng chung một mảng chứa dải.
        Point[] strip = new Point[px.length];
        return rec(px, 0, px.length, strip, counter);
    }

    // Xét đoạn [lo, hi) của mảng đã sắp xếp theo (x, id).
    private PairResult rec(Point[] px, int lo, int hi, Point[] strip,
                           OperationCounter counter) {
        if (hi - lo <= 3) {
            return bruteForce(px, lo, hi, counter);
        }

        int mid = lo + (hi - lo) / 2;
        int x0 = px[mid].x();
        PairResult left = rec(px, lo, mid, strip, counter);
        PairResult right = rec(px, mid, hi, strip, counter);
        PairResult best = left.squaredDistance() <= right.squaredDistance() ? left : right;

        int size = 0;
        for (int i = lo; i < hi; i++) {
            long dx = (long) px[i].x() - x0;
            if (dx * dx < best.squaredDistance()) {
                strip[size++] = px[i];
            }
        }

        // Sắp xếp lại dải ở mỗi bước kết hợp theo mục 2.5 của báo cáo.
        Arrays.sort(strip, 0, size, (a, b) -> {
            counter.incrementSortComparisons();
            int byY = Integer.compare(a.y(), b.y());
            return byY != 0 ? byY : Integer.compare(a.id(), b.id());
        });
        return scanStrip(strip, size, best, counter);
    }

    private PairResult bruteForce(Point[] px, int lo, int hi, OperationCounter counter) {
        PairResult best = null;
        for (int i = lo; i < hi - 1; i++) {
            for (int j = i + 1; j < hi; j++) {
                best = checkPair(px[i], px[j], best, counter);
            }
        }
        return best;
    }

    private PairResult scanStrip(Point[] strip, int size, PairResult best,
                                 OperationCounter counter) {
        for (int i = 0; i < size - 1; i++) {
            for (int j = i + 1; j < size; j++) {
                long dy = (long) strip[j].y() - strip[i].y();
                if (dy * dy >= best.squaredDistance()) {
                    break;
                }
                best = checkPair(strip[i], strip[j], best, counter);
            }
        }
        return best;
    }

    private PairResult checkPair(Point a, Point b, PairResult best, OperationCounter counter) {
        long d2 = Distance.squared(a, b);
        counter.incrementDistanceEvaluations();
        if (best != null && d2 >= best.squaredDistance()) {
            return best;
        }
        return a.id() < b.id() ? new PairResult(a, b, d2) : new PairResult(b, a, d2);
    }
}
