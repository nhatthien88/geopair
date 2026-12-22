package geopair.algo;

import geopair.model.Point;
import geopair.model.PairResult;
import geopair.metrics.OperationCounter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.util.Random;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class DivideAndConquerTest {

    private DivideAndConquer algorithm;
    private OperationCounter counter;

    // Khoi tao lai truoc moi test.
    // Dam bao cac test doc lap voi nhau,
    // khong bi anh huong boi ket qua dem cua test truoc.
    @BeforeEach
    void setUp() {
        algorithm = new DivideAndConquer();
        counter = new OperationCounter();
    }

    // Ham ho tro tao diem.
    private Point point(int id, int x, int y) {
        return new Point(id, x, y);
    }

    // Ham ho tro kiem tra ket qua.
    // expected la binh phuong khoang cach mong doi.
    private void check(
            Point[] points,
            long expected,
            String message
    ) {
        PairResult result = assertDoesNotThrow(
                () -> algorithm.solve(points, counter),
                message + ": Thuật toán phát sinh ngoại lệ"
        );

        assertNotNull(
                result,
                message + ": Kết quả không được null"
        );

        assertEquals(
                expected,
                result.squaredDistance(),
                message + ": Bình phương khoảng cách không chính xác"
        );
    }

    // ==================================================
    // NHOM 1: KIEM TRA DU LIEU DAU VAO KHONG HOP LE
    // ==================================================

    @Test
    @DisplayName("01. Kiểm tra mảng points bằng null")
    void testNullPoints() {

        // Mảng null không thể sử dụng để tìm cặp điểm.
        // Mong đợi hàm validate phát sinh NullPointerException.

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(null, counter),
                "Lỗi: Thuật toán phải từ chối mảng null"
        );
    }

    @Test
    @DisplayName("02. Kiểm tra counter bằng null")
    void testNullCounter() {

        // Counter được sử dụng để thống kê số phép toán.
        // Nếu counter null thì không thể gọi các hàm đếm.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(points, null),
                "Lỗi: Thuật toán phải từ chối counter null"
        );
    }

    @Test
    @DisplayName("03. Kiểm tra mảng rỗng")
    void testEmptyArray() {

        // Không có điểm nào nên không thể tạo thành một cặp.

        Point[] points = {};

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Lỗi: Thuật toán phải từ chối mảng rỗng"
        );
    }

    @Test
    @DisplayName("04. Kiểm tra mảng chỉ có một điểm")
    void testSinglePoint() {

        // Bài toán yêu cầu ít nhất hai điểm.

        Point[] points = {
                point(1, 2, 3)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Lỗi: Thuật toán phải yêu cầu ít nhất hai điểm"
        );
    }

    @Test
    @DisplayName("05. Kiểm tra phần tử null trong mảng")
    void testNullElement() {

        // Mảng tồn tại nhưng có một phần tử không hợp lệ.

        Point[] points = {
                point(1, 0, 0),
                null,
                point(2, 3, 4)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(points, counter),
                "Lỗi: Thuật toán phải từ chối điểm null"
        );
    }

    // ==================================================
    // NHOM 2: KIEM TRA TRUONG HOP CO SO - BRUTE FORCE
    // ==================================================

    @Test
    @DisplayName("06. Kiểm tra đúng hai điểm")
    void testTwoPoints() {

        // n = 2 nên thuật toán chạy trường hợp cơ sở.
        // Chỉ có duy nhất một cặp điểm.
        //
        // A(0,0), B(3,4)
        // d² = 3² + 4² = 25

        Point[] points = {
                point(1, 0, 0),
                point(2, 3, 4)
        };

        check(points, 25, "Kiểm tra hai điểm");

        // Hai điểm chỉ cần tính khoảng cách đúng một lần.

        assertEquals(
                1L,
                counter.getDistanceEvaluations(),
                "Lỗi: Hai điểm phải có đúng một lần tính khoảng cách"
        );
    }

    @Test
    @DisplayName("07. Kiểm tra đúng ba điểm")
    void testThreePoints() {

        // n = 3 nên vẫn chạy Brute Force.
        //
        // A(0,0), B(1,1), C(10,10)
        // AB² = 2
        // AC² = 200
        // BC² = 162
        //
        // Kết quả mong đợi: 2.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1),
                point(3, 10, 10)
        };

        check(points, 2, "Kiểm tra ba điểm");

        // Số cặp = 3 * (3 - 1) / 2 = 3.

        assertEquals(
                3L,
                counter.getDistanceEvaluations(),
                "Lỗi: Ba điểm phải có đúng ba lần tính khoảng cách"
        );
    }

    // ==================================================
    // NHOM 3: KIEM TRA CHIA DE TRI
    // ==================================================

    @Test
    @DisplayName("08. Kiểm tra bốn điểm")
    void testFourPoints() {

        // n = 4 là trường hợp đầu tiên phải chia để trị.
        //
        // Nửa trái:  (0,0), (1,0)
        // Nửa phải: (10,0), (20,0)
        //
        // Mỗi nửa có hai điểm.
        // Khoảng cách nhỏ nhất bình phương bằng 1.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 0),
                point(3, 10, 0),
                point(4, 20, 0)
        };

        check(points, 1, "Kiểm tra bốn điểm");
    }

    @Test
    @DisplayName("09. Kiểm tra số lượng điểm chẵn")
    void testEvenNumberOfPoints() {

        // n = 8, mid = 4.
        // leftX và rightX đều có bốn phần tử.
        // Kiểm tra kích thước leftY và rightY tương ứng.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 30, 0),
                point(5, 40, 0),
                point(6, 41, 0),
                point(7, 50, 0),
                point(8, 60, 0)
        };

        check(points, 1, "Kiểm tra số điểm chẵn");
    }

    @Test
    @DisplayName("10. Kiểm tra số lượng điểm lẻ")
    void testOddNumberOfPoints() {

        // n = 7, mid = 3.
        //
        // leftX có 3 phần tử.
        // rightX có 4 phần tử.
        //
        // Kiểm tra thuật toán không làm mất điểm,
        // không tạo mảng sai kích thước.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 30, 0),
                point(5, 40, 0),
                point(6, 41, 0),
                point(7, 50, 0)
        };

        check(points, 1, "Kiểm tra số điểm lẻ");
    }

    @Test
    @DisplayName("11. Cặp gần nhất nằm bên trái")
    void testClosestPairOnLeft() {

        // Nửa trái có khoảng cách nhỏ nhất bằng 1.
        // Nửa phải có khoảng cách nhỏ nhất bằng 100.
        //
        // Kiểm tra thuật toán chọn kết quả left.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 0),
                point(3, 10, 0),
                point(4, 20, 0),
                point(5, 30, 0),
                point(6, 40, 0)
        };

        check(points, 1, "Cặp gần nhất bên trái");
    }

    @Test
    @DisplayName("12. Cặp gần nhất nằm bên phải")
    void testClosestPairOnRight() {

        // Nửa trái có khoảng cách nhỏ nhất bằng 100.
        // Nửa phải có khoảng cách nhỏ nhất bằng 1.
        //
        // Kiểm tra thuật toán chọn kết quả right.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 30, 0),
                point(5, 40, 0),
                point(6, 41, 0)
        };

        check(points, 1, "Cặp gần nhất bên phải");
    }

    @Test
    @DisplayName("13. Cặp gần nhất nằm giữa hai nửa")
    void testClosestPairInStrip() {

        // Nửa trái:
        // A(0,0), B(10,0), C(20,0)
        //
        // Nửa phải:
        // D(21,0), E(40,0), F(50,0)
        //
        // Khoảng cách nhỏ nhất của mỗi nửa là 10.
        // Nhưng C và D chỉ cách nhau 1.
        //
        // Nếu không xử lý Strip, thuật toán sẽ trả về 100.
        // Kết quả đúng phải là 1.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 21, 0),
                point(5, 40, 0),
                point(6, 50, 0)
        };

        check(points, 1, "Kiểm tra cặp điểm trong Strip");
    }

    // ==================================================
    // NHOM 4: CAC TRUONG HOP HINH HOC DAC BIET
    // ==================================================

    @Test
    @DisplayName("14. Hai điểm trùng tọa độ")
    void testDuplicateCoordinates() {

        // Hai điểm có ID khác nhau nhưng cùng tọa độ.
        // Khoảng cách giữa chúng bằng 0.
        //
        // Kiểm tra trường hợp hai điểm trùng tọa độ
        // nằm ở hai nửa khác nhau.

        Point[] points = {
                point(1, 0, 0),
                point(2, 5, 5),
                point(3, 5, 5),
                point(4, 10, 10)
        };

        check(points, 0, "Kiểm tra hai điểm trùng tọa độ");
    }

    @Test
    @DisplayName("15. Tất cả điểm trùng tọa độ")
    void testAllPointsIdentical() {

        // Tất cả điểm đều có tọa độ (5,5).
        // ID vẫn phải khác nhau.
        // Mọi cặp điểm đều có khoảng cách bằng 0.

        Point[] points = {
                point(1, 5, 5),
                point(2, 5, 5),
                point(3, 5, 5),
                point(4, 5, 5),
                point(5, 5, 5),
                point(6, 5, 5)
        };

        check(points, 0, "Tất cả điểm trùng tọa độ");
    }

    @Test
    @DisplayName("16. Tất cả điểm có cùng tọa độ X")
    void testSameX() {

        // Tất cả điểm nằm trên cùng đường thẳng đứng.
        //
        // Không thể phân chia chính xác chỉ bằng điều kiện X.
        // Thuật toán phải sử dụng ID để chia leftY và rightY.
        //
        // Hai điểm (5,10) và (5,11) gần nhất.

        Point[] points = {
                point(1, 5, 0),
                point(2, 5, 20),
                point(3, 5, 10),
                point(4, 5, 30),
                point(5, 5, 11),
                point(6, 5, 40)
        };

        check(points, 1, "Kiểm tra tất cả điểm cùng X");
    }

    @Test
    @DisplayName("17. Tất cả điểm có cùng tọa độ Y")
    void testSameY() {

        // Tất cả điểm nằm trên đường thẳng ngang.
        // dy = 0 khi kiểm tra các điểm trong Strip.
        //
        // Hai điểm (10,5) và (11,5) gần nhất.

        Point[] points = {
                point(1, 0, 5),
                point(2, 10, 5),
                point(3, 11, 5),
                point(4, 20, 5),
                point(5, 30, 5),
                point(6, 40, 5)
        };

        check(points, 1, "Kiểm tra tất cả điểm cùng Y");
    }

    @Test
    @DisplayName("18. Kiểm tra tọa độ âm")
    void testNegativeCoordinates() {

        // Tọa độ âm vẫn phải tính khoảng cách chính xác.
        //
        // A(-5,-5), B(-4,-4)
        // d² = 1² + 1² = 2

        Point[] points = {
                point(1, -5, -5),
                point(2, -4, -4),
                point(3, 10, 10),
                point(4, 20, 20)
        };

        check(points, 2, "Kiểm tra tọa độ âm");
    }

    @Test
    @DisplayName("19. Kiểm tra tọa độ lớn")
    void testLargeCoordinates() {

        // Khoảng cách bình phương vượt giới hạn int.
        //
        // dx = 200000
        // dy = 200000
        //
        // d² = 40000000000 + 40000000000
        //    = 80000000000
        //
        // Kết quả phải được lưu bằng long.

        Point[] points = {
                point(1, -100000, -100000),
                point(2, 100000, 100000)
        };

        check(
                points,
                80_000_000_000L,
                "Kiểm tra tọa độ lớn và kiểu long"
        );
    }

    @Test
    @DisplayName("20. Nhiều cặp có cùng khoảng cách nhỏ nhất")
    void testMultipleOptimalPairs() {

        // Bốn điểm tạo thành hình vuông.
        // Bốn cạnh đều có độ dài bằng 1.
        //
        // Thuật toán được phép trả về bất kỳ cặp tối ưu nào.
        // Không bắt buộc phải trả về một cặp cụ thể.

        Point[] points = {
                point(1, 0, 0),
                point(2, 0, 1),
                point(3, 1, 0),
                point(4, 1, 1)
        };

        check(points, 1, "Kiểm tra nhiều cặp tối ưu");
    }

    // ==================================================
    // NHOM 5: KIEM TRA THU TU VA TINH TOAN VEN DU LIEU
    // ==================================================

    @Test
    @DisplayName("21. Dữ liệu đã được sắp xếp")
    void testSortedInput() {

        // Dữ liệu đã tăng dần theo X và Y.
        // Thuật toán vẫn phải trả về kết quả đúng.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1),
                point(3, 10, 10),
                point(4, 20, 20),
                point(5, 30, 30)
        };

        check(points, 2, "Kiểm tra dữ liệu đã sắp xếp");
    }

    @Test
    @DisplayName("22. Dữ liệu có thứ tự đảo ngược")
    void testReverseInput() {

        // Dữ liệu được sắp xếp giảm dần.
        // Hàm solve phải sắp xếp lại chính xác.

        Point[] points = {
                point(5, 30, 30),
                point(4, 20, 20),
                point(3, 10, 10),
                point(2, 1, 1),
                point(1, 0, 0)
        };

        check(points, 2, "Kiểm tra dữ liệu đảo ngược");
    }

    @Test
    @DisplayName("23. Không làm thay đổi mảng ban đầu")
    void testOriginalArrayUnchanged() {

        // solve() sử dụng points.clone().
        // Do đó, thứ tự của mảng gốc phải được giữ nguyên
        // sau khi thuật toán sắp xếp px và py.

        Point[] points = {
                point(1, 30, 10),
                point(2, 0, 0),
                point(3, 20, 20),
                point(4, 1, 1)
        };

        Point[] original = points.clone();

        check(points, 2, "Kiểm tra mảng ban đầu");

        assertArrayEquals(
                original,
                points,
                "Lỗi: Thuật toán đã làm thay đổi mảng đầu vào"
        );
    }

    // ==================================================
    // NHOM 6: KIEM TRA DEM PHEP TOAN
    // ==================================================

    @Test
    @DisplayName("24. Kiểm tra OperationCounter")
    void testOperationCounter() {

        // Kiểm tra thuật toán thực sự cập nhật:
        // 1. Số lần so sánh khi sắp xếp.
        // 2. Số lần tính khoảng cách.

        Point[] points = {
                point(1, 30, 30),
                point(2, 0, 0),
                point(3, 20, 20),
                point(4, 1, 1),
                point(5, 10, 10)
        };

        check(points, 2, "Kiểm tra bộ đếm phép toán");

        assertTrue(
                counter.getSortComparisons() > 0,
                "Lỗi: Không ghi nhận số lần so sánh khi sắp xếp"
        );

        assertTrue(
                counter.getDistanceEvaluations() > 0,
                "Lỗi: Không ghi nhận số lần tính khoảng cách"
        );
    }
    // ==================================================
    // NHOM 8: KIEM TRA DU LIEU LON
    // ==================================================

    @Test
    @DisplayName("26. Kiểm tra với 100.000 điểm")
    void testLargeDataset() {

        // Tạo 100.000 điểm trên đường thẳng ngang.
        // Hai điểm liên tiếp cách nhau đúng 10 đơn vị.
        //
        // Khoảng cách nhỏ nhất bình phương = 100.
        //
        // Xáo trộn dữ liệu để kiểm tra cả bước sắp xếp.

        int n = 100_000;

        Point[] points = new Point[n];

        for (int i = 0; i < n; i++) {
            points[i] = point(i + 1, i * 10, 0);
        }

        Collections.shuffle(
                Arrays.asList(points),
                new Random(42)
        );

        long start = System.nanoTime();

        check(points, 100, "Kiểm tra 100.000 điểm");

        long end = System.nanoTime();

        double milliseconds =
                (end - start) / 1_000_000.0;

        System.out.println("\n===== KẾT QUẢ DỮ LIỆU LỚN =====");

        System.out.println("Số điểm: " + n);

        System.out.printf(
                "Thời gian thực thi: %.3f ms%n",
                milliseconds
        );

        System.out.println(
                "Số lần tính khoảng cách: "
                        + counter.getDistanceEvaluations()
        );

        System.out.println(
                "Số lần so sánh khi sắp xếp: "
                        + counter.getSortComparisons()
        );

        System.out.println("Kết quả: Thành công");
    }

    // ==================================================
    // NHOM 9: PHAT HIEN LOI TIEM AN
    // ==================================================

    @Test
    @DisplayName("27. Phát hiện lỗi khi ID bị trùng")
    void testDuplicateIds() {

        // Thuật toán dùng HashSet<Integer> để xác định
        // điểm thuộc nửa trái hay nửa phải.
        //
        // Nếu hai điểm ở hai nửa có cùng ID,
        // thuật toán có thể đưa cả hai vào leftY.
        //
        // Với phiên bản sử dụng mảng cố định,
        // điều này có thể gây ArrayIndexOutOfBoundsException.
        //
        // Test yêu cầu thuật toán từ chối dữ liệu
        // bằng IllegalArgumentException thay vì lỗi mảng.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(1, 20, 0),
                point(3, 30, 0)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Lỗi: ID trùng phải được phát hiện khi validate"
        );
    }

    @Test
    @DisplayName("28. Phát hiện tràn số khi tọa độ cực lớn")
    void testDistanceOverflow() {

        // int có phạm vi:
        // -2147483648 đến 2147483647.
        //
        // Hiệu giữa hai giá trị cực trị là 4294967295.
        //
        // Bình phương hiệu này vượt Long.MAX_VALUE.
        //
        // Nếu thuật toán không kiểm tra tràn số,
        // kết quả khoảng cách có thể bị âm.
        //
        // Test yêu cầu thuật toán phát hiện và từ chối
        // phép tính không thể biểu diễn bằng long.

        Point[] points = {
                point(1, Integer.MIN_VALUE, 0),
                point(2, Integer.MAX_VALUE, 0)
        };

        assertThrows(
                ArithmeticException.class,
                () -> algorithm.solve(points, counter),
                "Lỗi: Thuật toán chưa phát hiện tràn số long"
        );
    }
}