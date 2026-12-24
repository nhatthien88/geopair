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

        // Sap xep ban sao de khong lam thay doi thu tu mang ban dau.
        Point[] px = points.clone();

        // Arrays.sort so sanh a voi b. Diem co x nho hon dung truoc.
        // Neu hai diem co cung x thi xet id.
        Arrays.sort(px, (a, b) -> {
            counter.incrementSortComparisons();
            if (a.x() == b.x()) {
                return Integer.compare(a.id(), b.id());
            }
            return Integer.compare(a.x(), b.x());
        });

        return rec(px, 0, px.length, counter);
    }

    // Xet tu vi tri lo den hi - 1. Vi du [0, 4) gom cac vi tri 0, 1, 2, 3.
    private PairResult rec(Point[] px, int lo, int hi, OperationCounter counter) {
        int n = hi - lo;
        if (n <= 3) {
            return bruteForce(px, lo, hi, counter);
        }

        // 1. Chia doi. Diem o vi tri mid thuoc nua phai.
        int mid = lo + n / 2;
        int x0 = px[mid].x();
        PairResult left = rec(px, lo, mid, counter);
        PairResult right = rec(px, mid, hi, counter);

        // 2. Giu cap gan nhat trong hai ket qua vua tim duoc.
        PairResult best = left;
        if (right.squaredDistance() < left.squaredDistance()) {
            best = right;
        }

        // 3. Chi dua vao dai nhung diem du gan duong chia x = x0.
        Point[] strip = new Point[n];
        int size = 0;
        for (int i = lo; i < hi; i++) {
            long dx = (long) px[i].x() - x0;
            if (dx * dx < best.squaredDistance()) {
                strip[size] = px[i];
                size++;
            }
        }

        // 4. Moi lan gop deu sap xep lai cac diem trong dai theo y.
        // Mang co n cho nhung chi co size cho dau tien chua diem.
        Arrays.sort(strip, 0, size, (a, b) -> {
            counter.incrementSortComparisons();
            if (a.y() == b.y()) {
                return Integer.compare(a.id(), b.id());
            }
            return Integer.compare(a.y(), b.y());
        });

        // 5. Kiem tra xem co cap nao gan hon nam o hai ben duong chia.
        return scanStrip(strip, size, best, counter);
    }

    // Chi xet doan [lo, hi) de khong phai sao chep mang con.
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

                // Dai da sap theo y nen di tiep chi lam do lech y tang hoac giu nguyen.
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

        // Lan dau chua co cap nao. Cac lan sau chi doi neu tim duoc cap gan hon.
        if (best == null || d2 < best.squaredDistance()) {
            // Tra ve hai diem theo thu tu id tang dan.
            if (a.id() < b.id()) {
                return new PairResult(a, b, d2);
            }
            return new PairResult(b, a, d2);
        }
        return best;
    }
}
