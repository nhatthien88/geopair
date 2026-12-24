package geopair.bench;

import geopair.util.PointFileIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkRunnerTest {
    @Test
    void missingInputStopsBeforeCreatingCsv(@TempDir Path dir) throws IOException {
        Path csv = dir.resolve("runs.csv");
        Path first = DataGenerator.fileFor(dir, DataType.RANDOM, 100, 1);
        PointFileIO.write(first, DataGenerator.generate(DataType.RANDOM, 100, 1));
        IOException error = assertThrows(IOException.class, () ->
                BenchmarkRunner.main(new String[]{dir.toString(), csv.toString(), "100"}));
        assertTrue(error.getMessage().contains("random_n100_s2.txt"));
        assertFalse(Files.exists(csv));
    }

    @Test
    void reproducesSmallInputsAndRecordsOnlyMeasuredRuns(@TempDir Path dir) throws IOException {
        for (var type : DataType.values()) {
            for (int seed : DataGenerator.SEEDS) {
                var file = DataGenerator.fileFor(Path.of("tests"), type, 100, seed);
                assertArrayEquals(DataGenerator.generate(type, 100, seed), PointFileIO.read(file));
            }
        }
        Path csv = dir.resolve("runs.csv");
        BenchmarkRunner.main(new String[]{"tests", csv.toString(), "100", "100", "2"});
        var rows = Files.readAllLines(csv);
        assertEquals(1 + 15 * 4 * 2, rows.size());
        assertEquals(30, rows.stream().filter(r -> r.contains(",RandomizedHashing,")).count());
        for (String row : rows.subList(1, rows.size())) {
            String[] fields = row.split(",");
            assertEquals(9, fields.length);
            assertTrue(fields[4].matches("[12]"));
            if (fields[3].equals("BruteForceClosestPair")) assertEquals("4950", fields[6]);
        }
    }
}
