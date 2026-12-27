# TOI v21 · Thứ tự nạp mod

## Cài đặt

1. Lưu tiến trình và thoát hẳn game. Cài đè TOI_R8_VietHoa_EN_Cuti_v21_Ink.apk trong Download/Quỷ Cốc Bát Hoang/Bản cài. Giữ nguyên dữ liệu ứng dụng. Nếu Android báo xung đột chữ ký, dừng lại và giữ bản đang cài.
2. Mở Mod Manager → Quản lý runtime. Nếu đang chọn gói v20 hoặc cũ hơn, chọn **Dùng bản tích hợp**. Khi thấy **Bản tích hợp · v21** hoặc **Gói v21 · 3ee0b222**, bạn đã chọn đúng bản.
3. Vào **Mod của tôi → Thứ tự nạp ⇅**. Dùng **↑ ↓** để di chuyển trong nhóm. Chạm **◇** để đánh dấu một dàn khung chưa được nhận diện. Chạm **◆** để bỏ đánh dấu. Các khung được xác định chắc chắn bằng mã hoặc DLL sẽ khóa trong nhóm đầu.
4. **Tự động** sắp lại theo quy tắc mặc định và đặt lại dấu tự chọn. **Hủy** bỏ các chỉnh sửa chưa lưu. Chọn **Lưu**, đóng hẳn game và trình quản lý rồi mở lại. Mod đã tắt vẫn giữ vị trí trong danh sách để dùng khi bật lại.

Bản APK đã có sẵn runtime v21. Nếu dùng APK v17 hoặc v17.1 và chỉ cần xếp tự động, vào Quản lý runtime → Chọn gói → TOI_v21.toirt rồi khởi động lại. Nút sắp xếp thủ công nằm trong APK v21. Có thể chọn lại TOI_v20.toirt để quay về runtime cũ, khi đó thứ tự v21 tạm thời không có hiệu lực.

## Thứ tự và giới hạn

Với 5 mod trong log 19 giờ 43 ngày 26/12/2026, thứ tự mặc định khi bấm Tự động là **Fatury → M Framework → MUSI DLC → Wardrobe → Tru Tiên**. Khi thêm mod mới, trình quản lý giữ vị trí đã lưu trong từng nhóm. Có thể dùng Tự động nếu muốn áp lại thứ tự mặc định cho toàn bộ danh sách.

Runtime nhận diện Fatury.dll, MOD_B98Qea.dll, MOD_ModExt.dll và MOD_Tc85Yz.dll. Panel còn xét tên hiển thị và cho phép bổ sung khung mới. Thứ tự gắn với mã mod trong kho. Game vẫn xử lý các phụ thuộc bắt buộc. Thứ tự này áp dụng lúc nạp mod, không quyết định thứ tự mọi sự kiện hay callback trong lúc chơi.

## Đối chiếu khi chơi

Sau khi thử vào game, xuất ZIP chẩn đoán trong Horus. Có thể đọc tại máy bằng lệnh sau.

    python3 TOI_v21_diagnose.py ten-tep.zip

Tìm dòng “Xếp thứ tự” có order_applied và xem dòng “Game nạp thành công” của cùng PID. Dòng InitModMain chỉ phản ánh việc khởi tạo mã. Mod dữ liệu có thể không xuất hiện ở dòng đó.

Ở phiên v20 PID 27346, game nạp Tru Tiên trước Fatury. Cả 5.242 dòng kiểm tra của Tru Tiên đều qua bước kiểm tra cấu hình. Log còn báo lỗi DungeonBase và UIDramaBase.UpdateUI. Chưa xác định được nguyên nhân thiếu sự kiện. V21 đã kiểm thử bằng mã mod từ log, với lớp mô phỏng game và bộ nạp Java cũ. Cần log sau khi chơi v21 để xác nhận kết quả trên Android.
