# ClinicCare — Hệ Thống Quản Lý Phòng Khám Đa Khoa

Ứng dụng Desktop quản lý quy trình khám chữa bệnh đa khoa xây dựng bằng **Java Swing** theo kiến trúc **3 lớp (`GUI` $\leftrightarrow$ `BUS` $\leftrightarrow$ `DAO`)**, sử dụng **FlatLaf** cho giao diện hiện đại và **Microsoft SQL Server** lưu trữ dữ liệu.

---

## 1. Yêu cầu môi trường & Phiên bản

Để tránh lỗi biên dịch hoặc lệch giao diện giữa các máy thành viên, cả nhóm sử dụng thống nhất bộ công cụ sau:

| Thành phần | Phiên bản khuyến nghị | Ghi chú |
| :--- | :--- | :--- |
| **JDK (Java Development Kit)** | **JDK 27.0.1.1** | Bắt buộc $\ge 11$ vì driver `mssql-jdbc-13.6.3.jre11.jar` yêu cầu JRE 11 trở lên, đồng thời code dùng cú pháp Java hiện đại (`switch expression`, pattern matching `instanceof`). |
| **IDE** | **Apache NetBeans 20+** *(đang dùng NetBeans 32)* | Hỗ trợ kéo thả Swing GUI Builder (`.form`) và quản lý Ant project (`build.xml`). |
| **Hệ quản trị CSDL** | **Microsoft SQL Server 2019 / 2022 / 2025 (Express)** | Kết nối qua cổng TCP `1433` với tài khoản `sa`. |
| **Công cụ quản trị DB** | **SQL Server Management Studio (SSMS) 19+** | Dùng để chạy script `database/ClinicCareDB.sql` và kiểm tra dữ liệu. |
| **Quản lý mã nguồn** | **Git / Git Bash** | Làm việc theo nhánh cá nhân, merge vào `main` qua Pull Request. |

> **Cách kiểm tra phiên bản JDK đang dùng trong NetBeans:** Chuột phải vào project `ClinicCare` $\rightarrow$ **Properties** $\rightarrow$ **Sources** (mục *Source/Binary Format*) và **Libraries** (mục *Java Platform*) để đảm bảo cả 2 đều trỏ về đúng **JDK 17** hoặc **JDK 21**.

---

## 2. Cấu trúc dự án trên NetBeans

Khi mở project trên tab **Projects** của NetBeans, cây thư mục chuẩn gồm đủ **13 package** và **11 thư viện** như sau:

```text
ClinicCare/
├── Source Packages/
│   ├── com.cliniccare.bus              # Tầng xử lý nghiệp vụ & kiểm tra điều kiện (Validation, FEFO, trừ cọc...)
│   ├── com.cliniccare.dao              # Tầng truy vấn SQL (SELECT, INSERT, UPDATE, DELETE)
│   ├── com.cliniccare.db               # DBConnect.java (Kết nối SQL Server)
│   ├── com.cliniccare.entity           # Các lớp đối tượng ánh xạ 20 bảng CSDL (TaiKhoan, BenhNhan, LichHen...)
│   ├── com.cliniccare.gui.admin        # Các màn hình của Quản trị viên (Pnl...)
│   ├── com.cliniccare.gui.auth         # FrmDangNhap.java (Đăng nhập, Đăng ký, Quên mật khẩu OTP)
│   ├── com.cliniccare.gui.dialog       # Các cửa sổ bật lên Thêm/Sửa/Đổi (Dlg...)
│   ├── com.cliniccare.gui.doctor       # Các màn hình của Bác sĩ (Pnl...)
│   ├── com.cliniccare.gui.main         # FrmMain.java (Khung cửa sổ chính + Sidebar điều hướng)
│   ├── com.cliniccare.gui.patient      # Các màn hình của Bệnh nhân (Pnl...)
│   ├── com.cliniccare.gui.receptionist # Các màn hình của Lễ tân / Thu ngân (Pnl...)
│   ├── com.cliniccare.utils            # Tiện ích dùng chung (ThemeUtils, SessionManager, TrangThaiConstants)
│   └── resources.icons                 # Tài nguyên icon vector (.svg)
└── Libraries/                          # Đủ 11 file .jar từ thư mục lib/
```

*(Lưu ý: Thư mục `database/ClinicCareDB.sql` và `lib/` nằm ở thư mục gốc của dự án — có thể xem trực tiếp trong tab **Files** của NetBeans hoặc Windows Explorer).*

---

## 3. Bộ thư viện sử dụng (`lib/`)

Dự án đã tích hợp sẵn **11 file `.jar`** trong thư mục `lib/` theo đường dẫn tương đối (*Relative Path*):

| Nhóm | Tên file `.jar` | Phiên bản | Chức năng chính trong ClinicCare |
| :--- | :--- | :---: | :--- |
| **Giao diện (UI)** | `flatlaf-3.8.jar` | `3.8` | Look & Feel hiện đại cho Java Swing (`FlatLightLaf`), bo góc card/nút/ô nhập, placeholder, nút xóa nhanh và styling qua `FlatClientProperties`. |
| **Giao diện (UI)** | `flatlaf-extras-3.8.jar` | `3.8` | Tiện ích mở rộng cho FlatLaf, hỗ trợ nạp và hiển thị icon vector SVG sắc nét (`FlatSVGIcon`) theo kích thước & màu sắc linh hoạt. |
| **Icon Vector** | `svgSalamander-1.1.4.jar` | `1.1.4` | Thư viện phụ thuộc giúp `flatlaf-extras` đọc và kết xuất (render) các file icon `.svg` trong `resources.icons`. |
| **Chọn ngày giờ** | `LGoodDatePicker-11.2.1.jar` | `11.2.1` | Component chọn ngày/giờ (`DatePicker`, `TimePicker`) thân thiện cho các màn hình đặt lịch khám, lọc ngày, nhập ngày sinh/hạn sử dụng. |
| **Bố cục (Layout)** | `miglayout-core-11.4.2.jar` | `11.4.2` | Nhân xử lý layout của MigLayout, hỗ trợ căn chỉnh responsive linh hoạt cho các panel và dialog. |
| **Bố cục (Layout)** | `miglayout-swing-11.4.2.jar` | `11.4.2` | Tích hợp `MigLayout` vào Java Swing (`JPanel`, `JDialog`). |
| **Kết nối CSDL** | `mssql-jdbc-13.6.3.jre11.jar` | `13.6.3` | JDBC Driver chính thức của Microsoft để kết nối Java (JRE 11+) với SQL Server trong `DBConnect.java`. |
| **Mã QR** | `core-3.5.4.jar` | `3.5.4` | Nhân xử lý tạo và giải mã mã vạch / QR code của thư viện **ZXing**. |
| **Mã QR** | `javase-3.5.4.jar` | `3.5.4` | Tiện ích Java SE cho **ZXing** — chuyển mã QR thành ảnh `BufferedImage` / `ImageIcon` hiển thị trên lịch hẹn và hỗ trợ Check-in QR. |
| **Xuất PDF** | `openpdf-2.0.3.jar` | `2.0.3` | Tạo và xuất file PDF trực tiếp từ ứng dụng (hóa đơn thanh toán, đơn thuốc, phiếu khám). |
| **Biểu đồ** | `xchart-3.8.8.jar` | `3.8.8` | Vẽ biểu đồ thống kê (cột, đường, tròn...) cho màn hình **Báo cáo & Thống kê** của Admin. |

> **Cách xử lý nếu mở project trên NetBeans bị báo dấu chấm than đỏ ở `Libraries`:**
>
> 1. Chuột phải vào mục **Libraries** của project `ClinicCare` $\rightarrow$ chọn **Properties**.
> 2. Xóa các dòng thư viện báo đỏ (nếu có) $\rightarrow$ bấm **Add JAR/Folder...**
> 3. Trỏ vào thư mục `ClinicCare\lib\`, nhấn `Ctrl + A` chọn cả 11 file, tích chọn **`Relative Path`** ở góc dưới $\rightarrow$ bấm **Open** $\rightarrow$ **OK**.

---

## 4. Hướng dẫn tạo & cấu hình SQL Server trên máy cá nhân

Để chạy được ứng dụng trên máy mình, mỗi thành viên cần thực hiện đúng **3 bước** sau một lần duy nhất:

### Bước 1: Chạy script tạo Database `ClinicCareDB`

1. Mở **SQL Server Management Studio (SSMS)**, đăng nhập bằng `Windows Authentication`.
2. Nhấn **`Ctrl + O`**, mở file **`database/ClinicCareDB.sql`** trong thư mục dự án.
3. Nhấn **`F5` (Execute)** để hệ thống tự tạo Database `ClinicCareDB`, toàn bộ 20 bảng và dữ liệu mẫu.
4. Chuột phải vào mục **Databases** ở cột **Object Explorer** $\rightarrow$ chọn **Refresh** để kiểm tra `ClinicCareDB` đã xuất hiện.

### Bước 2: Kích hoạt tài khoản `sa` (mật khẩu `123456`)

Dự án cấu hình kết nối chuẩn với tài khoản `sa` và mật khẩu `123456` trong `DBConnect.java`:

1. Trong SSMS, chuột phải vào **tên Server** ở dòng trên cùng của cột **Object Explorer** (ví dụ `DESKTOP-XXX\SQLEXPRESS`, *lưu ý không bấm nhầm vào tên Database*) $\rightarrow$ chọn **Properties**.
2. Chọn mục **Security** bên trái $\rightarrow$ tích chọn **`SQL Server and Windows Authentication mode`** $\rightarrow$ bấm **OK**.
3. Mở rộng thư mục **Security $\rightarrow$ Logins** $\rightarrow$ chuột phải vào **`sa`** $\rightarrow$ chọn **Properties**:
   * Ở tab **General**: nhập **Password** và **Confirm password** là **`123456`**, bỏ tích *Enforce password policy*.
   * Sang tab **Status**: chọn **Login:** `Enabled` $\rightarrow$ bấm **OK**.

### Bước 3: Mở cổng `1433` và khởi động lại SQL Server

1. Nhấn tổ hợp phím **`Windows + R`**, gõ **`compmgmt.msc`** rồi nhấn **Enter** (hoặc gõ `SQLServerManager16.msc`).
2. Mở rộng mục **Services and Applications $\rightarrow$ SQL Server Configuration Manager $\rightarrow$ SQL Server Network Configuration $\rightarrow$ Protocols for SQLEXPRESS** (hoặc `MSSQLSERVER`).
3. Chuột phải vào **TCP/IP** $\rightarrow$ chọn **Enable**.
4. Chuột phải lại vào **TCP/IP $\rightarrow$ Properties** $\rightarrow$ chuyển sang tab **IP Addresses**, kéo xuống dưới cùng mục **IPAll**:
   * Xóa trống ô **TCP Dynamic Ports**.
   * Nhập **`1433`** vào ô **TCP Port** $\rightarrow$ bấm **OK**.
5. Chuyển lên mục **SQL Server Services** ở cột bên trái $\rightarrow$ chuột phải vào **SQL Server (SQLEXPRESS)** $\rightarrow$ chọn **Restart**.

### Tài khoản mẫu có sẵn để đăng nhập & test giao diện

Sau khi chạy xong `ClinicCareDB.sql`, hệ thống có sẵn 6 tài khoản với mật khẩu chung là **`123456`**:

| Vai trò | Email đăng nhập | Mật khẩu | Dữ liệu mẫu đi kèm |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@cliniccare.vn` | `123456` | Danh sách nhân sự, 4 chuyên khoa, 3 lô thuốc, 1 đánh giá chờ duyệt (`CHO_DUYET`). |
| **Lễ tân / Thu ngân** | `letan@cliniccare.vn` | `123456` | Lịch hẹn mã QR `QR-LH001-2026` (test Check-in) & Hóa đơn `HD001` đã trừ cọc (test Thu ngân). |
| **Bác sĩ** | `bacsi.lan@cliniccare.vn` / `bacsi.hung@cliniccare.vn` | `123456` | Bệnh nhân `BN002` đang chờ khám trong hàng đợi & 2 lô thuốc khác hạn sử dụng (test FEFO). |
| **Bệnh nhân** | `benhnhan.quan@gmail.com` / `benhnhan.mai@gmail.com` | `123456` | Hồ sơ người thân, lịch hẹn sắp khám có mã QR (`LH001`) và bệnh án cũ (`PK001`). |

---

## 5. Quy trình kéo code & Làm việc nhóm trên GitHub

### Lần đầu kéo dự án về máy

Mở **Git Bash** tại thư mục muốn lưu code và chạy lần lượt:

```bash
git clone https://github.com/JohanNgo06/ClinicCare.git
cd ClinicCare

# Tạo nhánh cá nhân từ main (chỉ chạy đúng 1 lệnh tương ứng với tên của bạn):
git checkout -b feat/nv-auth-admin      # Mạnh Văn Ngô
git checkout -b feat/nd-patient         # Nguyễn Đức Mạnh
git checkout -b feat/hp-reception       # Hoàng Phương Thảo
git checkout -b feat/pt-doctor          # Phùng Thị Hoài Thanh
git checkout -b feat/dn-admin           # Đỗ Nguyễn Anh Thu

# Đẩy nhánh cá nhân lên GitHub lần đầu:
git push -u origin HEAD
```

### Thao tác Git hằng ngày

> **Nguyên tắc bắt buộc:** Tuyệt đối **KHÔNG** push trực tiếp code chưa hoàn thiện hoặc đang báo lỗi đỏ lên nhánh `main`.

* **Trước khi bắt đầu code (kéo code mới nhất từ `main` về nhánh cá nhân):**

  ```bash
  git checkout main
  git pull origin main
  git checkout feat/ten-nhanh-cua-ban
  git merge main
  ```
* **Sau khi code xong (lưu và đẩy lên nhánh cá nhân):**

  ```bash
  git add .
  git commit -m "feat(ten-man-hinh): mo ta ngan gon chuc nang vua lam"
  git push origin feat/ten-nhanh-cua-ban
  ```
* **Khi hoàn thành trọn vẹn một chức năng & chạy không lỗi:** Lên GitHub tạo **Pull Request** từ nhánh cá nhân (`feat/...`) vào nhánh **`main`** để trưởng nhóm kiểm tra và gộp code.

---

## 6. Bảng phân công nhiệm vụ 5 thành viên

| Thành viên | Nhánh Git | Package & Màn hình phụ trách |
| :--- | :--- | :--- |
| **Mạnh Văn Ngô** *(Trưởng nhóm)* | `feat/nv-auth-admin` | • `gui.main`: `FrmMain` (Khung chính & Sidebar)<br>• `gui.auth`: `FrmDangNhap` (Đăng nhập, Đăng ký, Quên mật khẩu)<br>• `gui.patient`: `PnlHoSoCaNhan` + `DlgNguoiThan`<br>• `gui.admin`: `PnlNhanSuPhanQuyen`, `PnlCauHinhSlot` + `DlgNhanSu` |
| **Nguyễn Đức Mạnh** | `feat/nd-patient` | • `gui.patient`: `PnlTimBacSi`, `PnlDatLichKham`, `PnlQuanLyLichHen`, `PnlBenhAnDanhGia`<br>• `gui.dialog`: `DlgDoiLichHen` |
| **Hoàng Phương Thảo** | `feat/hp-reception` | • `gui.receptionist`: `PnlDieuPhoiCheckIn`, `PnlTiepNhanWalkIn`, `PnlHangDoiLeTan`, `PnlThuNgan` |
| **Phùng Thị Hoài Thanh** | `feat/thanh-pt-doctor` | • `gui.doctor`: `PnlLichLamViecTuan`, `PnlHangDoiBacSi`, `PnlKhamBenh` |
| **Đỗ Nguyễn Anh Thu** | `feat/dn-admin` | • `gui.admin`: `PnlChuyenKhoaDichVu`, `PnlKhoThuoc`, `PnlKiemDuyetDanhGia`, `PnlBaoCaoThongKe`<br>• `gui.dialog`: `DlgChuyenKhoa`, `DlgDichVuCLS`, `DlgThemThuoc`, `DlgNhapLoThuoc` |

---

## 7. Quy chuẩn lập trình & Tránh xung đột (Conflict)

1. **Tuân thủ kiến trúc 3 lớp (`GUI` $\leftrightarrow$ `BUS` $\leftrightarrow$ `DAO`):**
   * Không viết câu lệnh SQL (`SELECT`, `INSERT`, `UPDATE`) trong các file giao diện (`Pnl...`, `Frm...`, `Dlg...`).
   * Mỗi bảng CSDL cần dùng sẽ tạo 1 class trong `entity`, các hàm truy vấn đặt trong `dao` và kiểm tra điều kiện nghiệp vụ đặt trong `bus`.
2. **Luôn commit đủ cặp `.java` và `.form`:**
   * Khi kéo thả giao diện trên NetBeans, IDE tạo ra cả `TenPanel.java` và `TenPanel.form`. Bắt buộc phải commit cả hai file này cùng lúc và **không** mở file `.form` sửa bằng tay.
3. **Dùng chung các hàm tiện ích trong `com.cliniccare.utils`:**
   * **Đồng bộ giao diện (`ThemeUtils`):** Gọi ngay bên dưới `initComponents();` trong hàm khởi tạo của từng Panel:

     ```java
     ThemeUtils.styleCard(pnlThongTin);
     ThemeUtils.stylePrimaryButton(btnLuu);
     ThemeUtils.styleOutlineButton(btnLamMoi);
     ThemeUtils.styleDangerButton(btnHuy);
     ThemeUtils.styleSearchField(txtTimKiem, "Nhập từ khóa tìm kiếm...");
     ```
   * **Lấy thông tin người đang đăng nhập (`SessionManager`):** Dùng `SessionManager.maTaiKhoan`, `SessionManager.maDinhDanh` (`MaBenhNhan` hoặc `MaNhanVien`), `SessionManager.vaiTro`, `SessionManager.hoTen`.
   * **Hằng số trạng thái (`TrangThaiConstants`):** Sử dụng các hằng số định sẵn (`TrangThaiConstants.LH_DA_XAC_NHAN`, `TrangThaiConstants.HD_DANG_CHO`, `TrangThaiConstants.TT_DA_THANH_TOAN`...) thay vì tự gõ chuỗi thủ công.
4. **Không tự ý chỉnh sửa các file lõi dùng chung:**
   * Các file `FrmMain.java`, `DBConnect.java`, `ThemeUtils.java`, `SessionManager.java`, `TrangThaiConstants.java` do trưởng nhóm quản lý. Nếu cần bổ sung phương thức dùng chung, vui lòng nhắn lên nhóm trước khi sửa.
