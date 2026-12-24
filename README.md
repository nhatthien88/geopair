# GeoPair

Tìm cặp điểm gần nhất trên mặt phẳng bằng bốn thuật toán Java: vét cạn, chia để trị, chia để trị cải tiến và lưới băm ngẫu nhiên.

[Báo cáo](docs/report.pdf) · [Số liệu](results/benchmark.csv) · [Đồ thị](plots/output/)

## Chạy demo

Cần JDK 21. Chạy từ thư mục gốc của dự án:

```powershell
.\mvnw.cmd test
java -cp target/classes geopair.demo.CompareAlgorithmsDemo
```

Trên Linux hoặc macOS, dùng `sh mvnw test` thay cho lệnh đầu.

Demo so sánh cả bốn thuật toán trên [10.000 điểm ngẫu nhiên](tests/random/random_n10000_s1.txt).

## Dữ liệu

Dòng đầu ghi số điểm `n`. Mỗi dòng tiếp theo ghi hai tọa độ nguyên `x y` cách nhau bằng dấu cách. Chương trình gán ID từ 0 theo thứ tự đọc.

Trong tên tệp `random_n10000_s1.txt`, `random` là loại dữ liệu, `n10000` là số điểm và `s1` là seed 1.

## Benchmark

Repo có sẵn 90 tệp. Chạy hai lệnh sau để sinh đủ 135 tệp và đo lại trên toàn bộ dữ liệu:

```sh
java -cp target/classes geopair.bench.DataGenerator target/data
java -cp target/classes geopair.bench.BenchmarkRunner target/data results/run.csv 1000000 5000 5
```

Mỗi thuật toán chạy 5 lượt đo, tối đa 1 triệu điểm. Vét cạn dừng ở 5.000 điểm. Dùng tên CSV mới nếu `results/run.csv` đã tồn tại.

## Vẽ đồ thị

Dùng Python 3.10 trở lên:

```sh
python -m pip install -r plots/requirements.txt
python plots/plot.py
```

Mặc định script đọc `results/benchmark.csv`. Để vẽ từ lần đo mới, chạy `python plots/plot.py results/run.csv`. Ảnh trong `plots/output/` sẽ được ghi đè.
