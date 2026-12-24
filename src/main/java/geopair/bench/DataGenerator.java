package geopair.bench;

import geopair.model.Point;
import geopair.util.PointFileIO;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

public final class DataGenerator {

    public static final int[] SIZES = {
            100, 500, 1_000, 5_000, 10_000, 50_000, 100_000, 500_000, 1_000_000
    };
    public static final int[] SEEDS = {1, 2, 3, 4, 5};

    private DataGenerator() {
    }

    public static Point[] generate(DataType type, int n, int seed) {
        Objects.requireNonNull(type, "Loai du lieu khong duoc null");
        if (n < 2) {
            throw new IllegalArgumentException("Can it nhat hai diem");
        }
        return type.generate(n, new Random(Objects.hash(type.label(), n, seed)));
    }

    public static Path fileFor(Path root, DataType type, int n, int seed) {
        String name = type.label() + "_n" + n + "_s" + seed + ".txt";
        return root.resolve(type.label()).resolve(name);
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(args.length > 0 ? args[0] : "tests");
        int maxN = args.length > 1 ? Integer.parseInt(args[1]) : Integer.MAX_VALUE;
        int files = 0;

        for (DataType type : DataType.values()) {
            for (int n : SIZES) {
                if (n > maxN) {
                    continue;
                }
                for (int seed : SEEDS) {
                    PointFileIO.write(fileFor(root, type, n, seed), generate(type, n, seed));
                    files++;
                }
                System.out.printf("%-10s n = %,9d  (%d gia tri khoi tao)%n", type.label(), n, SEEDS.length);
            }
        }
        System.out.printf("Da sinh %d tep trong %s%n", files, root.toAbsolutePath());
    }
}
