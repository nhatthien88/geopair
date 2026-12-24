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
        Objects.requireNonNull(file, "File không được null");

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("File rỗng: " + file);
            }

            int n = Integer.parseInt(header.trim());
            Point[] points = new Point[n];

            for (int i = 0; i < n; i++) {
                String line = reader.readLine();
                if (line == null) {
                    throw new IOException(
                            "Kỳ vọng " + n + " điểm nhưng chỉ đọc được " + i + " điểm trong " + file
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
        Objects.requireNonNull(file, "File không được null");
        Objects.requireNonNull(points, "Mảng điểm không được null");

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
