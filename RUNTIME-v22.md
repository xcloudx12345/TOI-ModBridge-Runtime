# v22 · Kiểm tra cốt truyện Trọng Sinh · Tru Tiên

Gói thử nghiệm cho bản quốc tế 1.1.549 ARM64 có bộ nạp module. Giữ APK hiện tại. Không cài gói này lên TapTap. V22 chỉ ghi chẩn đoán, chưa có bản sửa kích hoạt cốt truyện.

## Thử một phiên

1. Lưu và thoát game. Trong Mod Manager → Quản lý runtime → Chọn gói, mở TOI_v22.toirt ở Download/Quỷ Cốc Bát Hoang/Bản cài. Kiểm tra dòng Gói v22 · bc2d8eac.
2. Ghi lại danh sách mod cũ để dễ khôi phục. Chỉ bật Fatury rồi Tru Tiên. Lưu thứ tự, đóng hẳn game và Mod Manager rồi mở lại.
3. Tạo nhân vật ở ô lưu mới với thiết lập thế giới và hướng dẫn giống lần thử TapTap. Không mở hoặc lưu đè nhân vật chính khi đã tắt mod.
4. Ghi nhận lúc vào bản đồ, sau hướng dẫn và khi di chuyển bước đầu. Ở trong thế giới ít nhất 40 giây để có thêm mẫu. Nếu có sự kiện, ghi lại nó xuất hiện ở bước nào.
5. Xuất ZIP chẩn đoán vào Download/Horus ngay sau lần thử. Tránh mở lại game nhiều lần trước khi xuất. Có thể nhắn “xem log mới” và mô tả màn hình. Nếu game thoát bất ngờ, xuất luôn khi có thể.

Nếu sự kiện xuất hiện, thử lại với M Framework rồi từng mod phụ thuộc, mỗi lần dùng nhân vật thử mới và cùng thiết lập. Nếu chưa xuất hiện, giữ lại ZIP trước khi thử tổ hợp khác. Để quay lại, chọn Quản lý runtime → Dùng bản tích hợp, khôi phục danh sách mod cũ và khởi động lại.

## Cách đọc kết quả

Có thể dùng lệnh python3 TOI_v22_diagnose.py ten-tep.zip trong Horus. Tìm FMQkR0 trong phiên chơi có đúng PID. Mốc [W22] nằm trong events.jsonl hoặc managed.log. Các bộ đếm có giới hạn. Ô trống hoặc dấu ? thể hiện thiếu thông tin.

- input ghi số dòng và ID dạng số trước kiểm tra cấu hình. nonNumeric đếm giá trị thiếu hoặc không đọc được dưới dạng số nguyên. LocalText có thể dùng key riêng. Đối chiếu với configuration-row-isolation.json cùng PID.
- fort, drama và dungeon so khớp các ID với bảng game khi đã vào thế giới. registered kiểm tra danh sách kích hoạt hội thoại. scanned nhỏ hơn total nghĩa là mới đọc một phần. unseen là mẫu các ID chưa thấy.
- index đối chiếu các ID kỳ ngộ đã tìm thấy với nhóm đúng loại trong itemsInType. partial=1 là mẫu chưa đủ. types ghi tối đa 20 bộ ID/loại/có trong nhóm. ID trùng giữa mod hoặc đổi trong quá trình gộp có thể làm sai lệch đối chiếu.
- map ghi số dòng trùng ID trên tổng số dòng ở ba danh sách trigger6, trigger10 và trigger11, kèm tối đa 12 ID mỗi danh sách. Các mẫu ở lần kiểm tra thứ 1, 6, 31, 121 và 181 trong thế giới. Đây là ảnh chụp trạng thái, chưa cho biết kết quả xét điều kiện hay thời điểm gọi từng sự kiện.
- open và dialogue so ID với các dòng DramaDialogue đầu vào khi bộ ghi hội thoại của M hoạt động. Thiếu M có thể khiến hai mốc này vắng mặt. Việc kiểm tra bảng và danh sách bản đồ chạy độc lập qua Fatury.

Module không ép mở sự kiện, không gọi lại bộ xét điều kiện và không ghi vào save. Kiểm thử mô phỏng chưa xác nhận hành vi trong game trên Android.
