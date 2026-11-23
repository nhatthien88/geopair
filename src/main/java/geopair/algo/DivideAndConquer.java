
package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;
import geopair.util.Distance;

import java.util.*;

public class DivideAndConquer implements ClosestPairAlgorithm {
    private OperationCounter counter;
    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException("Can it nhat 2 diem");
        }
        this.counter = Objects.requireNonNull(counter);
        // Sap xep theo X va Y mot lan
        Point[] px = points.clone();
        Point[] py = points.clone();
        Arrays.sort(px, (a, b) -> {
            counter.incrementSortComparisons();
            int cmp = Integer.compare(a.x(), b.x());
            return cmp != 0 ? cmp : Integer.compare(a.id(), b.id());
        });

        Arrays.sort(py, (a, b) -> {
            counter.incrementSortComparisons();
            int cmp = Integer.compare(a.y(), b.y());
            return cmp != 0 ? cmp : Integer.compare(a.id(), b.id());
        });

        return closest(px, py);
    }

    private PairResult closest(Point[] px, Point[] py) {
        int n = px.length;

        // 1. Truong hop co ban: vet can
        if (n <= 3) {
            PairResult best = null;

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    best = better(best, px[i], px[j]);
                }
            }

            return best;
        }

        // 2. Chia tap diem thanh hai nua
        int mid = n / 2;
        long midX = px[mid].x();
        Point[] leftX = Arrays.copyOfRange(px, 0, mid);
        Point[] rightX = Arrays.copyOfRange(px, mid, n);
        Set<Integer> leftIds = new HashSet<>();
        for (Point p : leftX) {
            leftIds.add(p.id());
        }

        List<Point> leftY = new ArrayList<>();
        List<Point> rightY = new ArrayList<>();

        // Giu nguyen thu tu sap xep theo Y
        for (Point p : py) {
            if (leftIds.contains(p.id())) {
                leftY.add(p);
            } else {
                rightY.add(p);
            }
        }

        // 3. De quy tim cap gan nhat moi nua
        PairResult left = closest(
                leftX, leftY.toArray(new Point[0])
        );

        PairResult right = closest(
                rightX, rightY.toArray(new Point[0])
        );

        PairResult best = left.squaredDistance() <= right.squaredDistance()
                ? left : right;

        // 4. Tao dai diem gan duong chia
        List<Point> strip = new ArrayList<>();

        for (Point p : py) {
            long dx = (long) p.x() - midX;

            if (dx * dx < best.squaredDistance()) {
                strip.add(p);
            }
        }

        // 5. Moi diem so sanh toi da 7 diem tiep theo
        for (int i = 0; i < strip.size(); i++) {
            for (int j = i + 1;
                 j < strip.size() && j <= i + 7;
                 j++) {
                Point a = strip.get(i);
                Point b = strip.get(j);
                long dy = (long) b.y() - a.y();
                if (dy * dy >= best.squaredDistance()) {
                    break;
                }
                best = better(best, a, b);
            }
        }
        return best;
    }
    // So sanh va cap nhat cap diem gan nhat
    private PairResult better(PairResult best, Point a, Point b) {
        counter.incrementDistanceEvaluations();

        long d = Distance.squared(a, b);

        if (best == null || d < best.squaredDistance()) {
            return new PairResult(a, b, d);
        }

        return best;
    }
}
