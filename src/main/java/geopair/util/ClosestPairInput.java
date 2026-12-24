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
        Objects.requireNonNull(points, "Mảng điểm không được null");
        Objects.requireNonNull(counter, "Bộ đếm không được null");

        if(points.length < 2){
            throw new IllegalArgumentException("Cần ít nhất hai điểm");
        }

        Set<Integer> ids = new HashSet<>();
        for(Point point : points){
            Objects.requireNonNull(point, "Phần tử điểm không được null");
            if (!ids.add(point.id())) {
                throw new IllegalArgumentException("ID của các điểm phải khác nhau");
            }
        }
    }
}
