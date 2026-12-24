package geopair.bench;

import geopair.algo.BruteForceClosestPair;
import geopair.algo.ClosestPairAlgorithm;
import geopair.algo.DivideAndConquerClosestPair;
import geopair.algo.DivideAndConquer;
import geopair.metrics.OperationCounter;
import geopair.model.Point;
import geopair.util.PointFileIO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public final class BenchmarkRunner {
    private static final ClosestPairAlgorithm[] ALGORITHMS = {
            new BruteForceClosestPair(),
            new DivideAndConquerClosestPair(),
            new DivideAndConquer()
    };

    private BenchmarkRunner() {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : "tests");
        Path output = Path.of(args.length > 1 ? args[1] : "results/benchmark.csv");
        int maxN = args.length > 2 ? Integer.parseInt(args[2]) : 1_000_000;
        int bruteLimit = args.length > 3 ? Integer.parseInt(args[3]) : 5_000;
        int repeats = args.length > 4 ? Integer.parseInt(args[4]) : 3;
        if (args.length > 5 || maxN < DataGenerator.SIZES[0] || bruteLimit < 0 || repeats < 1) {
            throw new IllegalArgumentException("BenchmarkRunner [root] [csv] [maxN>=100] [bruteLimit>=0] [repeats>=1]");
        }

        // Kiểm tra đủ tệp trong phạm vi cần đo trước khi tạo CSV.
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
                        // Đọc một lần để các thuật toán chạy trên cùng dữ liệu.
                        Point[] points = PointFileIO.read(file);
                        if (points.length != n) throw new IOException("Sai số điểm trong " + file);
                        long expected = -1;
                        for (var algorithm : ALGORITHMS) {
                            if (algorithm instanceof BruteForceClosestPair && n > bruteLimit) continue;
                            String name = algorithm.getClass().getSimpleName();
                            // Lượt 0 dùng để làm nóng JVM, không ghi vào CSV.
                            for (int run = 0; run <= repeats; run++) {
                                var counter = new OperationCounter();
                                // Chỉ đo solve(), không tính thời gian đọc tệp và ghi CSV.
                                long start = System.nanoTime();
                                var result = algorithm.solve(points, counter);
                                long elapsed = System.nanoTime() - start;
                                // Có thể có nhiều cặp gần nhất, chỉ đối chiếu bình phương khoảng cách.
                                if (expected >= 0 && result.squaredDistance() != expected) {
                                    throw new IllegalStateException("Sai lệch kết quả " + name + " tại " + file);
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
                        System.out.printf(Locale.ROOT, "[%03d/%03d] %-32s DONE %9.2f ms%s%n",
                                ++completed, total, file.getFileName(), (System.nanoTime() - fileStart) / 1e6,
                                n > bruteLimit ? " (bỏ qua vét cạn)" : "");
                    }
                }
            }
        }
        System.out.printf(Locale.ROOT, "Đã đo %d file trong %.2f giây.%nCSV: %s%n",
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
                        throw new IOException("Thiếu hoặc không đọc được tệp: " + file
                                + ". Hãy kiểm tra thư mục dữ liệu hoặc dùng DataGenerator để sinh tệp.");
                    }
                    count++;
                }
            }
        }
        return count;
    }
}
