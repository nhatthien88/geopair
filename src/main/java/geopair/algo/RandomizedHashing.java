package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;
import geopair.util.ClosestPairInput;
import geopair.util.Distance;

import java.util.*;

public final class RandomizedHashing implements ClosestPairAlgorithm {
    // Chỉ số ô lưới, dùng làm khóa của bảng băm
    private record Cell(long x, long y) {}
    private final Random random = new Random();
    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        ClosestPairInput.validate(points, counter);
        Point[] p = points.clone();

        // 1. Xáo trộn ngẫu nhiên (Fisher-Yates)
        for (int i = p.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Point tmp = p[i];
            p[i] = p[j];
            p[j] = tmp;
        }
        // 2. Khởi tạo bằng 2 điểm đầu
        PairResult best = better(null, p[0], p[1], counter);
        if (best.squaredDistance() == 0) {
            return best;
        }
        double side = cellSide(best);
        Map<Cell, Point> grid = buildGrid(p, 2, side);

        // 3. Thêm từng điểm còn lại
        for (int i = 2; i < p.length; i++) {
            Point a = p[i];
            Cell c = cellOf(a, side);
            PairResult candidate = best;
            // Kiểm tra 5 x 5 = 25 ô xung quanh
            for (long dx = -2; dx <= 2; dx++) {
                for (long dy = -2; dy <= 2; dy++) {
                    Point b = grid.get(new Cell(c.x() + dx, c.y() + dy));
                    if (b != null) {
                        candidate = better(candidate, a, b, counter);
                    }
                }
            }
            if (candidate != best) {
                // Tìm được cặp gần hơn: xây lại lưới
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
    // Cạnh ô = d / 2
    private double cellSide(PairResult best) {
        return Math.sqrt(best.squaredDistance()) / 2.0;
    }
    private Cell cellOf(Point p, double side) {
        return new Cell(
                (long) Math.floor(p.x() / side),
                (long) Math.floor(p.y() / side)
        );
    }
    // Đưa count điểm đầu tiên vào bảng băm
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