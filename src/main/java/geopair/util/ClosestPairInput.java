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
        Objects.requireNonNull(points, "Mang diem khong duoc null");
        Objects.requireNonNull(counter, "Bo dem khong duoc null");

        if(points.length < 2){
            throw new IllegalArgumentException("Can it nhat hai diem");
        }

        Set<Integer> ids = new HashSet<>();
        for (Point point : points) {
            Objects.requireNonNull(point, "Diem khong duoc null");
            if (!ids.add(point.id())) {
                throw new IllegalArgumentException("ID cua cac diem phai khac nhau");
            }
        }
    }
}
