package geopair.metrics;

public class OperationCounter {
    private long distanceEvaluations;
    private long sortComparisons;

    public void incrementDistanceEvaluations() {
        distanceEvaluations++;
    }

    public void incrementSortComparisons() {
        sortComparisons++;
    }

    public long getDistanceEvaluations() {
        return distanceEvaluations;
    }

    public long getSortComparisons() {
        return sortComparisons;
    }
}
