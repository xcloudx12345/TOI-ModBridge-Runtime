# Ink 21.2 · Quyển trục tu tiên và thứ tự nạp mod

## Cài đặt

1. Lưu tiến trình và thoát hẳn game. Cài đè TOI_R8_VietHoa_EN_Cuti_v21_2_Ink.apk trong Download/Quỷ Cốc Bát Hoang/Bản cài. Giữ nguyên dữ liệu ứng dụng. Nếu Android báo xung đột chữ ký, dừng lại và giữ bản đang cài.
2. Mở Mod Manager → Quản lý runtime. Nếu đang chọn gói v20 hoặc cũ hơn, chọn **Dùng bản tích hợp**. Khi thấy **Bản tích hợp · v21** hoặc **Gói v21 · 3ee0b222**, bạn đã chọn đúng bản.
3. Vào **Mod của tôi → Thứ tự nạp ⇅**. Tìm mod bằng tên, mã hoặc vị trí. Ví dụ, gõ tru tien để tìm Tru Tiên hoặc #125 để chọn hàng 125. Số bên trái là vị trí trong danh sách đầy đủ.
4. Chạm tên mod. Nhập số đích rồi bấm **Chuyển**, hoặc chọn **Đầu nhóm** hay **Cuối nhóm**. Để chọn bằng tên, bấm **Đặt trước / sau mod khác**, chọn **Đặt trước** hoặc **Đặt sau** ở cuối màn hình rồi tìm và chạm mod làm mốc. Hàng vừa chuyển sẽ có viền nổi bật.
5. Mũi tên ↑ ↓ di chuyển từng hàng khi không lọc và màn hình đủ rộng. Danh sách trên 24 mod có thanh cuộn nhanh. Khung đã xác định bằng DLL hoặc mã được giữ ở nhóm đầu. Chạm tên khung mới và chọn **Đánh dấu dàn khung** nếu cần.
6. **Hoàn tác** khôi phục tối đa 32 thay đổi liên tiếp trước khi lưu. **Tự động** xếp lại toàn bộ và đặt lại các dấu tự chọn. **Hủy** trong màn chọn mốc quay lại danh sách. **Hủy** ở danh sách chính bỏ bản nháp. Chọn **Lưu** rồi khởi động lại game để áp dụng.

Ink 21.2 dùng runtime v21. Các nút mặt trời và mặt trăng vẫn chuyển được giữa nền sáng và tối. Nếu dùng APK v17 hoặc v17.1 và chỉ cần xếp tự động, vào Quản lý runtime → Chọn gói → TOI_v21.toirt rồi khởi động lại. Cài APK Ink 21.2 để dùng toàn bộ các thao tác thủ công. Có thể chọn lại TOI_v20.toirt để quay về runtime cũ, khi đó thứ tự v21 tạm thời không có hiệu lực.

## Thứ tự và giới hạn

Với 5 mod trong log 19 giờ 43 ngày 26/12/2026, thứ tự mặc định khi bấm Tự động là **Fatury → M Framework → MUSI DLC → Wardrobe → Tru Tiên**. Khi thêm mod mới, trình quản lý giữ vị trí đã lưu trong từng nhóm. Có thể dùng Tự động nếu muốn áp lại thứ tự mặc định cho toàn bộ danh sách.

Runtime nhận diện Fatury.dll, MOD_B98Qea.dll, MOD_ModExt.dll và MOD_Tc85Yz.dll. Panel còn xét tên hiển thị và cho phép bổ sung khung mới. Thứ tự gắn với mã mod trong kho. Game vẫn xử lý các phụ thuộc bắt buộc. Thứ tự này áp dụng lúc nạp mod, không quyết định thứ tự mọi sự kiện hay callback trong lúc chơi.

## Đối chiếu khi chơi

Sau khi thử vào game, xuất ZIP chẩn đoán trong Horus. Có thể đọc tại máy bằng lệnh sau.

    python3 TOI_v21_diagnose.py ten-tep.zip

Tìm dòng “Xếp thứ tự” có order_applied và xem dòng “Game nạp thành công” của cùng PID. Dòng InitModMain chỉ phản ánh việc khởi tạo mã. Mod dữ liệu có thể không xuất hiện ở dòng đó.

Ở phiên v20 PID 27346, game nạp Tru Tiên trước Fatury. Cả 5.242 dòng kiểm tra của Tru Tiên đều qua bước kiểm tra cấu hình. Log còn báo lỗi DungeonBase và UIDramaBase.UpdateUI. Chưa xác định được nguyên nhân thiếu sự kiện. V21 đã kiểm thử bằng mã mod từ log, với lớp mô phỏng game và bộ nạp Java cũ. Cần log sau khi chơi v21 để xác nhận kết quả trên Android.
