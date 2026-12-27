# Ink v24 · Sửa nhập bảng mod từ cache trên bản quốc tế 1.1.549 ARM64

## Cách dùng

1. Sao lưu save quan trọng rồi đóng game và Mod Manager. Cài đè Download/Quỷ Cốc Bát Hoang/Bản cài/TOI_v24_Ink.apk lên Ink 21.3. Không gỡ ứng dụng hoặc xóa dữ liệu. Nếu báo xung đột chữ ký hay thiếu dung lượng, dừng cài và giữ nguyên bản đang dùng.
2. Giữ gói v23 · c0a99f66 trong Quản lý runtime để đo kết quả. Nếu đã quay về bản tích hợp, chọn lại TOI_v23.toirt rồi đóng hẳn và mở lại. V24 thay thư viện gốc trong APK, nên số phiên bản trong panel và số của module vẫn như trước. Không có gói TOI_v24.toirt đi kèm.
3. Chỉ bật Fatury rồi Tru Tiên. Tạo nhân vật ở ô lưu mới với thiết lập và lựa chọn hướng dẫn như lần thử TapTap. Chờ khoảng 40 giây trên bản đồ và thử đi bước đầu. Ghi nhận bìa hoặc lối vào Tru Tiên có tự hiện không. Xuất ZIP vào Download/Horus trước khi quay lại màn hình chính hoặc đổi thế giới nếu có thể. Nếu bị văng, xuất ngay khi có thể. Không mở save chính trong lần kiểm tra này.

## Kết quả điều tra

ZIP guigu-diagnostics-20261227-063419.zip, PID 12914, module v23. Cả ba lượt nạp trong cùng tiến trình đều kiểm tra 5.242 dòng thành công, nhưng sau gộp vẫn khớp 0/65 ID kỳ ngộ, 0/652 ID hội thoại và 0/19 ID phó bản từ cache. Ở lượt đầu, bảng kỳ ngộ giữ nguyên 826 dòng, 0 dòng mở rộng. Không có dấu vết trùng trong số 64 bộ trường đủ để so sánh. Đã quét cả 11 nhóm khi bảng hoàn tất khởi tạo và khi vào thế giới. 44 sự kiện đầu vào thuộc loại 1 và 21 thuộc loại 4. Ba danh sách 6, 10, 11 riêng lẻ không đủ để đo mod này. Số hội thoại tăng từ 22.564 lên 22.588 trong khi có 25 dòng JSON riêng của DramaDialogue. Chưa có đối chiếu từng ID của JSON.

Bộ đọc native truy vấn entries và count của Dictionary. Cả hai trường không có tên đó trong bản quốc tế, khiến bộ đọc chuyển danh sách cặp khóa và giá trị rỗng sang bước tìm id. Bộ ghi cảnh báo chỉ in 15 lỗi đầu vào runtime.log. Vì thế 15 dòng LocalText và lỗi DungeonBase cuối trong runtime.json không phản ánh đầy đủ số dòng bị ảnh hưởng. V24 đổi sang _entries và _count, đồng thời sửa bộ đếm chẩn đoán dùng _count và _freeCount. Giữ nguyên cách xét ID âm, điều kiện cốt truyện và thứ tự mod.

Dòng world_error ở sự kiện 590 xuất hiện sau DestroyModMain của Fatury. Các phép đo thế giới lần đầu đã hoàn tất. Lỗi đọc này có thể làm ngừng các lần đo thế giới tiếp theo trong cùng tiến trình. Android ghi SIGKILL 9 nhưng không có trace xác định nguyên nhân.

## Xác nhận

Trong runtime.log tìm ConfMgr.Init v24. Trong v11-game.log kiểm tra module.active v=23 prep=false của đúng PID. So sánh [W23] phase=loaded, first-frame và world-1 trong events.jsonl. Mục tiêu là 65/65 ID FortuitousEvent có trong bảng và được phân nhóm, đồng thời kiểm tra 652 ID DramaDialogue và 19 ID DungeonBase. Nếu vẫn thiếu, kiểm tra Bad ID in và các lỗi khởi tạo dòng. Có thể đọc ZIP bằng python3 TOI_v24_diagnose.py ten-tep.zip trong Horus. Chưa có kết quả chơi thực tế trên v24.

## Kiểm thử bản dựng

Đặt APK trỏ tới bản Ink 21.3 đã ký, dùng BT và TOI_KEYS như hướng dẫn của repo. Chạy bash build-native24.sh. Kiểm tra độc lập bằng python3 src/tests/native24.py scan.exe TapTap3d18.apk Ink21.3.apk TOI_v24_Ink.apk với Mono, Capstone và pyelftools. Dùng scan.exe dựng từ src/scan.cs. Chỉ thay lib/arm64-v8a/libggbhbridge.so trong 54.652 mục. Đã kiểm chữ ký v2, v3 và đối chiếu chứng chỉ với Ink 21.3.
