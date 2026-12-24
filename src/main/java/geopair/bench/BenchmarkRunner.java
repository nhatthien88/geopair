package geopair.bench;

import geopair.algo.BruteForceClosestPair;
import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.algo.DivideAndConquer;
import geopair.algo.RandomizedHashing;
import geopair.metrics.OperationCounter;
import geopair.model.Point;
import geopair.util.PointFileIO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class BenchmarkRunner {
    private static ClosestPairAlgorithm[] algorithms(long shuffleSeed) {
        return new ClosestPairAlgorithm[]{
                new BruteForceClosestPair(),
                new DivideAndConquerClosestPair(),
                new DivideAndConquer(),
                new RandomizedHashing(shuffleSeed)
        };
    }

    private BenchmarkRunner() {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : "tests");
        Path output = Path.of(args.length > 1 ? args[1] : "results/benchmark.csv");
        int maxN = args.length > 2 ? Integer.parseInt(args[2]) : 1_000_000;
        int bruteLimit = args.length > 3 ? Integer.parseInt(args[3]) : 5_000;
        int repeats = args.length > 4 ? Integer.parseInt(args[4]) : 5;
        if (args.length > 5 || maxN < DataGenerator.SIZES[0] || bruteLimit < 0 || repeats < 1) {
            throw new IllegalArgumentException("BenchmarkRunner [thu_muc] [tep_csv] [n_toi_da>=100] [gioi_han_vet_can>=0] [so_lan_do>=1]");
        }
        // Kiem tra du tep trong pham vi can do truoc khi tao CSV.
        int total = checkInputFiles(root, maxN);
        int completed = 0;
        long started = System.nanoTime();
        Files.createDirectories(output.toAbsolutePath().getParent());
        try (var writer = Files.newBufferedWriter(output, StandardOpenOption.CREATE_NEW)) {
            writer.write("type,n,seed,algorithm,run,time_ms,distance_evaluations,sort_comparisons,squared_distance\n");
            for (DataType type : DataType.values()) {
                for (int n : DataGenerator.SIZES) {
                    if (n > maxN) continue;
                    for (int seed : DataGenerator.SEEDS) {
                        long fileStart = System.nanoTime();
                        Path file = DataGenerator.fileFor(root, type, n, seed);
                        // Doc mot lan de cac thuat toan chay tren cung du lieu.
                        Point[] points = PointFileIO.read(file);
                        if (points.length != n) throw new IOException("Sai so diem trong " + file);
                        long expected = -1;
                        // Moi tep co mot chuoi xao tron rieng, gom ca luot lam nong.
                        long shuffleSeed = 31L * (31L * type.ordinal() + n) + seed;
                        for (var algorithm : algorithms(shuffleSeed)) {
                            if (algorithm instanceof BruteForceClosestPair && n > bruteLimit) continue;
                            String name = algorithm.getClass().getSimpleName();
                            // Luot 0 dung de lam nong JVM, khong ghi vao CSV.
                            for (int run = 0; run <= repeats; run++) {
                                var counter = new OperationCounter();
                                // Chi do solve(), khong tinh thoi gian doc tep va ghi CSV.
                                long start = System.nanoTime();
                                var result = algorithm.solve(points, counter);
                                long elapsed = System.nanoTime() - start;
                                // Co the co nhieu cap gan nhat, chi doi chieu binh phuong khoang cach.
                                if (expected >= 0 && result.squaredDistance() != expected) {
                                    throw new IllegalStateException("Sai lech ket qua " + name + " tai " + file);
                                }
                                expected = result.squaredDistance();
                                if (run > 0) {
                                    writer.write(String.format(Locale.ROOT, "%s,%d,%d,%s,%d,%.6f,%d,%d,%d%n",
                                            type.label(), n, seed, name, run, elapsed / 1e6,
                                            counter.getDistanceEvaluations(), counter.getSortComparisons(), expected));
                                }
                            }
                        }
                        writer.flush();
                        System.out.printf(Locale.ROOT, "[%03d/%03d] %-32s XONG %9.2f ms%s%n",
                                ++completed, total, file.getFileName(), (System.nanoTime() - fileStart) / 1e6,
                                n > bruteLimit ? " (bo qua vet can)" : "");
                    }
                }
            }
        }
        System.out.printf(Locale.ROOT, "Da do %d file trong %.2f giay.%nCSV: %s%n",
                completed, (System.nanoTime() - started) / 1e9, output.toAbsolutePath());
    }

    private static int checkInputFiles(Path root, int maxN) throws IOException {
        int count = 0;
        for (DataType type : DataType.values()) {
            for (int n : DataGenerator.SIZES) {
                if (n > maxN) continue;
                for (int seed : DataGenerator.SEEDS) {
                    Path file = DataGenerator.fileFor(root, type, n, seed);
                    if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
                        throw new IOException("Thieu hoac khong doc duoc tep: " + file
                                + ". Hay kiem tra thu muc du lieu hoac dung DataGenerator de sinh tep.");
                    }
                    count++;
                }
            }
        }
        return count;
    }
}
