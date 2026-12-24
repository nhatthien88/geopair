package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;
import geopair.util.ClosestPairInput;
import geopair.util.Distance;

import java.util.*;

public final class ImprovedDivideAndConquerClosestPair implements ClosestPairAlgorithm {

    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {

        ClosestPairInput.validate(points, counter);
        Point[] px = points.clone();
        Point[] py = points.clone();
        // Sắp xếp theo X và Y
        Arrays.sort(px, (a, b) -> {
            counter.incrementSortComparisons();
            return Integer.compare(a.x(), b.x());
        });
        Arrays.sort(py, (a, b) -> {
            counter.incrementSortComparisons();
            return Integer.compare(a.y(), b.y());
        });
        return closest(px, py, counter);
    }
    private PairResult closest(
            Point[] px, Point[] py, OperationCounter counter
    ) {
        int n = px.length;
        // 1. Trường hợp cơ sở
        if (n <= 3) {
            PairResult best = null;
            for (int i = 0; i < n - 1; i++) {
                for (int j = i + 1; j < n; j++) {
                    best = better(best, px[i], px[j], counter);
                }
            }
            return best;
        }
        // 2. Chia đôi theo X
        int mid = n / 2;
        long midX = px[mid].x();
        Point[] leftX = Arrays.copyOfRange(px, 0, mid);
        Point[] rightX = Arrays.copyOfRange(px, mid, n);
        Set<Integer> leftIds = new HashSet<>();
        for (Point p : leftX) {
            leftIds.add(p.id());
        }
        // Chia theo Y, giữ nguyên thứ tự
        Point[] leftY = new Point[mid];
        Point[] rightY = new Point[n - mid];
        int l = 0, r = 0;
        for (Point p : py) {
            if (leftIds.contains(p.id())) {
                leftY[l++] = p;
            } else {
                rightY[r++] = p;
            }
        }
        // 3. Đệ quy hai nửa
        PairResult left = closest(leftX, leftY, counter);
        PairResult right = closest(rightX, rightY, counter);
        PairResult best = left.squaredDistance() <= right.squaredDistance()
                ? left : right;
        // Hai điểm trùng tọa độ là cận dưới, không thể tìm được cặp nào gần hơn.
        if (best.squaredDistance() == 0) {
            return best;
        }
        // 4. Tạo Strip
        List<Point> strip = new ArrayList<>();
        for (Point p : py) {
            long dx = p.x() - midX;
            if (dx * dx < best.squaredDistance()) {
                strip.add(p);
            }
        }
        // 5. Kiểm tra tối đa 7 điểm tiếp theo
        for (int i = 0; i < strip.size(); i++) {
            Point a = strip.get(i);
            for (int j = i + 1; j < strip.size() && j <= i + 7; j++) {
                Point b = strip.get(j);
                long dy = (long) b.y() - a.y();
                if (dy * dy >= best.squaredDistance()) {
                    break;
                }
                best = better(best, a, b, counter);
            }
        }
        return best;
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