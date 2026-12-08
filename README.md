# HE-THONG-QUAN-LY-BAN-VE-SU-KIEN
# Hệ thống Quản lý Bán vé Sự kiện 

> Một hệ thống quản lý bán vé và tổ chức sự kiện toàn diện trên nền tảng Desktop, hỗ trợ từ khâu tạo sự kiện, phát hành hạng vé, thanh toán xuất mã check-in tự động đến thống kê doanh thu theo thời gian thực.

---

## 📖 Mục lục

* [ Tổng quan](#-tổng-quan)
* [ Các tính năng chính](#-các-tính-năng-chính)
* [ Công nghệ sử dụng](#️-công-nghệ-sử-dụng)
* [ Vai trò và quyền hạn người dùng](#-vai-trò-và-quyền-hạn-người-dùng)
* [ Cấu trúc cơ sở dữ liệu](#️-cấu-trúc-cơ-sở-dữ-liệu)
* [ Cài đặt & Hướng dẫn chạy](#️-cài-đặt--hướng-dẫn-chạy)

---

## 📌 Tổng quan

Quy trình bán vé sự kiện truyền thống bằng giấy hoặc ghi chép thủ công thường gặp nhiều bất cập như: sai lệch số lượng vé tồn kho, dễ phát sinh vé giả/trùng lặp khi soát vé, và mất nhiều thời gian tổng hợp doanh thu sau sự kiện.

**EVENT TICKET PRO (v1.0)** số hóa toàn bộ quy trình bán vé sự kiện, kết nối chặt chẽ giữa Quản lý sự kiện, Nhân viên thu ngân tại quầy và Bộ phận soát vé cổng vào.

### 🎯 Mục tiêu chính

| Mục tiêu | Mô tả |
| :--- | :--- |
| **Số hóa quy trình 100%** | Loại bỏ việc ghi nhận đơn đặt vé trên giấy và kiểm đếm thủ công. |
| **Chống bán lố vé (Overbooking)** | Sử dụng cơ chế Transaction trong MySQL để trừ kho vé tức thì ngay khi thanh toán. |
| **Kiểm soát ra vào chặt chẽ** | Cấp mã vé định danh duy nhất cho từng đơn hàng, ngăn chặn sử dụng lại vé đã check-in. |
| **Thống kê trực quan** | Tự động tổng hợp doanh thu và tỷ lệ lấp đầy vé qua biểu đồ trực quan. |

---

## ✨ Các tính năng chính

### 1. Quản lý Sự kiện & Thiết lập Hạng vé
* Thêm, sửa, xóa và tìm kiếm thông tin sự kiện (tên, địa điểm, ngày tổ chức).
* Cấu hình linh hoạt nhiều hạng vé cho từng sự kiện (VIP, Thường, Early Bird...) với mức giá và số lượng riêng biệt.
* Theo dõi tiến độ trạng thái sự kiện theo thời gian thực:
  `UPCOMING (Sắp diễn ra)` ➔ `ONGOING (Đang diễn ra)` ➔ `ENDED (Đã kết thúc)`

### 2. Quầy Bán vé & Xuất mã định danh tự động
* Tự động tính tổng tiền thanh toán dựa trên hạng vé và số lượng khách đặt.
* Tự động kiểm tra số lượng vé còn lại trước khi cho phép xuất vé.
* Sinh mã vé duy nhất (`TK-XXXXXX`) ngay sau khi xác nhận thanh toán thành công.

### 3. Cổng Soát vé (Check-in) thông minh
* Tra cứu nhanh tính hợp lệ của mã vé khi khách hàng đến tham dự.
* Phân loại rõ ràng 3 trạng thái kiểm tra:
  * **Hợp lệ:** Xác nhận cho khách vào cổng và khóa trạng thái vé.
  * **Đã sử dụng:** Cảnh báo đỏ nếu mã vé đã được quét trước đó.
  * **Không tồn tại:** Từ chối các mã vé giả mạo hoặc sai định dạng.

### 4. Báo cáo & Thống kê Doanh thu
* Thống kê tổng doanh thu, tổng số vé đã bán theo từng sự kiện bằng biểu đồ cột (`BarChart`).

---

## 🛠️ Công nghệ sử dụng

* **Ngôn ngữ lập trình:** Java (JDK 17 / JDK 21)
* **Giao diện người dùng (UI):** JavaFX & Scene Builder (FXML + CSS)
* **Quản lý thư viện & Build:** Apache Maven
* **Cơ sở dữ liệu:** MySQL Server (kết nối qua JDBC `mysql-connector-j`)
* **Quản lý mã nguồn:** Git & GitHub

---

## 👥 Vai trò và quyền hạn người dùng

| Chức năng | Quản trị viên (Admin) | Nhân viên bán vé (Staff) |
| :--- | :---: | :---: |
| Đăng nhập / Đổi mật khẩu | ✅ | ✅ |
| Tạo / Sửa / Xóa sự kiện & Hạng vé | ✅ | ❌ |
| Quản lý tài khoản nhân viên | ✅ | ❌ |
| Bán vé & Xuất mã check-in | ✅ | ✅ |
| Soát vé tại cổng (Check-in) | ✅ | ✅ |
| Xem báo cáo thống kê doanh thu | ✅ | ❌ |

---

## 🗄️ Cấu trúc cơ sở dữ liệu

Hệ thống sử dụng cơ sở dữ liệu quan hệ `event_ticketing` gồm 4 bảng chính:
1. `users`: Lưu thông tin tài khoản và phân quyền (`ADMIN`, `STAFF`).
2. `events`: Lưu thông tin chi tiết các sự kiện.
3. `ticket_types`: Lưu các hạng vé, đơn giá và số lượng tồn kho gắn với từng `event_id`.
4. `orders`: Lưu lịch sử hóa đơn đặt vé, thông tin khách hàng, mã vé `ticket_code` và trạng thái `is_checked_in`.

---

