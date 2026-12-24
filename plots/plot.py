import sys
from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

# Moi diem tren do thi la trung vi cua 5 seed × 5 lan do.
folder = Path(__file__).resolve().parent
output = folder / "output"
output.mkdir(exist_ok=True)
csv_path = Path(sys.argv[1]) if len(sys.argv) > 1 else folder.parent / "results/benchmark.csv"
raw = pd.read_csv(csv_path)
data = raw.groupby(["algorithm", "type", "n"], as_index=False).median()

brute = "BruteForceClosestPair"
normal = "DivideAndConquerClosestPair"
improved = "DivideAndConquer"
grid = "RandomizedHashing"
algorithms = {brute: "Vét cạn", normal: "Chia để trị", improved: "Chia để trị cải tiến",
              grid: "Lưới băm ngẫu nhiên"}
types = {"random": "Ngẫu nhiên", "vertical": "Thẳng đứng", "horizontal": "Nằm ngang"}


def draw(filename, algorithm=None):
    # Hinh so sanh dung du lieu ngau nhien cua ca bon thuat toan.
    if algorithm is None:
        title = "So sánh bốn thuật toán trên dữ liệu ngẫu nhiên"
        rows = data[data["type"] == "random"]
        column = "algorithm"
        labels = algorithms
    else:
        title = algorithms[algorithm]
        rows = data[data["algorithm"] == algorithm]
        column = "type"
        labels = types

    metric = "distance_evaluations"
    ylabel = "Số lần tính khoảng cách"
    if algorithm in (normal, improved):
        metric = "sort_comparisons"
        ylabel = "Số phép so sánh khi sắp xếp"

    fig, (left, right) = plt.subplots(1, 2, figsize=(12, 5), layout="constrained")
    fig.suptitle(title, fontsize=16, weight="bold")
    for key, label in labels.items():
        group = rows[rows[column] == key].sort_values("n")
        left.loglog(group["n"], group["time_ms"], "o-", label=label)
        right.loglog(group["n"], group[metric], "o-", label=label)

    # Chon he so c theo trung vi cua ti so thuc nghiem / ly thuyet.
    if algorithm is not None:
        kind = "vertical" if algorithm == normal else "random"
        sample = rows[rows["type"] == kind]
        n = sample["n"]
        if algorithm == brute:
            growth = n ** 2
            formula = "c · n²"
        elif algorithm == grid:
            growth = n
            formula = "c · n (kỳ vọng)"
        elif algorithm == normal:
            growth = n * np.log2(n) ** 2
            formula = "c · n log² n (xấu nhất)"
        else:
            growth = n * np.log2(n)
            formula = "c · n log n"

        c = (sample["time_ms"] / growth).median()
        left.loglog(n, c * growth, "k--", label=formula)
        if algorithm == brute:
            right.loglog(n, n * (n - 1) / 2, "k--", label="n(n − 1)/2")
        elif algorithm == grid:
            # Moi diem sau hai diem dau chi co the xet toi da 25 diem cu.
            right.loglog(n, 1 + 25 * (n - 2), "k--", label="Cận trên 1 + 25(n − 2)")
        else:
            c = (sample[metric] / growth).median()
            right.loglog(n, c * growth, "k--", label=formula)

    left.set_ylabel("Thời gian (ms)")
    right.set_ylabel(ylabel)
    for ax in (left, right):
        ax.set_xlabel("Số điểm (n)")
        ax.grid(alpha=0.3)
        ax.legend(loc="upper left", fontsize=9)
        if algorithm == brute:
            ax.set_xticks([100, 500, 1000, 5000], ["100", "500", "1 000", "5 000"])

    if algorithm is None:
        right.set_title("Hai bản chia để trị có cùng số lần tính khoảng cách", fontsize=10)
    if algorithm == brute:
        right.text(0.97, 0.06, "Ba đường thực nghiệm trùng nhau.", transform=right.transAxes, ha="right")

    fig.savefig(output / filename, dpi=300)
    plt.close(fig)


draw("01_brute_force.png", brute)
draw("02_divide_and_conquer.png", normal)
draw("03_improved_divide_and_conquer.png", improved)
draw("05_randomized_hashing.png", grid)
draw("04_comparison.png")
