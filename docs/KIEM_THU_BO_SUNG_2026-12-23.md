# Kiểm thử bổ sung A13 — 23/12/2026

Runner trực tiếp trên Medium Phone API 37.1 đạt **4/4 test** trong `RemainingCasesTest`.

- Form chặn mã trống, tên trống, mã trùng, điểm 11, điểm -1 và email thiếu `@`; lưu hợp lệ tên `Nguyễn, "An"`. CSV có BOM UTF-8, giữ tiếng Việt, dấu phẩy và escape dấu nháy kép đúng.
- Lọc dữ liệu thử, chọn sắp xếp điểm cao→thấp qua menu, recreate giữ thứ tự; xóa và hoàn tác trả lại mã, tên, lớp, điểm và email. Theo đề, SQLite cấp ID mới khi chèn hoàn tác; không yêu cầu giữ ID cũ.
- Hủy xóa hết giữ số dòng; xác nhận xóa hết và mở DAO/Activity mới vẫn rỗng.
- Sửa thông tin giữ nguyên mã thành công; đổi sang mã của sinh viên khác bị chặn, hai bản ghi vẫn giữ nguyên mã/dữ liệu. Đóng/mở DAO giữ tên mới.

Đã thao tác thêm ngoài runner: sửa tên rồi force-stop/mở lại vẫn còn; chọn điểm giảm dần rồi xoay ngang thật vẫn đúng thứ tự; xóa hết rồi force-stop/mở lại vẫn rỗng. Xem [đối chiếu](doi_chieu_khoi_dong_lai.json), [sửa và mở lại](minh_chung/bo_sung_sua_mo_lai.png), [xoay ngang](minh_chung/bo_sung_sort_xoay_ngang.png), [xóa hết và mở lại](minh_chung/bo_sung_xoa_het_mo_lai.png).

Test dùng applicationId `vn.edu.vhu.ltdd.a12sqlite.remaining`. `@Before` bỏ qua cả bộ ca nếu không phải package thử riêng; không chạy thao tác thay đổi dữ liệu trên ứng dụng A12/A13 chính. Bộ ca có các bản ghi fixture riêng và dọn sau thử.

Sau lượt cuối đã đối chiếu lại CSDL ứng dụng chính: phiên bản 2, đủ 4 bản ghi, mọi cột và ID khớp bản sao trước thử. [Kết quả đối chiếu](doi_chieu_du_lieu_chinh_bo_sung.json).

Popup cần chờ bàn phím/window ổn định và kiểm tra `Toolbar.isOverflowMenuShowing()` trước khi chọn, thay vì giả định popup đã mở sau một lần bấm. Lượt đầu môi trường bị `lowmemorykiller` dừng tiến trình; đã chạy lại trên máy ảo 6 GB, giữ màn hình sáng trong phiên thử. Không tính lượt lỗi môi trường/lượt popup chưa đạt là kết quả thành công.

[Log build bộ test](bo_sung_build_2026-12-23.txt), [log runner đạt](bo_sung_espresso_2026-12-23.txt). Không phát hiện lỗi ứng dụng trong các ca trên. Các ca này không xác nhận đầy đĩa hoặc mọi phiên bản Android.
