# Ink v24 và module v25 cho bản quốc tế 1.1.549 ARM64

## Thử lại sự kiện đầu tiên

Giữ APK TOI_v24_Ink.apk. Trong Mod Manager → Quản lý runtime → Chọn gói, nhập TOI_v25.toirt từ Download/Quỷ Cốc Bát Hoang/Bản cài. Đóng hẳn game và trình quản lý, mở lại và kiểm tra v25 · 64d84541. Giữ thứ tự Fatury → Tru Tiên. Dùng bản sao ô lưu thử trước sự kiện, bước vào đúng ô cũ, xem ảnh lớn, đi hết hội thoại và kiểm tra sự kiện kế tiếp có tiếp tục đúng một lần hay không. Nếu lỗi, xuất ZIP Horus ngay sau lần thử. Có thể nhập lại gói v23 để so sánh. Dùng bản tích hợp sẽ quay về runtime v21 trong APK v24.

## Đã xác nhận từ log ngày 27/12/2026

- Phiên 06:34:19 trước sửa thư viện có ba lượt nạp trong cùng PID. Bảng game thiếu cả ba nhóm ID mod. Trình đọc log mới tách mỗi lần game chốt danh sách khởi tạo.
- Phiên 07:31:52, PID 28687, APK có dấu ConfMgr.Init v24 và module v23. Mẫu world-31 khớp 65/65 kỳ ngộ, 65 đúng nhóm, 652/652 hội thoại và 19/19 phó bản. Game giải mã thành công ảnh bìa và biểu tượng lối vào.
- Lỗi NullReferenceException trong đường gọi UIDramaBase.UpdateUI xuất hiện từ 07:30:58, lần ghi cuối 07:31:30. Lúc 07:31:47 game tìm tài nguyên ui_dramabigtexture_en, sau đó Android báo SIGABRT lúc 07:31:48. Không có stack native tại thời điểm thoát. Cảnh báo biến thể tiếng Anh chưa đủ kết luận thiếu ảnh.

## Bản sửa và giới hạn

Đã đối chiếu Fatury.dll 95.744 byte, SHA-256 bắt đầu 451f7e7d, với DLL được nạp trong log. Fatury.Casino.JcK đăng ký Postfix nhận __instance trên UIDramaBase.UpdateUI. Hàm gốc không cần đọc đối tượng đầu vào. Trong chín nơi gọi trực tiếp, UIDramaBigTexture và UIDramaDialogue không đặt lại thanh ghi đối tượng sau khi gọi hàm khác. Việc chuyển giá trị đó thành đối tượng IL2CPP có thể lỗi trước khi Fatury nhận được hội thoại.

V25 chuyển riêng callback này sang chín lớp màn hình cụ thể. Mỗi màn hình vẫn chạy UpdateUI của game. Sau đó module gọi hàm Postfix gốc của Fatury nếu có dữ liệu hội thoại. Thời điểm chạy muộn hơn so với khi vừa xong hàm cơ sở. Cần kiểm tra hiệu ứng và lựa chọn hội thoại thực tế. Không sửa save, không ép kích hoạt sự kiện. Tìm [W25] drama.ready targets=9 và các mốc begin, return, no_item, error. Chưa có phiên chơi v25 để xác nhận hết văng.

Bộ theo dõi Tru Tiên xóa ID, bộ đếm và trạng thái cũ khi Fatury bị hủy. Lỗi đọc thế giới được ghi lại, giới hạn ba lần lỗi mỗi lượt. Lệnh dựng module từ số 23 trở lên giữ các phép đo W23. Lệnh dựng APK từ v16 giữ bản sửa native v24 và kiểm tra lại thư viện sau đóng gói.

## Phạm vi rà soát

Đã quét bản tích hợp, module v23 và module v25 với 346 DLL mỗi bản, gồm 61 DLL cấp gốc, 117 DLL interop và 168 DLL .NET. Số tham chiếu API chọn lọc đã phân giải lần lượt là 1.540, 1.578 và 1.579. Không thiếu biểu tượng trong 936 khai báo thuộc các thư viện đóng gói được quét, 809 khai báo ngoài gói chưa được xác minh. Trong 131 vị trí gọi Unity, 92 khớp trực tiếp, 27 khớp sau ánh xạ, 12 khớp khi đối chiếu metadata bổ sung. Đây là kiểm tra tĩnh.

Cả ba bản có 375 cảnh báo từ mã interop sinh tự động, tương ứng 366 chữ ký khác nhau. Không có chữ ký trùng nguyên văn trong danh sách lời gọi đã thu thập. Kiểm tra này không bao phủ toàn bộ reflection, mã mod bên ngoài hay các lệnh gọi gián tiếp.

Đã chạy kiểm thử module, mô phỏng chín màn hình, đổi thế giới, đọc log, thứ tự 2.048 mod, portrait, NPC, bộ nhớ, tệp và bộ nạp Java của Ink 21.3 dùng trong v24. Đã thử đường đóng gói APK bằng gói nhỏ có thư viện thật từ v16. Không dựng lại APK đầy đủ. Bốn bài chạy lại log cũ test14, test15, test16 và test_timeline thiếu ba ZIP 074510, 082337, 090206 ngày 26/12/2026.

## Dựng và kiểm tra

Chạy bash build.sh module 25 với DOTNET8 để bao gồm các bài mô phỏng. Sau khi chuẩn bị audit/base/lib/arm64-v8a bằng thư viện APK v24, chạy bash audit.sh trong thư mục bản dựng, rồi chạy python3 review25.py và python3 drama25.py trong audit. Cần pyelftools và Capstone. Không dùng python -O.

- SHA-256 runtime.zip 64d845418367b8dd9af126041144c7d7c1cc4b5ca667f6fe6132f433b2169e8c
- SHA-256 TOI_v25.toirt 106b6a32c92c9f64eaf01e0f317d5ee5c2a862a7899ec470b4b24fd32777c878
