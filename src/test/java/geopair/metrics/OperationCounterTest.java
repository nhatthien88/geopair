package geopair.metrics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OperationCounterTest {

    @Test
    void shouldInitializeCountersToZero() {
        OperationCounter counter = new OperationCounter();

        assertEquals(0L, counter.getDistanceEvaluations());
        assertEquals(0L, counter.getSortComparisons());
    }

    @Test
    void shouldCountDistanceEvaluations() {
        OperationCounter counter = new OperationCounter();

        counter.incrementDistanceEvaluations();
        counter.incrementDistanceEvaluations();
        counter.incrementDistanceEvaluations();

        assertEquals(3L, counter.getDistanceEvaluations());
        assertEquals(0L, counter.getSortComparisons());
    }

    @Test
    void shouldCountSortComparisons() {
        OperationCounter counter = new OperationCounter();

        counter.incrementSortComparisons();
        counter.incrementSortComparisons();

        assertEquals(2L, counter.getSortComparisons());
        assertEquals(0L, counter.getDistanceEvaluations());
    }
}
