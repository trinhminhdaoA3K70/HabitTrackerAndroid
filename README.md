# Habit Tracker – Android

Ứng dụng Android độc lập, chạy offline. Dữ liệu thói quen được lưu trên thiết bị bằng WebView LocalStorage.

## Tính năng
- Thêm, sửa, xóa thói quen và chọn màu.
- Đánh dấu hoàn thành theo ngày.
- Lịch tuần/tháng, chuỗi ngày liên tiếp và thống kê.
- Hoạt động offline, không yêu cầu quyền Internet.

## Tạo APK
### Cách tự build bằng Android Studio
1. Giải nén dự án.
2. Mở thư mục `HabitTrackerAndroid` bằng Android Studio.
3. Chờ Gradle Sync, cài Android SDK Platform 35 nếu được yêu cầu.
4. Chọn **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

### Build tự động bằng GitHub Actions
1. Tạo repository GitHub và tải toàn bộ nội dung thư mục này lên nhánh `main`.
2. Mở tab **Actions**, chọn workflow **Build Android APK**, nhấn **Run workflow**.
3. Khi workflow hoàn tất, tải artifact `HabitTracker-debug-apk` để lấy APK.

## Cài đặt trên Android
Chép `app-debug.apk` vào điện thoại, mở tệp và cho phép cài ứng dụng từ nguồn này nếu Android hỏi. Đây là bản debug để cài thử, chưa phải bản phát hành ký số cho Play Store.

## Lưu ý dữ liệu
Dữ liệu lưu cục bộ trong vùng dữ liệu riêng của ứng dụng. Gỡ cài đặt ứng dụng hoặc xóa dữ liệu ứng dụng có thể làm mất dữ liệu đã lưu.
