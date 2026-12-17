package geopair.algo;

import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;
import geopair.util.ClosestPairInput;
import geopair.util.Distance;


public final class BruteForceClosestPair implements ClosestPairAlgorithm{
    @Override
    public PairResult solve(Point[] points, OperationCounter counter) {
        ClosestPairInput.validate(points, counter);

        Point bestFirst = points[0];
        Point bestSecond = points[1];
        long bestSquaredDistance = Long.MAX_VALUE;

        for (int i = 0; i < points.length - 1; i++) {
            for (int j = i + 1; j < points.length; j++) {
                long squaredDistance = Distance.squared(
                        points[i], points[j]
                );
                counter.incrementDistanceEvaluations();

                if (squaredDistance < bestSquaredDistance) {
                    bestSquaredDistance = squaredDistance;
                    bestFirst = points[i];
                    bestSecond = points[j];
                }
            }
        }
        return new PairResult(
                bestFirst, bestSecond, bestSquaredDistance
        );
    }
}
