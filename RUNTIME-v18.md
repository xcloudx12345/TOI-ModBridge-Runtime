# Runtime v18 cho Ink v17 và v17.1

Lưu tiến trình và thoát game. Mở Mod Manager → Quản lý runtime → Chọn gói → TOI_v18.toirt. Sau khi thấy “Gói v18 · 28254292”, đóng hẳn game và trình quản lý rồi mở lại. Giữ M Framework 4.00 và MUSI Wardrobe 3.25. Nếu cần quay lại, chọn Dùng bản tích hợp rồi khởi động lại.

## Lỗi M Framework mất nút ngoài menu

Trong ZIP 110014, phiên v16 PID 10272 báo khởi tạo thành công. Ba phiên v17 PID 30094, 12806 và 14305 báo lỗi nội bộ M Framework tại managed.log dòng 5853, 6091 và 6730. Ngay sau mỗi dòng là lỗi Dobby -1. Trạng thái InitModMain bên ngoài vẫn báo thành công. PID 13644 kết thúc bằng SIGABRT trước khi ghi được kết quả khởi tạo. ZIP thiếu stack native để kết luận nguyên nhân lần thoát này.

V17 đăng ký riêng WorldSpecialModNpcAddWorld.InitNpc trước khi M Framework khởi tạo. DLL MOD_B98Qea trong gói 3793092786 cũng đăng ký Harmony cho hàm này qua FrameworkNpcCreationBoundaryPatch. Kết quả thử v18 củng cố giả thuyết xung đột tại InitNpc, dù stack lỗi v17 không ghi tên hàm đích.

V18 đưa InitNpc về cùng chuỗi Harmony với M Framework và giữ cách chờ dữ liệu NPC theo thế giới của v17. Phần chờ không nhận đối tượng gốc từ tham số của InitNpc. Khi tiếp tục sẽ lấy lại module từ thế giới đang hoạt động. Chỉ BridgeRuntime.dll và MobileMusiRuntime.dll thay đổi so với gói v17 đã phát hành.

## Kiểm tra

Dựng bằng `bash build.sh module 18` theo README. Đã kiểm tra 22 điều kiện trên mã IL, mô phỏng chờ và hủy tạo NPC, chân dung, chữ ký, cập nhật bằng bộ nạp v17 với thư mục thử, khởi động lại và quay về bản tích hợp.

Ngày 26/12/2026, người dùng xác nhận M Framework đã nạp được trên Android với module v18. Dùng v18 làm mốc đối chiếu cho các bản cập nhật tiếp theo. Các thao tác tạo NPC, phóng to chân dung và đổi trang phục trên v18 vẫn cần kiểm tra riêng. Nếu còn lỗi, xuất ZIP mới ngay sau lần thử. Kiểm tra cùng PID trong v11-game.log và managed.log với các mốc module.active v=18 prep=false, [W18] npc.shared và kết quả khởi tạo riêng của M Framework. Công cụ src/diagnose.py nhận diện riêng kết quả này.
