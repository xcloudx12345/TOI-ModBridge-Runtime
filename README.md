# Quỷ Cốc Bát Hoang quốc tế · Ink v24 và module v25

Bản này dành cho game 1.1.549 ARM64, Unity 2022.3.62f2c1. Repo lưu mã nguồn phần sửa runtime, bộ nạp module, panel Ink, công cụ dựng và kiểm thử. Cần APK v16 Ink Dynamic hoặc runtime gốc trích từ v16 để dựng. APK game, thư viện bên thứ ba, mod và dữ liệu người chơi nằm ngoài Git. Thư mục history lưu một số bản sửa cũ để tra cứu.

## Sử dụng

1. Lưu tiến trình, thoát game rồi giữ APK Ink v24 và chọn module v25. [Xem hướng dẫn thử sự kiện và kết quả rà soát](RUNTIME-v25.md). Bản tích hợp là v21. Giữ nguyên MUSI Wardrobe 3.25 và M Framework 4.00.
2. Khi có bản cập nhật, vào Mod Manager → Quản lý runtime → Chọn gói và chọn tệp .toirt. Chờ thông báo xác nhận, đóng hẳn game và Mod Manager rồi mở lại. Dùng mục này riêng với chức năng nhập mod ZIP.
3. Để quay lại, chọn Dùng bản tích hợp và khởi động lại. Nếu lần nạp bị ngắt trước khi hàm khởi tạo bridge trả về, lần mở sau sẽ chọn bản tích hợp. Crash muộn trong game cần quay lại thủ công. Bản tích hợp không thay đổi khi nhập gói.
4. Thử mở nhân vật, phóng to, đổi trang phục, chuyển thẻ nhiều lần và quan sát chuyển động. Kiểm tra NPC trên thế giới thử mới và thử hủy tạo. Nếu có lỗi, xuất ZIP chẩn đoán mới trong Horus. Chạy `python3 src/diagnose.py duong-dan.zip` để đối chiếu PID, runtime, mốc W16 và W17.

## Dựng bản cập nhật

Cần Bash, Python 3.11+, Mono với mcs, Mono.Cecil 0.11, JDK 17 và OpenSSL. Đặt CECIL trỏ đến đường dẫn tuyệt đối của Mono.Cecil.dll, MONO_PATH chứa thư mục tương ứng và TOI_KEYS trỏ đến thư mục khóa riêng. Dùng đường dẫn tuyệt đối cho các biến môi trường.

```bash
export TOI_BASE_RUNTIME=/path/to/runtime-v16.zip
bash build.sh module 25
```

Đặt DOTNET8 trỏ đến dotnet 8 để chạy thêm các bài kiểm thử hội thoại và tải lại thế giới. Sửa Routes.cs, Live.cs hoặc fix17.cs trong src trước khi tăng phiên bản. Khi không chỉ định số, script dùng nhãn nội bộ v21. Luôn chỉ định phiên bản mới khi phát hành. Bản dựng nằm trong thư mục riêng dưới out. Chỉ phát hành tệp TOI_v*.toirt đã kiểm tra. Tệp test-update.toirt chỉ là dữ liệu kiểm thử. Gói chứa trọn runtime.zip gồm 372 tệp, có chữ ký RSA 3072 SHA-256 trên bảng phiên bản, đích, mã SHA-256 toàn ZIP và từng tệp. Giới hạn 64 MiB nén, 192 MiB sau giải nén. Có thể chọn lại phiên bản đã ký từ v17. Không có tải tự động qua mạng.

Để dựng APK, đặt APK trỏ đến v16, ANDROID_JAR trỏ đến android.jar API 34, BT trỏ đến thư mục có d8.jar và apksigner.jar. Đặt CLASSPATH chứa smali, baksmali 2.5.2 và các phụ thuộc. Chạy `bash build.sh apk`. Để chỉ cập nhật thư viện trên Ink 21.3 đã ký, xem [hướng dẫn native v24](RUNTIME-v24.md). Có thể chạy `bash audit.sh` trong thư mục đầu ra APK nếu đã cài pyelftools. Các bài test14, test15, test16 và test_timeline dùng ZIP cũ riêng trên máy. Bộ kiểm tra Mesh.cs cần ward.dll.

Cần dựng APK mới khi thay UI Android, bộ nạp Java, khóa công khai, thư viện native nằm ngoài runtime.zip hoặc đổi nền game. Phần chuẩn bị mod và phần chạy game đều kiểm tra chữ ký và dùng cùng bản đã chọn sau khi khởi động lại. Thay gói giữa phiên không thay DLL đang chạy. ZIP nén sẵn trong APK giữ vai trò dự phòng.

## Khóa ký và khôi phục

backup/signing.enc chứa test.p12, pass, module.pem và module.pass. Dùng AES-256-GCM và PBKDF2-HMAC-SHA256 với 600.000 vòng. Mật khẩu mở bản sao được giữ riêng trên máy và trong GitHub Actions Secret TOI_SIGNING_RECOVERY. Chỉ chạy trên máy tin cậy. Người có quyền sửa workflow có thể dùng secret để mở bản sao. Không in giá trị ra log. Giữ bản ngoại tuyến của recovery.pass vì giao diện GitHub không đọc lại giá trị này.

```bash
umask 077
java backup/Vault.java restore /private/new-directory backup/signing.enc /private/recovery.pass
```

Thư mục đích phải chưa tồn tại. Khóa module phải khớp module.pub đã ghim trong APK. Xem [kết quả kiểm tra](VERIFICATION.md).
