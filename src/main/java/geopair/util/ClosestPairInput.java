package geopair.util;

import geopair.metrics.OperationCounter;
import geopair.model.Point;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class ClosestPairInput {
    private ClosestPairInput(){

    }

    public static void validate(Point[] points, OperationCounter counter){
        Objects.requireNonNull(points, "Points must not be null");
        Objects.requireNonNull(counter, "Counter must not be null");

        if(points.length < 2){
            throw new IllegalArgumentException("At least two points are required");
        }

        Set<Integer> ids = new HashSet<>();
        for (Point point : points) {
            Objects.requireNonNull(point, "Points must not be null");
            if (!ids.add(point.id())) {
                throw new IllegalArgumentException("Point IDs must be unique");
            }
        }
    }
}
