from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

# Mỗi điểm trên đồ thị là trung vị của 5 seed × 5 lần đo.
folder = Path(__file__).resolve().parent
output = folder / "output"
output.mkdir(exist_ok=True)
raw = pd.read_csv(folder.parent / "results/benchmark.csv")
data = raw.groupby(["algorithm", "type", "n"], as_index=False).median()

brute = "BruteForceClosestPair"
normal = "DivideAndConquerClosestPair"
improved = "DivideAndConquer"
algorithms = {brute: "Vét cạn", normal: "Chia để trị", improved: "Chia để trị cải tiến"}
types = {"random": "Ngẫu nhiên", "vertical": "Thẳng đứng", "horizontal": "Nằm ngang"}


def draw(filename, algorithm=None):
    # Hình so sánh dùng dữ liệu ngẫu nhiên của cả ba thuật toán.
    if algorithm is None:
        title = "So sánh ba thuật toán trên dữ liệu ngẫu nhiên"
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

    # Chọn hệ số c theo trung vị của tỉ số thực nghiệm / lý thuyết.
    if algorithm is not None:
        kind = "vertical" if algorithm == normal else "random"
        sample = rows[rows["type"] == kind]
        n = sample["n"]
        if algorithm == brute:
            growth = n ** 2
            formula = "c · n²"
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
        right.text(0.97, 0.06, "Hai đường chia để trị trùng nhau.", transform=right.transAxes, ha="right")
    if algorithm == brute:
        right.text(0.97, 0.06, "Ba đường thực nghiệm trùng nhau.", transform=right.transAxes, ha="right")

    fig.savefig(output / filename, dpi=300)
    plt.close(fig)


draw("01_brute_force.png", brute)
draw("02_divide_and_conquer.png", normal)
draw("03_improved_divide_and_conquer.png", improved)
draw("04_comparison.png")
