package geopair.model;

import java.util.Objects;

public record PairResult(
        Point first,
        Point second,
        long squaredDistance
) {
    public PairResult {
        Objects.requireNonNull(first, "First point must not be null");
        Objects.requireNonNull(second, "Second point must not be null");

        if (first.id() == second.id()) {
            throw new IllegalArgumentException(
                    "A pair must contain two distinct points"
            );
        }

        if (squaredDistance < 0) {
            throw new IllegalArgumentException(
                    "Squared distance must not be negative"
            );
        }
    }
}
