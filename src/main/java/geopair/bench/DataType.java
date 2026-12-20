package geopair.bench;

import geopair.model.Point;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public enum DataType {

    RANDOM("random") {
        @Override
        Point[] generate(int n, Random random) {
            Point[] points = new Point[n];
            for (int i = 0; i < n; i++) {
                points[i] = new Point(i, randomCoordinate(random), randomCoordinate(random));
            }
            return points;
        }
    },

    VERTICAL("vertical") {
        @Override
        Point[] generate(int n, Random random) {
            Set<Integer> usedY = new HashSet<>();
            Point[] points = new Point[n];
            int i = 0;
            while (i < n) {
                int y = randomCoordinate(random);
                if (usedY.add(y)) {
                    points[i] = new Point(i, 0, y);
                    i++;
                }
            }
            return points;
        }
    },

    HORIZONTAL("horizontal") {
        @Override
        Point[] generate(int n, Random random) {
            if ((long) (n - 1) * HORIZONTAL_STEP > MAX_COORDINATE) {
                throw new IllegalArgumentException("n is too large for horizontal data: " + n);
            }

            int[] xs = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = i * HORIZONTAL_STEP;
            }

            for (int i = n - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int tmp = xs[i];
                xs[i] = xs[j];
                xs[j] = tmp;
            }

            Point[] points = new Point[n];
            for (int i = 0; i < n; i++) {
                points[i] = new Point(i, xs[i], 0);
            }
            return points;
        }
    };

    public static final int MAX_COORDINATE = 1_000_000_000;
    public static final int HORIZONTAL_STEP = 1_000;

    private final String label;

    DataType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    abstract Point[] generate(int n, Random random);

    private static int randomCoordinate(Random random) {
        return random.nextInt(2 * MAX_COORDINATE + 1) - MAX_COORDINATE;
    }
}
