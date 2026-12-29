# Ink v30 cho APK v29, 1.1.549 arm64

Ở phiên 23314 ngày 28/12/2026, giờ GMT+7, DestroyModMain hoàn tất lúc 18:12:05.279. Bốn cảnh báo lúc 18:12:05.593–596 xuất phát từ MobileMusiRuntime.Tick khi g.world, g.mod và g.ui chưa dùng được. Lần cấu hình thứ ba vẫn hoàn tất. Sau lần đóng tiếp theo lúc 18:12:20.966, lần cấu hình thứ tư đi đến mốc Last lúc 18:12:21.053. Android ghi SIGABRT lúc 18:12:21.715, không có trace. Các mốc này chưa xác định được hàm gây abort.

Module tạm dừng Update, LateUpdate và hai callback camera của Juhao từ đầu DestroyModMain. Khi InitModMain kết thúc vòng duyệt bình thường, chỉ lượt mới nhất được mở lại. Nếu cả lệnh khởi tạo bị ngắt, vòng cập nhật chờ lượt khởi tạo kế tiếp. Không thay đổi thứ tự mod hay nội dung bản dịch. Tìm [W30] trong managed.log để kiểm tra destroy.pause, init.begin, init.resume, init.stale và tiến độ Local theo từng 2.048 hàng.

Dựng trong thư mục trống bằng bash /đường/dẫn/repo/src/reload30/build.sh /đường/dẫn/runtime.zip với runtime.zip từ assets/modbridge của APK v29. Đặt CECIL, DOTNET8 và TOI_KEYS như bộ dựng runtime. Script kiểm tra SHA-256 v29 trước khi giải nén. Không dùng lệnh dựng mặc định v27 để thay thế bước này.

Đã kiểm tra 100 chu kỳ mô phỏng với phần truy cập Unity thay bằng bộ đếm, JIT 24 phương thức, bảy tài nguyên Việt hóa, kiểm thử runtime và trình nạp module v29. Chưa thử trong game. Khi thử, giữ bộ mod hiện tại, trở về màn hình chính và vào lại cùng save ít nhất hai lần. Xuất ZIP Horus trước khi mở lại nếu văng.

SHA-256 TOI_v30.toirt 131989608ca791a80a573cc36413fb7bf488e39cf8c0a42f6f2f10fc0dd09956
