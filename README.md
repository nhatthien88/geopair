# GeoPair

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)
![JUnit](https://img.shields.io/badge/Test-JUnit_5-25A162?logo=junit5)
![Python](https://img.shields.io/badge/Python-3.10+-3776AB?logo=python&logoColor=white)

Cài đặt và so sánh hiệu năng các thuật toán giải bài toán tìm cặp điểm gần nhất trên mặt phẳng (_Closest Pair of Points_).

[Báo cáo](docs/report.pdf) • [Slide](docs/GeoPair_Slide.pptx) • [Kết quả thực nghiệm](results/benchmark.csv)

## Algorithms

| Thuật toán                  | Độ phức tạp thời gian    | Implementation                                                                                  |
| --------------------------- | ------------------------ | ----------------------------------------------------------------------------------------------- |
| Brute Force                 | O(n²)                    | [BruteForceClosestPair.java](src/main/java/geopair/algo/BruteForceClosestPair.java)             |
| Divide and Conquer          | O(n log² n) khi xấu nhất | [DivideAndConquerClosestPair.java](src/main/java/geopair/algo/DivideAndConquerClosestPair.java) |
| Improved Divide and Conquer | O(n log n) kỳ vọng       | [DivideAndConquer.java](src/main/java/geopair/algo/DivideAndConquer.java)                       |
| Randomized Hashing          | O(n) kỳ vọng             | [RandomizedHashing.java](src/main/java/geopair/algo/RandomizedHashing.java)                     |

## Getting Started

### Requirements

- JDK 21
- Python 3.10+

### Installation

```bash
git clone https://github.com/nhatthien88/geopair.git
cd geopair
```

### Build & Test

Windows (PowerShell):

```powershell
.\mvnw.cmd test
```

Linux / macOS:

```bash
sh mvnw test
```

## Usage

### Run Individual Demos

Demo vét cạn dùng 4 điểm. Ba demo còn lại dùng chung một bộ 8 điểm.

```bash
# Vét cạn
java -cp target/classes geopair.demo.BruteForceDemo

# Chia để trị
java -cp target/classes geopair.demo.DivideAndConquerClosestPairDemo

# Chia để trị cải tiến
java -cp target/classes geopair.demo.DivideAndConquerDemo

# Lưới băm ngẫu nhiên
java -cp target/classes geopair.demo.RandomizedHashingDemo
```

### Compare All Algorithms

Chạy cả bốn thuật toán trên [10.000 điểm ngẫu nhiên](tests/random/random_n10000_s1.txt):

```bash
java -cp target/classes geopair.demo.CompareAlgorithmsDemo
```

### Sample Output

```text
File: random_n10000_s1.txt (n = 10 000)

Giai thuat                Cap gan nhat              d^2    Thoi gian  Tinh k/cach So sanh sap xep
-------------------------------------------------------------------------------------------------
Vet can                   P4502 - P9504  14 836 129 057   233.491 ms   49 995 000               0
Chia de tri O(n log^2 n)  P4502 - P9504  14 836 129 057    21.301 ms       12 985         222 424
Chia de tri O(n log n)    P4502 - P9504  14 836 129 057    31.601 ms       12 985         240 863
Luoi bam O(n) ky vong     P4502 - P9504  14 836 129 057    65.168 ms           13               0

Ket qua d^2 cua ca 4 giai thuat khop nhau.
```

Thời gian thực thi có thể thay đổi giữa các lần chạy.

## Dataset

Bộ dữ liệu gồm 135 tệp với 9 mức kích thước từ 100 đến 1.000.000 điểm. Mỗi mức có 5 seed cho từng loại dữ liệu.

| Dataset      | Mô tả                                             |
| ------------ | ------------------------------------------------- |
| `random`     | Các điểm phân bố ngẫu nhiên                       |
| `vertical`   | Các điểm nằm trên cùng một đường thẳng đứng       |
| `horizontal` | Các điểm cách đều trên cùng một đường thẳng ngang |

### Input Format

```text
4
2 1
4 4
1 2
6 3
```

Dòng đầu tiên ghi số lượng điểm `n`. Mỗi dòng tiếp theo chứa hai tọa độ nguyên `x y`. Chương trình gán ID từ 0 theo thứ tự đọc.

### Generate Dataset

```bash
java -cp target/classes geopair.bench.DataGenerator tests
```

Repository chứa sẵn 90 tệp dữ liệu. Lệnh trên tạo lại đủ 135 tệp với seed cố định và ghi đè các tệp cùng tên.

## Benchmark

Sau khi sinh đủ dữ liệu, chạy lệnh sau với tên CSV chưa tồn tại:

```bash
java -cp target/classes geopair.bench.BenchmarkRunner tests results/run.csv 1000000 5000 5
```

| Parameter          |     Value |
| ------------------ | --------: |
| Maximum input size | 1.000.000 |
| Brute Force limit  |     5.000 |
| Warm-up            |         1 |
| Repetitions        |         5 |
| Total measurements |     2.325 |

### Results

![So sánh bốn thuật toán trên dữ liệu ngẫu nhiên](plots/output/04_comparison.png)

[All charts](plots/output/) • [Raw data](results/benchmark.csv)

### Generate Charts

```bash
python -m pip install -r plots/requirements.txt
python plots/plot.py
```

Script mặc định đọc `results/benchmark.csv`. Để vẽ từ kết quả benchmark mới:

```bash
python plots/plot.py results/run.csv
```

Các ảnh cùng tên trong `plots/output/` sẽ được ghi đè.

## Project Structure

```text
geopair/
├── docs/                   # Báo cáo và slide
├── plots/                  # Script và đồ thị
├── results/                # Số liệu thực nghiệm
├── tests/                  # Dữ liệu đầu vào
├── src/
│   ├── main/java/geopair/
│   │   ├── algo/           # Các thuật toán
│   │   ├── bench/          # Sinh dữ liệu và benchmark
│   │   ├── demo/           # Chương trình demo
│   │   ├── metrics/        # Bộ đếm phép toán
│   │   ├── model/          # Cấu trúc dữ liệu
│   │   └── util/           # Tiện ích
│   └── test/java/          # Unit tests
└── pom.xml
```

## Contributors

| Họ và tên       | MSSV       |
| --------------- | ---------- |
| Trần Nhật Thiên | 2351050169 |
| Nguyễn Bá Thảo  | 2351050166 |
| Nguyễn Thái Học | 2351050048 |
