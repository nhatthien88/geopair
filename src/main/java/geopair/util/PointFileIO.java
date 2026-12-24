package geopair.util;

import geopair.model.Point;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class PointFileIO {

    private PointFileIO() {
    }

    public static Point[] read(Path file) throws IOException {
        Objects.requireNonNull(file, "Tep khong duoc null");

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("Tep rong: " + file);
            }

            int n = Integer.parseInt(header.trim());
            Point[] points = new Point[n];

            for (int i = 0; i < n; i++) {
                String line = reader.readLine();
                if (line == null) {
                    throw new IOException(
                            "Can " + n + " diem nhung chi doc duoc " + i + " diem trong " + file
                    );
                }
                String[] parts = line.trim().split("\s+");
                points[i] = new Point(
                        i, Integer.parseInt(parts[0]), Integer.parseInt(parts[1])
                );
            }
            return points;
        }
    }

    public static void write(Path file, Point[] points) throws IOException {
        Objects.requireNonNull(file, "Tep khong duoc null");
        Objects.requireNonNull(points, "Mang diem khong duoc null");

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(points.length + "\n");
            for (Point point : points) {
                writer.write(point.x() + " " + point.y() + "\n");
            }
        }
    }
}
