# TOI v19 • Theo dõi lúc khởi động

Gói chẩn đoán cho APK Ink v17 và v17.1, game quốc tế 1.1.549 arm64. Giữ bản sửa InitNpc của v18. Chưa xác định nguyên nhân hai lần văng và chưa thử v19 trong game trên Android.

## Cách thử

1. Lưu tiến trình nếu đang chơi và thoát game. Giữ nguyên các mod cùng thứ tự nạp. Không cần xóa dữ liệu hay cài lại APK.
2. Trong Mod Manager → Quản lý runtime → Chọn gói, mở TOI_v19.toirt. Kiểm tra dòng “Gói v19 · e94b2d36”. Đóng hẳn ứng dụng rồi mở lại và chạy game.
3. Nếu văng, mở trình quản lý, vào Chẩn đoán và xuất ZIP ngay trước khi bấm chơi lại. Gửi đường dẫn ZIP trong Download/Horus. Nếu vào được menu, đợi M Framework và Fatury hiện rồi xuất một ZIP để đối chiếu.
4. Muốn trở về v18, chọn lại TOI_v18.toirt và khởi động lại. Dòng xác nhận là “Gói v18 · 28254292”. Nút Dùng bản tích hợp sẽ về runtime đi kèm APK.

## Đọc kết quả

V19 ghi cặp patch.begin và patch.end quanh tối đa 96 lượt Apply đầu tiên trên luồng khởi tạo MOD_B98Qea. Tên ghi lại là tên callback, có thể là tên do Harmony sinh ra. Sau khi M hoặc Fatury báo InitModMain hoàn tất, v19 ghi một lần cho mỗi mốc tick.begin, dlc.return, tick.return, present.begin và present.return. Các mốc này theo dõi vòng cập nhật của runtime. Chúng không xác nhận từng mod đã sẵn sàng. Việc ghi log có thể ảnh hưởng thời gian khởi động. Thiếu mốc kết thúc chỉ giúp thu hẹp phạm vi điều tra.

Công cụ đọc ZIP chạy tại máy qua python3 TOI_v19_diagnose.py ten-tep.zip. Công cụ tách phiên theo PID và mã phiên, loại kết quả thoát cũ hơn sự kiện cuối, phân biệt FileAccess với EACCES và đếm tệp âm thanh Fatury thiếu theo đường dẫn.

## Đối chiếu bản 11 giờ 30 ngày 26/12/2026

Cả ba lần đều nạp v18. PID 26159 nhận SIGABRT trong khi M Framework khởi tạo, chưa thấy Fatury vào InitModMain. PID 28002 nhận SIGSEGV sau khi Fatury báo hoàn tất InitModMain. PID 28617 có thông báo riêng của M Framework xác nhận runtime khởi tạo xong. Hai phiên sau đều báo thiếu cùng 36 tệp âm thanh. Android không cung cấp trace cho hai lần văng. gameExitLog thuộc PID 28617.

Đã kiểm tra chữ ký, so sánh 372 tệp với v18 và thử bộ nạp Java v17 trong thư mục mô phỏng qua các bước v18 → v19 → v18. Hai tệp thay đổi là BridgeRuntime.dll và MobileMusiRuntime.dll.
