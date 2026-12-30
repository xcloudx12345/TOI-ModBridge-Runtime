# Ngọc Bội 1.4.1 cho Ink v29

[![Phác thảo Ngọc Bội 1.4.0 với hai màu Ngọc Sương và Dạ Bích](../../docs/concept-art/ngoc-boi-140.webp)](../../docs/concept-art/README.md)

[Xem các góc mở của quạt v1.4.1](../../docs/concept-art/ngoc-boi-141.webp) · [Thư viện tranh](../../docs/concept-art/README.md)

Gốc quạt để trong suốt. Nan chính viền các cánh lớp trong. Mỗi nút ở lớp ngoài thêm một nan mảnh. Chạm vào khoảng trống để đóng quạt. Hai nút quản lý và chuyển trang có vùng chạm riêng.

**Song ngư hồ sen** dùng một bức tranh chung cho cả hai lớp. Mỗi nút hé thêm một cánh. Đủ 15 nút thì đôi cá, gợn nước và hoa sen hiện trọn trên mặt quạt. Khi đổi mép, hình được lật theo quạt và chữ vẫn đọc xuôi. Tranh do tools/Pond.java vẽ lúc dựng mod và được nhúng vào DEX, không cần tải ảnh khi chơi.

Giữ vòng ngọc để chọn màu cho quạt và bảng quản lý. **Theo Ink** là mặc định và đọc lựa chọn mặt trời hoặc mặt trăng trong Ink v29. **Theo giờ** dùng giờ điện thoại, Ngọc Sương từ 06:00 đến trước 18:00 và Dạ Bích từ 18:00 đến trước 06:00. **Sáng** và **Tối** cố định từng màu. Luôn lấy lại màu khi mở quạt hoặc bảng. Đổi màu trong Ngọc Bội chỉ lưu cho mod này. Hình vẽ trên mặt quạt độc lập với tên và biểu tượng. Tên, thứ tự và ấn hiệu đã lưu vẫn được giữ. Chọn “Dùng biểu tượng mặc định” trong cửa sổ đổi tên để bỏ ấn hiệu tùy chỉnh.

Nhập ZIP bằng Ink, bật cùng các mod cần dùng rồi khởi động lại game. Cần Android 8 trở lên. Chạm vòng ngọc để mở quạt, kéo để đổi mép và độ cao, giữ để quản lý. Khi kéo, vòng ngọc nằm trong cửa sổ con của game. Sau 2,4 giây ngọc nép vào mép, lộ nửa vòng và mờ dần còn 40% trong 0,32 giây. Chạm vào là ngọc sáng lại ngay. Vùng chạm vẫn rộng 48 dp. Nếu ngọc ở góc, quạt tạm dịch vào vùng đủ chỗ rồi trả ngọc về vị trí cũ khi đóng. Quạt tự co giãn theo vùng hiển thị. Mỗi trang có tối đa 5 nút ở lớp trong và 10 nút ở lớp ngoài. Từ nút thứ 16 mới sang trang tiếp theo. Chạm số trang để chuyển tiếp, biểu tượng thanh trượt để quản lý, chạm ngoài quạt để đóng. Sắp xếp bằng mũi tên. Chạm tên để đổi tên và ấn hiệu. Giữ cánh PC Keys để ẩn hoặc hiện nhóm phím.

Mặc định gom các bộ kết nối nhận diện được. TTS chỉ xuất hiện khi có nút đọc. Trả nút gốc giữ lại thứ tự và tên. Nếu không vào được bảng, tắt riêng Ngọc Bội trong Ink rồi khởi động lại. Cấu hình lưu trong SharedPreferences của game, tách biệt khỏi save và cache TTS.

- Wardrobe 3.25 (MUSI, v0447) tự hiện mục Tủ đồ · Wardrobe ở menu chính khi nút gốc khả dụng. Mở qua nút gốc để giữ kiểm tra của Wardrobe. Không tự gom nút trong màn hình nhân vật hoặc NPC.
- CMP Ink v29 dùng thao tác Press của InkCmpUI. Chỉ thu nhỏ nút mở của canvas CMP touch.
- TTS 2.2.14 Ink v28 HachimiMT-60-zh-vi, PC Keys 1.1.1 và UI Editor 1.7.3 dùng đúng lớp giao diện của DLL đã kiểm tra. Bản khác mã build sẽ giữ nguyên nút. Các thao tác Android chạy trên main looper. DEX nhúng trong DLL, không cần quyền vẽ trên ứng dụng khác.
- Bấm Thêm để quét một lần. Khung xanh (+) đánh dấu ứng viên mới, khung vàng (✓) chỉ nút đã có và đang để Giữ nguyên. Chạm khung vàng để tìm dòng tương ứng. Nút đã gom hoặc ẩn nằm trong bảng quản lý. Tách các nút chồng nhau trước khi chọn. Nếu giao diện thay đổi, hủy và bấm Thêm lại. Hiển thị tối đa 128 khung Unity mỗi lượt.
- Thêm nút Unity chỉ dành cho Button trên canvas Screen Space Overlay có sorting order dương. Chạm Thử trước, tự kiểm tra kết quả rồi mới Gom. Chọn nút mở mod riêng, tránh chọn nút thực hiện thao tác trong game. Hủy hoặc chờ 15 giây để thoát. Chỉ tự tìm lại nút đã lưu trên canvas DontDestroyOnLoad có đường dẫn duy nhất, trong ba lượt đầu 5, 16 và 35 giây. Nếu nút xuất hiện muộn hơn hãy chọn lại. Không tự quét toàn bộ UI trong từng khung hình. Các nút Android được hỗ trợ sẵn vẫn có khung khi để Giữ nguyên. Không thể dò tùy ý IMGUI, Android View của mod lạ hay nút tự vẽ.
- Mod khác có thể gọi MOD_NgocB1.JadeApi.Register(id, title, launcher, click) và Unregister(id) trên luồng Unity. Launcher là GameObject chỉ chứa nút mở. Khi tạo lại nút, đăng ký lại cùng mã. Callback Action phải mở trực tiếp menu, không yêu cầu mô phỏng chạm, và báo lỗi bằng exception nếu thao tác thất bại.

## Kiểm tra ngoại tuyến

Chạy bash test-and-pack.sh trong thư mục dựng riêng với các biến môi trường rt (runtime đã giải nén), ANDROID_JAR, BT, DOTNET8, INFO (out/info27), C (out/cheat29), TTS (out/tts28), t (đường dẫn MOD_TtsVn1.dll bản 60). Dùng các công cụ của dự án gồm javac, D8, baksmali, Mono và trình đọc cache 3d43 đã dịch. Cung cấp MOD_UiEditor.dll, MOD_PcKeys.dll và MOD_vPvldb.dll (Wardrobe 3.25) trong thư mục dựng. Bản ZIP chứa DLL trước khi chuyển đổi. Các bài kiểm tra ngoại tuyến không thay thế thử nghiệm trong game.
