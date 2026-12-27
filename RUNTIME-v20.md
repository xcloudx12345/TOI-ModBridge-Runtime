# TOI v20 • Đọc tài nguyên mod trên Android

Dùng cho APK Ink v17 hoặc v17.1, game quốc tế 1.1.549 arm64. Gói đã ký. Chưa thử trực tiếp trong game trên điện thoại.

## Cài đặt và kiểm tra

1. Lưu tiến trình rồi thoát game. Giữ nguyên ba mod và thứ tự hiện có.
2. Vào Mod Manager → Quản lý runtime → Chọn gói. Mở TOI_v20.toirt trong Download/Quỷ Cốc Bát Hoang/Bản cài. Kiểm tra dòng “Gói v20 · 0429802c”.
3. Đóng hẳn ứng dụng rồi mở lại. Kiểm tra M Framework và Fatury ở menu, mở kính lúp, đổi trang phục và nghe thử âm thanh. Xuất ZIP chẩn đoán sau khi thoát. Nếu văng, xuất ZIP trước lần chơi kế tiếp.
4. Để quay lại, chọn TOI_v19.toirt, kiểm tra “Gói v19 · e94b2d36” rồi khởi động lại. Nút Dùng bản tích hợp đưa về bản kèm APK.

## Những gì thay đổi

Trong 372 tệp runtime, chỉ PortableMods.dll thay đổi so với v19. V20 giữ nguyên thứ tự nạp, các bản sửa chân dung, NPC và mốc khởi động. Ở phiên 17 giờ 33 ngày 26/12/2026, Wardrobe, M Framework rồi Fatury lần lượt hoàn tất InitModMain. Khi kiểm tra chân dung động, đoạn xử lý chung thử quy tắc của Fatury trước, sau đó mới tới MUSI và game nếu cần. Thứ tự thực thi này do mã xử lý quyết định.

V20 kiểm tra đường dẫn nguồn đã chuẩn hóa. Khi không có bản ghi đè hay dấu xóa, việc đọc tệp nguồn không phụ thuộc vào các liên kết trong thư mục riêng không dùng tới. Khi có bản ghi đè, dấu xóa, hoặc khi ghi và xóa, runtime kiểm tra cả hai đường dẫn riêng. Chỉ hai đường dẫn hệ thống /data/data và /data/user/0 được phép trỏ trực tiếp tới nhau sau khi xác minh thư mục đích. Liên kết bị chặn có thêm mốc [W20] component trong lỗi. Khi phát hiện liên kết bị chặn, Exists trả về false và thao tác đọc báo lỗi.

Với WAV và MP3 trong ModAssets/Fatury/Sounds/BG, nếu thiếu tên chính xác, runtime chỉ thử tệp cùng thư mục có tên khác chữ hoa thường khi có đúng một kết quả. Tôn trọng dấu xóa và bản ghi đè. Gói không bổ sung âm thanh. Phiên 17 giờ 33 thiếu 30 WAV và 6 MP3 theo đường dẫn mà Fatury gọi. Chưa xác định các tệp này thiếu từ gói nguồn hay trong khi nhập mod.

## Đọc log

Chạy tại máy bằng lệnh `python3 TOI_v20_diagnose.py ten-tep.zip`. Công cụ liệt kê thứ tự bắt đầu và trạng thái InitModMain, tách các lần kiểm tra đường dẫn khỏi danh sách âm thanh thiếu và đối chiếu PID cùng mã phiên. Công cụ giữ nguyên tín hiệu hệ thống. Chỉ ghi nhận dấu hiệu thoát bình thường khi thấy yêu cầu thoát Unity và hoàn tất dọn dẹp ngay trước SIGKILL trong cùng phiên, không có dòng fatal tương ứng. Nội dung tóm tắt trên panel do APK tạo nên vẫn có thể cảnh báo thoát bất thường.

## Kiểm thử

Đã xác minh chữ ký, thử nâng cấp v19 → v20 → v19 bằng bộ nạp Java của v17 trong môi trường mô phỏng và thử trực tiếp DLL trên .NET 8.0.6 Linux ARM64. Với 505 lượt truy cập trích từ log, mô phỏng thư mục riêng có liên kết và không có bản ghi đè hay dấu xóa, DLL cũ báo lỗi 505 lượt. V20 trả về đúng trạng thái 463 lượt có tệp và 42 lượt không thấy tệp. Đây là kiểm thử đường dẫn với tệp mẫu. Log v19 chưa ghi rõ thành phần nào là liên kết trên điện thoại. Chưa có bằng chứng quy hai lần văng của v18 cho lỗi này.
