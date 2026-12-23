# Chạy lại bộ test A13 với dữ liệu riêng

`debug`/`release` tiếp tục dùng applicationId A12 để giữ khả năng nâng cấp. Biến thể `remaining` có applicationId `vn.edu.vhu.ltdd.a12sqlite.remaining`, kế thừa debug. Chạy trên máy ảo:

```powershell
./scripts/test-isolated.ps1 -Adb D:/AndroidStudio/Sdk/platform-tools/adb.exe -Serial emulator-5554
```

Script build/lint biến thể riêng, cài APK app/test và chỉ `pm clear` package `.remaining` cố định. Không gỡ, xóa dữ liệu hoặc cài đè package chính. Kết quả phải là **10 test đạt, không skip**; log ở `build/isolated-test/instrumentation.txt`. Nếu có nhiều thiết bị, truyền Serial rõ ràng. Gradle/Java/Android SDK cần được cài theo cấu hình máy.

`ExampleInstrumentedTest` so với `BuildConfig.APPLICATION_ID` của biến thể thay vì namespace. `FunctionalTest` tự tạo/xóa fixture cho từng ca, không cần bản ghi A12 từ phiên thử trước; các ca CSV/sửa email đã đổi tên để không ngụ ý chúng thử migration. Cả `FunctionalTest` và `RemainingCasesTest` chỉ cho thay đổi dữ liệu trong package `.remaining`; chạy bộ instrumentation trên debug chính sẽ bỏ qua các ca có thay đổi dữ liệu. Dùng script trên để tránh bỏ qua nhầm.

Ngày 23/12/2026, build/lint thành công và runner toàn bộ đạt **OK (10 tests)** từ dữ liệu sạch trên Medium Phone API 37.1: [log](ha_tang_runner_2026-12-23.txt). Đây gồm 1 kiểm tra package và 9 test chức năng; không tính scaffold thành test nghiệp vụ. [Log build/lint](ha_tang_build_2026-12-23.txt).

Migration A12→A13 vẫn được xác nhận bằng [đối chiếu nâng cấp riêng](doi_chieu_nang_cap.json), không thay bằng fixture chức năng. Không sửa schema/applicationId chính trong đợt sửa hạ tầng này.
