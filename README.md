Bài tập lớn môn **Phân tích và Thiết kế Thuật toán** – Đề 12: *Closest Pair of Points*.

## 1. Yêu cầu trước khi bắt đầu

- Đã **chấp nhận lời mời collaborator** vào repository.
- Cài **Git** và **JDK 21** (kiểm tra bằng `git --version` và `java -version`).
- Có IntelliJ IDEA (khuyến nghị).
- **Không cần cài Maven riêng**: dự án sử dụng Maven Wrapper (`mvnw.cmd`).

## 2. Clone dự án (chỉ làm một lần)

Mở terminal tại thư mục muốn lưu dự án:

```powershell
git clone https://github.com/nhatthien88/geopair.git
cd geopair
```

> `git clone` đã lấy code từ remote về máy. Không cần `git pull` ngay sau khi clone.

## 3. Kiểm tra môi trường và build

Trên Windows (CMD hoặc PowerShell), chạy tại thư mục gốc dự án:

```powershell
git --version
java -version
.\mvnw.cmd --version
.\mvnw.cmd clean test
```

Mong đợi: Java/Maven Wrapper sử dụng **JDK 21** và lệnh test báo `BUILD SUCCESS`. Khi chưa có unit test, `BUILD SUCCESS` chỉ xác nhận build, **không** có nghĩa là đã chạy test.

Mở thư mục `geopair` bằng IntelliJ IDEA và chọn **Project SDK = JDK 21**.

> Thư viện Java (JUnit...) được Maven **tự tải** ở lần chạy đầu tiên (cần Internet), không cần cài tay.

## 3.1. Cài môi trường Python (để vẽ đồ thị)

Phần vẽ đồ thị (`plots/plot.py`) dùng Python. Cần **Python 3.10+** (kiểm tra bằng `python --version`). Thư mục `.venv/` không được commit lên Git nên mỗi thành viên tự tạo **một lần**:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r plots\requirements.txt
```

Kiểm tra: `python -c "import matplotlib, pandas, numpy; print('OK')"` phải in `OK`.

- Nếu PowerShell báo lỗi *running scripts is disabled*, chạy `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned` rồi kích hoạt lại, hoặc dùng CMD: `.\.venv\Scripts\activate.bat`.
- Mỗi lần mở terminal mới cần kích hoạt lại `.venv` trước khi chạy script Python.
- Trong IntelliJ IDEA: **File → Project Structure → SDKs → Add Python SDK → Existing** và chọn `.venv\Scripts\python.exe`.
- Cài thêm thư viện mới thì ghi vào `plots/requirements.txt` rồi commit.

## 4. Tạo nhánh riêng trước khi làm việc

Đảm bảo đang lấy bản `main` mới nhất:

```powershell
git switch main
git pull --ff-only origin main
```

Tạo nhánh của mình (**thay** `ten-cua-ban` bằng tên GitHub hoặc tên ngắn không dấu):

```powershell
git switch -c dev/ten-cua-ban
git push -u origin dev/ten-cua-ban
```

Kiểm tra nhánh hiện tại:

```powershell
git branch --show-current
git status
```

**Quy ước nhóm:** Không commit/push trực tiếp lên `main`. Khi hoàn thành một phần việc, tạo Pull Request từ nhánh của mình vào `main` để nhóm review.

## 5. Khi quay lại làm việc vào các ngày sau

```powershell
git switch dev/ten-cua-ban
git pull --ff-only
```

