# Bản sửa bảo trì cho Ink v31.1

Bản này dùng nguyên runtime v31. Chỉ lớp StorageState31 trong classes2.dex thay đổi. Manifest cho thấy trình chọn tệp, các dịch vụ và OverrideActivity dùng chung tiến trình mặc định. v31 chặn cả tiến trình chưa hề có Activity, vì dấu PID rảnh chỉ xuất hiện khi hủy Activity cuối cùng. Không có log mới để xác định dịch vụ cụ thể trên thiết bị.

Lớp theo dõi giữ khóa tệp riêng khi có Activity Unity, kể cả khi chuyển nền hoặc đổi cấu hình. Hệ điều hành nhả khóa nếu tiến trình chết. Hai tác vụ kiểm tra khóa tại thời điểm bắt đầu. Mod Manager vẫn dùng cơ chế busy và các khóa kho sẵn có. Tìm storage31.1 trong v11-game.log và v11-manager.log để kiểm tra. Không xóa tệp khóa khi game đang chạy.

Trong thư mục dựng out/ink32, dùng bản sao đầu vào Java, tests, script, ảnh, runtime và các DLL đã vá của out/ink31. Chép đè nội dung thư mục này. Nạp source ./env32, chạy bash dex.sh, bash module-test.sh và bash release32 trong thư mục dựng sạch. Kiểm tra tên OUTPUT và FINAL trước khi phát hành. release32 dùng APK v31 đã xác minh, so sánh 166 lớp sau khi dịch ngược và tạo tệp tạm. Chỉ đổi sang tên phát hành sau khi xác nhận chữ ký, CRC và SHA-256. Bộ kiểm thử bash tests/lifecycle.sh chạy nhiều JVM riêng với callback Android giả lập và khóa tệp thật. Chưa thử trên game và chưa thao tác trên kho mod người dùng.
