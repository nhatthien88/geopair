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
                message + ": Thuat toan phat sinh ngoai le"
        );

        assertNotNull(
                result,
                message + ": Ket qua khong duoc null"
        );

        assertEquals(
                expected,
                result.squaredDistance(),
                message + ": Binh phuong khoang cach khong chinh xac"
        );
    }

    // ==================================================
    // NHOM 1: KIEM TRA DU LIEU DAU VAO KHONG HOP LE
    // ==================================================

    @Test
    @DisplayName("01. Kiem tra mang points bang null")
    void testNullPoints() {

        // Mang null khong the su dung de tim cap diem.
        // Mong doi ham validate phat sinh NullPointerException.

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(null, counter),
                "Loi: Thuat toan phai tu choi mang null"
        );
    }

    @Test
    @DisplayName("02. Kiem tra counter bang null")
    void testNullCounter() {

        // Counter duoc su dung de thong ke so phep toan.
        // Neu counter null thi khong the goi cac ham dem.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(points, null),
                "Loi: Thuat toan phai tu choi counter null"
        );
    }

    @Test
    @DisplayName("03. Kiem tra mang rong")
    void testEmptyArray() {

        // Khong co diem nao nen khong the tao thanh mot cap.

        Point[] points = {};

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Loi: Thuat toan phai tu choi mang rong"
        );
    }

    @Test
    @DisplayName("04. Kiem tra mang chi co mot diem")
    void testSinglePoint() {

        // Bai toan yeu cau it nhat hai diem.

        Point[] points = {
                point(1, 2, 3)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Loi: Thuat toan phai yeu cau it nhat hai diem"
        );
    }

    @Test
    @DisplayName("05. Kiem tra phan tu null trong mang")
    void testNullElement() {

        // Mang ton tai nhung co mot phan tu khong hop le.

        Point[] points = {
                point(1, 0, 0),
                null,
                point(2, 3, 4)
        };

        assertThrows(
                NullPointerException.class,
                () -> algorithm.solve(points, counter),
                "Loi: Thuat toan phai tu choi diem null"
        );
    }

    // ==================================================
    // NHOM 2: KIEM TRA TRUONG HOP CO SO - BRUTE FORCE
    // ==================================================

    @Test
    @DisplayName("06. Kiem tra dung hai diem")
    void testTwoPoints() {

        // n = 2 nen thuat toan chay truong hop co so.
        // Chi co duy nhat mot cap diem.
        //
        // A(0,0), B(3,4)
        // d^2 = 3² + 4² = 25

        Point[] points = {
                point(1, 0, 0),
                point(2, 3, 4)
        };

        check(points, 25, "Kiem tra hai diem");

        // Hai diem chi can tinh khoang cach dung mot lan.

        assertEquals(
                1L,
                counter.getDistanceEvaluations(),
                "Loi: Hai diem phai co dung mot lan tinh khoang cach"
        );
    }

    @Test
    @DisplayName("07. Kiem tra dung ba diem")
    void testThreePoints() {

        // n = 3 nen van chay Brute Force.
        //
        // A(0,0), B(1,1), C(10,10)
        // AB² = 2
        // AC² = 200
        // BC² = 162
        //
        // Ket qua mong doi: 2.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1),
                point(3, 10, 10)
        };

        check(points, 2, "Kiem tra ba diem");

        // So cap = 3 * (3 - 1) / 2 = 3.

        assertEquals(
                3L,
                counter.getDistanceEvaluations(),
                "Loi: Ba diem phai co dung ba lan tinh khoang cach"
        );
    }

    // ==================================================
    // NHOM 3: KIEM TRA CHIA DE TRI
    // ==================================================

    @Test
    @DisplayName("08. Kiem tra bon diem")
    void testFourPoints() {

        // n = 4 la truong hop dau tien phai chia de tri.
        //
        // Nua trai:  (0,0), (1,0)
        // Nua phai: (10,0), (20,0)
        //
        // Moi nua co hai diem.
        // Khoang cach nho nhat binh phuong bang 1.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 0),
                point(3, 10, 0),
                point(4, 20, 0)
        };

        check(points, 1, "Kiem tra bon diem");
    }

    @Test
    @DisplayName("09. Kiem tra so luong diem chan")
    void testEvenNumberOfPoints() {

        // n = 8, mid = 4.
        // leftX va rightX deu co bon phan tu.
        // Kiem tra kich thuoc leftY va rightY tuong ung.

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

        check(points, 1, "Kiem tra so diem chan");
    }

    @Test
    @DisplayName("10. Kiem tra so luong diem le")
    void testOddNumberOfPoints() {

        // n = 7, mid = 3.
        //
        // leftX co 3 phan tu.
        // rightX co 4 phan tu.
        //
        // Kiem tra thuat toan khong lam mat diem,
        // khong tao mang sai kich thuoc.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 30, 0),
                point(5, 40, 0),
                point(6, 41, 0),
                point(7, 50, 0)
        };

        check(points, 1, "Kiem tra so diem le");
    }

    @Test
    @DisplayName("11. Cap gan nhat nam ben trai")
    void testClosestPairOnLeft() {

        // Nua trai co khoang cach nho nhat bang 1.
        // Nua phai co khoang cach nho nhat bang 100.
        //
        // Kiem tra thuat toan chon ket qua left.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 0),
                point(3, 10, 0),
                point(4, 20, 0),
                point(5, 30, 0),
                point(6, 40, 0)
        };

        check(points, 1, "Cap gan nhat ben trai");
    }

    @Test
    @DisplayName("12. Cap gan nhat nam ben phai")
    void testClosestPairOnRight() {

        // Nua trai co khoang cach nho nhat bang 100.
        // Nua phai co khoang cach nho nhat bang 1.
        //
        // Kiem tra thuat toan chon ket qua right.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 30, 0),
                point(5, 40, 0),
                point(6, 41, 0)
        };

        check(points, 1, "Cap gan nhat ben phai");
    }

    @Test
    @DisplayName("13. Cap gan nhat nam giua hai nua")
    void testClosestPairInStrip() {

        // Nua trai:
        // A(0,0), B(10,0), C(20,0)
        //
        // Nua phai:
        // D(21,0), E(40,0), F(50,0)
        //
        // Khoang cach nho nhat cua moi nua la 10.
        // Nhung C va D chi cach nhau 1.
        //
        // Neu khong xu ly Strip, thuat toan se tra ve 100.
        // Ket qua dung phai la 1.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(3, 20, 0),
                point(4, 21, 0),
                point(5, 40, 0),
                point(6, 50, 0)
        };

        check(points, 1, "Kiem tra cap diem trong Strip");
    }

    // ==================================================
    // NHOM 4: CAC TRUONG HOP HINH HOC DAC BIET
    // ==================================================

    @Test
    @DisplayName("14. Hai diem trung toa do")
    void testDuplicateCoordinates() {

        // Hai diem co ID khac nhau nhung cung toa do.
        // Khoang cach giua chung bang 0.
        //
        // Kiem tra truong hop hai diem trung toa do
        // nam o hai nua khac nhau.

        Point[] points = {
                point(1, 0, 0),
                point(2, 5, 5),
                point(3, 5, 5),
                point(4, 10, 10)
        };

        check(points, 0, "Kiem tra hai diem trung toa do");
    }

    @Test
    @DisplayName("15. Tat ca diem trung toa do")
    void testAllPointsIdentical() {

        // Tat ca diem deu co toa do (5,5).
        // ID van phai khac nhau.
        // Moi cap diem deu co khoang cach bang 0.

        Point[] points = {
                point(1, 5, 5),
                point(2, 5, 5),
                point(3, 5, 5),
                point(4, 5, 5),
                point(5, 5, 5),
                point(6, 5, 5)
        };

        check(points, 0, "Tat ca diem trung toa do");
    }

    @Test
    @DisplayName("16. Tat ca diem co cung toa do X")
    void testSameX() {

        // Tat ca diem nam tren cung duong thang dung.
        //
        // Khong the phan chia chinh xac chi bang dieu kien X.
        // Thuat toan phai su dung ID de chia leftY va rightY.
        //
        // Hai diem (5,10) va (5,11) gan nhat.

        Point[] points = {
                point(1, 5, 0),
                point(2, 5, 20),
                point(3, 5, 10),
                point(4, 5, 30),
                point(5, 5, 11),
                point(6, 5, 40)
        };

        check(points, 1, "Kiem tra tat ca diem cung X");
    }

    @Test
    @DisplayName("17. Tat ca diem co cung toa do Y")
    void testSameY() {

        // Tat ca diem nam tren duong thang ngang.
        // dy = 0 khi kiem tra cac diem trong Strip.
        //
        // Hai diem (10,5) va (11,5) gan nhat.

        Point[] points = {
                point(1, 0, 5),
                point(2, 10, 5),
                point(3, 11, 5),
                point(4, 20, 5),
                point(5, 30, 5),
                point(6, 40, 5)
        };

        check(points, 1, "Kiem tra tat ca diem cung Y");
    }

    @Test
    @DisplayName("18. Kiem tra toa do am")
    void testNegativeCoordinates() {

        // Toa do am van phai tinh khoang cach chinh xac.
        //
        // A(-5,-5), B(-4,-4)
        // d^2 = 1² + 1² = 2

        Point[] points = {
                point(1, -5, -5),
                point(2, -4, -4),
                point(3, 10, 10),
                point(4, 20, 20)
        };

        check(points, 2, "Kiem tra toa do am");
    }

    @Test
    @DisplayName("19. Kiem tra toa do lon")
    void testLargeCoordinates() {

        // Khoang cach binh phuong vuot gioi han int.
        //
        // dx = 200000
        // dy = 200000
        //
        // d^2 = 40000000000 + 40000000000
        //    = 80000000000
        //
        // Ket qua phai duoc luu bang long.

        Point[] points = {
                point(1, -100000, -100000),
                point(2, 100000, 100000)
        };

        check(
                points,
                80_000_000_000L,
                "Kiem tra toa do lon va kieu long"
        );
    }

    @Test
    @DisplayName("20. Nhieu cap co cung khoang cach nho nhat")
    void testMultipleOptimalPairs() {

        // Bon diem tao thanh hinh vuong.
        // Bon canh deu co do dai bang 1.
        //
        // Thuat toan duoc phep tra ve bat ky cap toi uu nao.
        // Khong bat buoc phai tra ve mot cap cu the.

        Point[] points = {
                point(1, 0, 0),
                point(2, 0, 1),
                point(3, 1, 0),
                point(4, 1, 1)
        };

        check(points, 1, "Kiem tra nhieu cap toi uu");
    }

    // ==================================================
    // NHOM 5: KIEM TRA THU TU VA TINH TOAN VEN DU LIEU
    // ==================================================

    @Test
    @DisplayName("21. Du lieu da duoc sap xep")
    void testSortedInput() {

        // Du lieu da tang dan theo X va Y.
        // Thuat toan van phai tra ve ket qua dung.

        Point[] points = {
                point(1, 0, 0),
                point(2, 1, 1),
                point(3, 10, 10),
                point(4, 20, 20),
                point(5, 30, 30)
        };

        check(points, 2, "Kiem tra du lieu da sap xep");
    }

    @Test
    @DisplayName("22. Du lieu co thu tu dao nguoc")
    void testReverseInput() {

        // Du lieu duoc sap xep giam dan.
        // Ham solve phai sap xep lai chinh xac.

        Point[] points = {
                point(5, 30, 30),
                point(4, 20, 20),
                point(3, 10, 10),
                point(2, 1, 1),
                point(1, 0, 0)
        };

        check(points, 2, "Kiem tra du lieu dao nguoc");
    }

    @Test
    @DisplayName("23. Khong lam thay doi mang ban dau")
    void testOriginalArrayUnchanged() {

        // solve() su dung points.clone().
        // Do do, thu tu cua mang goc phai duoc giu nguyen
        // sau khi thuat toan sap xep px va py.

        Point[] points = {
                point(1, 30, 10),
                point(2, 0, 0),
                point(3, 20, 20),
                point(4, 1, 1)
        };

        Point[] original = points.clone();

        check(points, 2, "Kiem tra mang ban dau");

        assertArrayEquals(
                original,
                points,
                "Loi: Thuat toan da lam thay doi mang dau vao"
        );
    }

    // ==================================================
    // NHOM 6: KIEM TRA DEM PHEP TOAN
    // ==================================================

    @Test
    @DisplayName("24. Kiem tra OperationCounter")
    void testOperationCounter() {

        // Kiem tra thuat toan thuc su cap nhat:
        // 1. So lan so sanh khi sap xep.
        // 2. So lan tinh khoang cach.

        Point[] points = {
                point(1, 30, 30),
                point(2, 0, 0),
                point(3, 20, 20),
                point(4, 1, 1),
                point(5, 10, 10)
        };

        check(points, 2, "Kiem tra bo dem phep toan");

        assertTrue(
                counter.getSortComparisons() > 0,
                "Loi: Khong ghi nhan so lan so sanh khi sap xep"
        );

        assertTrue(
                counter.getDistanceEvaluations() > 0,
                "Loi: Khong ghi nhan so lan tinh khoang cach"
        );
    }
    // ==================================================
    // NHOM 8: KIEM TRA DU LIEU LON
    // ==================================================

    @Test
    @DisplayName("26. Kiem tra voi 100.000 diem")
    void testLargeDataset() {

        // Tao 100.000 diem tren duong thang ngang.
        // Hai diem lien tiep cach nhau dung 10 don vi.
        //
        // Khoang cach nho nhat binh phuong = 100.
        //
        // Xao tron du lieu de kiem tra ca buoc sap xep.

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

        check(points, 100, "Kiem tra 100.000 diem");

        long end = System.nanoTime();

        double milliseconds =
                (end - start) / 1_000_000.0;

        System.out.println("\n===== KET QUA DU LIEU LON =====");

        System.out.println("So diem: " + n);

        System.out.printf(
                "Thoi gian thuc thi: %.3f ms%n",
                milliseconds
        );

        System.out.println(
                "So lan tinh khoang cach: "
                        + counter.getDistanceEvaluations()
        );

        System.out.println(
                "So lan so sanh khi sap xep: "
                        + counter.getSortComparisons()
        );

        System.out.println("Ket qua: Thanh cong");
    }

    // ==================================================
    // NHOM 9: PHAT HIEN LOI TIEM AN
    // ==================================================

    @Test
    @DisplayName("27. Phat hien loi khi ID bi trung")
    void testDuplicateIds() {

        // Thuat toan dung HashSet<Integer> de xac dinh
        // diem thuoc nua trai hay nua phai.
        //
        // Neu hai diem o hai nua co cung ID,
        // thuat toan co the dua ca hai vao leftY.
        //
        // Voi phien ban su dung mang co dinh,
        // dieu nay co the gay ArrayIndexOutOfBoundsException.
        //
        // Test yeu cau thuat toan tu choi du lieu
        // bang IllegalArgumentException thay vi loi mang.

        Point[] points = {
                point(1, 0, 0),
                point(2, 10, 0),
                point(1, 20, 0),
                point(3, 30, 0)
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> algorithm.solve(points, counter),
                "Loi: ID trung phai duoc phat hien khi validate"
        );
    }

    @Test
    @DisplayName("28. Phat hien tran so khi toa do cuc lon")
    void testDistanceOverflow() {

        // int co pham vi:
        // -2147483648 den 2147483647.
        //
        // Hieu giua hai gia tri cuc tri la 4294967295.
        //
        // Binh phuong hieu nay vuot Long.MAX_VALUE.
        //
        // Neu thuat toan khong kiem tra tran so,
        // ket qua khoang cach co the bi am.
        //
        // Test yeu cau thuat toan phat hien va tu choi
        // phep tinh khong the bieu dien bang long.

        Point[] points = {
                point(1, Integer.MIN_VALUE, 0),
                point(2, Integer.MAX_VALUE, 0)
        };

        assertThrows(
                ArithmeticException.class,
                () -> algorithm.solve(points, counter),
                "Loi: Thuat toan chua phat hien tran so long"
        );
    }
}