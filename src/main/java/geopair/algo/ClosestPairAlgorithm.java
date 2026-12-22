package geopair.algo;

import geopair.metrics.OperationCounter;
import geopair.model.PairResult;
import geopair.model.Point;

public interface ClosestPairAlgorithm {
    PairResult solve(Point[] points, OperationCounter counter);
    
}
