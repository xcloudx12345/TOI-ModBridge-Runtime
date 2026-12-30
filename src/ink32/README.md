# Ink v32

APK tích hợp đúng runtime của TOI_v32.toirt và giữ khóa phiên Unity của v31.1. Nếu đang chọn gói rời cũ, chuyển sang Dùng bản tích hợp rồi khởi động lại trước khi nhập mod dùng BC7. Xem thêm ../bc7/README.md.

Danh sách giữ một thẻ mở cho mỗi vùng danh sách. Mở thẻ khác tự thu thẻ cũ, kể cả khi đang đọc mô tả. Dùng chung bitmap gốc của ảnh đại diện, căn giữa và giữ tỷ lệ, giới hạn 42% chiều cao màn hình và 300 dp. Thu lại sẽ gỡ khung ảnh lớn. Mod không có ảnh vẫn giữ chữ đại diện. Nút Bật/Tắt và Gỡ hoạt động riêng.

Dựng từ thư mục out/apk32 mới, dùng các tệp Java, script, tests, scroll, base.json, runtime.zip, module.pub, scan.exe và thư mục patched của out/ink32 (bộ dựng v31.1). Chép đè các tệp trong src/ink32. Chép TOI_v32.toirt từ out/bc7 và ba tệp patched/{runtime.zip,BridgeRuntime.dll,BundlePreparation.dll} từ cùng bộ dựng vào đúng đường dẫn tương ứng. Dùng APK v31.1 đã xác minh, sha256 5527691bbcf3a1b61b9406520370b410c90a21a61b4a8dcc3a393f73985906d1. Kiểm tra đường dẫn trong env. Chạy bash build32, kiểm tra chứng chỉ và SHA-256 trước khi đổi tên tệp tạm sang tên phát hành.

Đã thử ngoại tuyến 10.000 lần chuyển thẻ, 750 bố cục ảnh, 540 bố cục nút sáng tối, 2.048 mod, khóa phiên, cài và khôi phục runtime. Đọc được mô tả 23/23 mẫu. Bài kiểm tra JVM từ DEX dùng ASM tính lại stack frame của ModCache do dex2jar sinh sai kiểu trong bản chuyển đổi thử nghiệm. APK không qua bước chuyển đổi này. Kiểm tra 54.656 mục APK, chữ ký v2/v3, căn chỉnh, runtime dự phòng và mã SHA-256. Chưa cài hay thử giao diện và gameplay trên Android.
