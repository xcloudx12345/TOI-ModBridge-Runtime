# V23 · Theo dõi kỳ ngộ Tru Tiên trên bản quốc tế 1.1.549 ARM64

Gói chẩn đoán dùng với APK có bộ nạp runtime. V23 chưa sửa lỗi cốt truyện. Không cài lên TapTap. Không thay đổi thứ tự nạp, dữ liệu mod, điều kiện kích hoạt hay save.

## Thử một lần

1. Thoát game. Trong Mod Manager → Quản lý runtime → Chọn gói, mở Download/Quỷ Cốc Bát Hoang/Bản cài/TOI_v23.toirt. Kiểm tra v23 · c0a99f66. Giữ Fatury đứng trước Tru Tiên và chỉ bật hai mod như lần thử 05:31:24.
2. Đóng hẳn game và trình quản lý rồi mở lại. Tạo nhân vật ở ô lưu mới, dùng cùng thiết lập và lựa chọn hướng dẫn như trên TapTap. Giữ nguyên ô lưu chính.
3. Ghi nhận có hiện bìa hoặc lối vào Tru Tiên khi vào bản đồ, sau hướng dẫn và sau bước di chuyển đầu tiên hay không. Ở trong thế giới khoảng 40 giây rồi xuất ZIP vào Download/Horus. Nếu bị văng, xuất ngay khi có thể.
4. Nếu cần quay lại, chọn lại TOI_v22.toirt hoặc Dùng bản tích hợp, rồi đóng hẳn và mở lại.

## Đọc kết quả

Dùng python3 TOI_v23_diagnose.py ten-tep.zip trong Horus. Kiểm tra module.active v=23 prep=false của đúng PID. Đọc các dòng [W23] FMQkR0 trong events.jsonl. Công cụ giữ cả bản ghi lặp khi đọc lại ZIP v22.

- before đo khi đã đọc dữ liệu nguồn, trước kiểm tra dòng. loaded, partial hoặc merge_failed là trạng thái sau khi hàm gộp trả về. first-frame chỉ có khi đồng hồ chạy trước lúc vào thế giới. world-1, world-31 và world-181 là các lần lấy mẫu trong thế giới.
- source đếm ID âm, ID bằng 0, các loại sự kiện và số bộ trường có thể đối chiếu. Dấu âm tự nó không chứng minh ID sai.
- lookup so khóa allConfDic và ID trong đối tượng. base đọc allConfBase. typed đọc _allConfList. extended đếm dòng có isModExtend, không xác định riêng chủ sở hữu. So với mẫu trước gộp để phát hiện ID đã tồn tại.
- signatures so dấu vết tạm thời của trigger, condition và function. Chỉ tính bộ trường đủ dài và duy nhất ở hai phía. differentId gợi ý đổi ID, có thể trùng ngẫu nhiên. Không khớp cũng có thể do trường bị chuyển đổi. Không ghi nội dung kịch bản.
- buckets đọc itemsInType theo loại ở đầu vào, danh sách thực tế và loại 6, 10, 11, kể cả khi typed không có ID trùng. partial=1 hoặc scanned nhỏ hơn total báo chưa kiểm tra đủ. map đo riêng ba danh sách trigger6, trigger10 và trigger11. unavailable và dấu ? có nghĩa là thiếu dữ liệu.

Kiểm tra mô phỏng .NET 8 và bộ nạp Java không thay thế lần thử trong game. Khi thiếu M Framework, nhật ký mở hội thoại có thể không hoạt động.
