package geopair.model;

import java.util.Objects;

public record PairResult(
        Point first,
        Point second,
        long squaredDistance
) {
    public PairResult {
        Objects.requireNonNull(first, "Diem thu nhat khong duoc null");
        Objects.requireNonNull(second, "Diem thu hai khong duoc null");
        if (first.id() == second.id()) {
            throw new IllegalArgumentException(
                    "Mot cap phai gom hai diem khac ID"
            );
        }
        if (squaredDistance < 0) {
            throw new IllegalArgumentException(
                    "Binh phuong khoang cach khong duoc am"
            );
        }
    }
}
