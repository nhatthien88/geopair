package geopair.model;

import java.util.Objects;

public record PairResult(
        Point first,
        Point second,
        long squaredDistance
) {
    public PairResult {
        Objects.requireNonNull(first, "Điểm thứ nhất không được null");
        Objects.requireNonNull(second, "Điểm thứ hai không được null");

        if (first.id() == second.id()) {
            throw new IllegalArgumentException(
                    "Một cặp phải gồm hai điểm khác nhau"
            );
        }

        // Luôn trả first/second theo thứ tự id tăng dần
        // để mọi thuật toán cho kết quả nhất quán.
        if (first.id() > second.id()) {
            Point tmp = first;
            first = second;
            second = tmp;
        }

        if (squaredDistance < 0) {
            throw new IllegalArgumentException(
                    "Bình phương khoảng cách không được âm"
            );
        }
    }
}
