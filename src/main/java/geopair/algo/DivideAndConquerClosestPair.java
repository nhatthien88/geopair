package geopair.algo;

import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.ClosestPairInput;
import geopair.util.Distance;

import java.util.Arrays;

public final class DivideAndConquerClosestPair implements ClosestPairAlgorithm {

    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        ClosestPairInput.validate(points, counter);

        // Sắp xếp bản sao để không làm thay đổi thứ tự mảng ban đầu.
        Point[] px = points.clone();

        // Arrays.sort so sánh a với b. Điểm có x nhỏ hơn đứng trước.
        // Nếu hai điểm có cùng x thì xét id.
        Arrays.sort(px, (a, b) -> {
            counter.incrementSortComparisons();
            if (a.x() == b.x()) {
                return Integer.compare(a.id(), b.id());
            }
            return Integer.compare(a.x(), b.x());
        });

        // Một mảng strip dùng chung cho mọi lần đệ quy.
        // Mỗi lời gọi chỉ ghi vào các vị trí [0, size) sau khi các lời gọi con đã xong.
        Point[] strip = new Point[px.length];
        return rec(px, 0, px.length, counter, strip);
    }

    // Xét từ vị trí lo đến hi - 1. Ví dụ [0, 4) gồm các vị trí 0, 1, 2, 3.
    private PairResult rec(Point[] px, int lo, int hi, OperationCounter counter,
                           Point[] strip) {
        int n = hi - lo;
        if (n <= 3) {
            return bruteForce(px, lo, hi, counter);
        }

        // 1. Chia đôi. Điểm ở vị trí mid thuộc nửa phải.
        int mid = lo + n / 2;
        int x0 = px[mid].x();
        PairResult left = rec(px, lo, mid, counter, strip);
        PairResult right = rec(px, mid, hi, counter, strip);

        // 2. Giữ cặp gần nhất trong hai kết quả vừa tìm được.
        PairResult best = left;
        if (right.squaredDistance() < left.squaredDistance()) {
            best = right;
        }

        // Hai điểm trùng tọa độ là cận dưới, không thể tìm được cặp nào gần hơn.
        if (best.squaredDistance() == 0) {
            return best;
        }

        // 3. Chỉ đưa vào dải những điểm đủ gần đường chia x = x0.
        int size = 0;
        for (int i = lo; i < hi; i++) {
            long dx = (long) px[i].x() - x0;
            if (dx * dx < best.squaredDistance()) {
                strip[size] = px[i];
                size++;
            }
        }

        // 4. Mỗi lần gộp đều sắp xếp lại các điểm trong dải theo y.
        // Mảng có n chỗ nhưng chỉ có size chỗ đầu tiên chứa điểm.
        Arrays.sort(strip, 0, size, (a, b) -> {
            counter.incrementSortComparisons();
            if (a.y() == b.y()) {
                return Integer.compare(a.id(), b.id());
            }
            return Integer.compare(a.y(), b.y());
        });

        // 5. Kiểm tra xem có cặp nào gần hơn nằm ở hai bên đường chia.
        return scanStrip(strip, size, best, counter);
    }

    // Chỉ xét đoạn [lo, hi) để không phải sao chép mảng con.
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

                // Dải đã sắp theo y nên đi tiếp chỉ làm độ lệch y tăng hoặc giữ nguyên.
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

        // Lần đầu chưa có cặp nào. Các lần sau chỉ đổi nếu tìm được cặp gần hơn.
        // PairResult tự sắp xếp first/second theo id tăng dần.
        if (best == null || d2 < best.squaredDistance()) {
            return new PairResult(a, b, d2);
        }
        return best;
    }
}
