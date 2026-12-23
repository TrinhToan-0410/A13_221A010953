# Lab A13 — CRUD sinh viên và nâng cấp SQLite

**Trịnh Thanh Toàn — MSSV 221A010953 — Lớp INT421104**

Thêm, sửa, xóa, tìm kiếm và sắp xếp sinh viên. Dùng chung applicationId và tên cơ sở dữ liệu với A12, phiên bản 2 thêm cột email bằng ALTER TABLE. Phần nâng cao xuất toàn bộ danh sách ra CSV UTF-8.

## Đối chiếu các ca theo đề

Kiểm thử bổ sung 23/12/2026 trên Medium Phone API 37.1: runner đạt 4/4 test; mở lại tiến trình và xoay màn hình được thao tác thêm ngoài runner.

| STT | Kịch bản | Quan sát thực tế |
|---|---|---|
| 1 | Thêm sinh viên hợp lệ | Lưu và đọc lại đúng tên/email |
| 2 | Thêm mã trùng | Form báo lỗi, số dòng không tăng |
| 3 | Sửa tên, dừng rồi mở lại | Tên mới còn sau force-stop/mở lại |
| 4 | Đổi mã sang mã đã có | Bị chặn, hai bản ghi giữ nguyên mã/dữ liệu |
| 5 | Sửa thông tin giữ nguyên mã | Thành công, đóng/mở DAO vẫn giữ thay đổi |
| 6 | Nhấn giữ xóa rồi hoàn tác | Khôi phục bản ghi và thông tin |
| 7 | Nhập điểm 11 và -1 | Đều bị chặn ngoài khoảng; dấu âm không bị bỏ để lưu thành số dương |
| 8 | Tìm một dấu nháy đơn | Không crash, danh sách rỗng |
| 9 | Sắp xếp điểm rồi xoay máy | Điểm cao trước, thứ tự còn sau xoay ngang thật |
| 10 | Xóa hết, dừng rồi mở lại | CSDL/màn hình vẫn rỗng; hủy hộp thoại không xóa |

CSV được kiểm tra BOM UTF-8, tiếng Việt, dấu phẩy và dấu nháy kép trong tên. Nâng cấp A12 → A13 được đối chiếu riêng: [minh chứng nâng cấp](doi_chieu_nang_cap.json) giữ 4 bản ghi cũ và thêm email ở phiên bản 2.

Chi tiết, log và ảnh: [kiểm thử bổ sung](KIEM_THU_BO_SUNG_2026-12-23.md). Ca bổ sung dùng package `.remaining` riêng, có guard bảo vệ ứng dụng chính. Không phát hiện lỗi ứng dụng trong các ca trên; chưa có video demo hoặc xác nhận trên mọi thiết bị Android.

Hạ tầng đã được sửa tiếp: scaffold dùng applicationId của biến thể, các test chức năng tự tạo fixture và có script chạy cách ly được theo dõi trong repo. Toàn bộ instrumentation trên dữ liệu sạch đạt 10/10 (1 kiểm tra package + 9 chức năng), không skip. Xem [hướng dẫn và log](HA_TANG_KIEM_THU.md).
