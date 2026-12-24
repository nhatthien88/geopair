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
        assertEquals(1 + 15 * 3 * 2, rows.size());
        for (String row : rows.subList(1, rows.size())) {
            String[] fields = row.split(",");
            assertEquals(9, fields.length);
            assertTrue(fields[4].matches("[12]"));
            if (fields[3].equals("BruteForceClosestPair")) assertEquals("4950", fields[6]);
        }
    }
}
