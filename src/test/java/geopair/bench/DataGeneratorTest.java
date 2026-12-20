package geopair.bench;

import geopair.model.Point;
import geopair.util.PointFileIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DataGeneratorTest {

    @Test
    void shouldGenerateSameDataForSameSeed() {
        for (DataType type : DataType.values()) {
            assertArrayEquals(
                    DataGenerator.generate(type, 1_000, 3),
                    DataGenerator.generate(type, 1_000, 3)
            );
        }
    }

    @Test
    void shouldGenerateDifferentDataForDifferentSeeds() {
        assertFalse(Arrays.equals(
                DataGenerator.generate(DataType.RANDOM, 1_000, 1),
                DataGenerator.generate(DataType.RANDOM, 1_000, 2)
        ));
    }

    @Test
    void shouldAssignIdsInOrder() {
        for (DataType type : DataType.values()) {
            Point[] points = DataGenerator.generate(type, 500, 1);
            assertEquals(500, points.length);
            for (int i = 0; i < points.length; i++) {
                assertEquals(i, points[i].id());
            }
        }
    }

    @Test
    void shouldKeepRandomCoordinatesInRange() {
        for (Point p : DataGenerator.generate(DataType.RANDOM, 10_000, 1)) {
            assertTrue(Math.abs(p.x()) <= DataType.MAX_COORDINATE);
            assertTrue(Math.abs(p.y()) <= DataType.MAX_COORDINATE);
        }
    }

    @Test
    void shouldPutVerticalPointsOnOneLineWithDistinctY() {
        Point[] points = DataGenerator.generate(DataType.VERTICAL, 10_000, 1);
        Set<Integer> ys = new HashSet<>();
        for (Point p : points) {
            assertEquals(0, p.x());
            ys.add(p.y());
        }
        assertEquals(points.length, ys.size());
    }

    @Test
    void shouldSpaceHorizontalPointsEvenlyInShuffledOrder() {
        Point[] points = DataGenerator.generate(DataType.HORIZONTAL, 1_000, 1);
        int[] xs = Arrays.stream(points).mapToInt(Point::x).toArray();
        int[] sorted = xs.clone();
        Arrays.sort(sorted);

        for (int i = 0; i < sorted.length; i++) {
            assertEquals(i * DataType.HORIZONTAL_STEP, sorted[i]);
        }
        for (Point p : points) {
            assertEquals(0, p.y());
        }
        assertFalse(Arrays.equals(xs, sorted));
    }

    @Test
    void shouldSupportLargestHorizontalSize() {
        Point[] points = DataGenerator.generate(DataType.HORIZONTAL, 1_000_000, 1);
        int maxX = Arrays.stream(points).mapToInt(Point::x).max().orElseThrow();
        assertTrue(maxX <= DataType.MAX_COORDINATE);
    }

    @Test
    void shouldRejectTooFewPoints() {
        assertThrows(IllegalArgumentException.class,
                () -> DataGenerator.generate(DataType.RANDOM, 1, 1));
    }

    @Test
    void shouldNameFilesByTypeSizeAndSeed() {
        Path file = DataGenerator.fileFor(Path.of("tests"), DataType.RANDOM, 10_000, 3);
        assertEquals(Path.of("tests", "random", "random_n10000_s3.txt"), file);
    }

    @Test
    void shouldWriteAndReadBackSameData(@TempDir Path dir) throws IOException {
        Point[] points = DataGenerator.generate(DataType.RANDOM, 1_000, 2);
        Path file = DataGenerator.fileFor(dir, DataType.RANDOM, 1_000, 2);

        PointFileIO.write(file, points);

        assertArrayEquals(points, PointFileIO.read(file));
    }
}
