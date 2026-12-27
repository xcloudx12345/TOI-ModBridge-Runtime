# Ink 21.3 · Trục sơn thủy

Mở **Download → Ink_21_3.png** để xem cả ba bố cục. Các tệp đuôi _Sang, _Toi và _Xep_mod là ảnh riêng. Đây là ảnh dựng dùng dữ liệu mẫu. Khi chạy, panel hiển thị ảnh bìa, thông tin tệp và trạng thái thật của từng mod. Hàng có nhiều thông tin sẽ cao hơn.

Bản cài nằm trong **Download → Quỷ Cốc Bát Hoang → Bản cài → TOI_R8_VietHoa_EN_Cuti_v21_3_Ink.apk**. Lưu tiến trình và đóng game trước khi cài đè. Nếu Android báo xung đột chữ ký, giữ nguyên ứng dụng và dữ liệu hiện có.

- Chạm mặt trời hoặc mặt trăng để đổi sáng tối.
- Chạm dấu Bật hoặc Tắt để đổi trạng thái mod. Nút Gỡ bên cạnh vẫn mở hộp xác nhận.
- Vào **Thứ tự nạp**, tìm tên hoặc nhập #125 để đến hàng 125. Chạm vào tên mod để chọn vị trí hoặc đặt trước hay sau một mod khác. Dàn khung nằm ở nhóm đầu. Bấm **Lưu** và khởi động lại game để áp dụng.
- **Quản lý runtime** nằm dưới danh sách. Nếu đã sử dụng v21 trên Ink 21.2, giữ nguyên lựa chọn đó. Nếu đang dùng gói cũ hơn v21, chọn **Dùng bản tích hợp** để dùng tính năng xếp mod.

## Tạo lại ảnh trong kho mã nguồn

Từ thư mục gốc, chạy lần lượt hai lệnh sau với Pillow, Noto Serif Display, Noto Sans, Noto Serif và DejaVu Sans đã cài. Ảnh xem trước ở out/Ink_21_3.png.

    python3 history/silk.py
    python3 history/silk_preview.py
