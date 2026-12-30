# Quỷ Cốc Bát Hoang quốc tế · Ink v32 và module v32

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/concept-art/banner-night.webp">
  <img src="docs/concept-art/banner-day.webp" width="100%" alt="Tranh đầu trục Ink 21.3 với núi xa, đàn hạc và lầu các">
</picture>

<p align="center">
  <a href="https://github.com/xcloudx12345/TOI-ModBridge-Runtime/releases/tag/v32"><b>Tải runtime v32</b></a> ·
  <a href="docs/concept-art/README.md">Thư viện tranh</a> ·
  <a href="mods/ngoc-boi/README.md">Ngọc Bội</a> ·
  <a href="VERIFICATION.md">Kiểm thử</a>
</p>

Bản này dành cho game 1.1.549 ARM64, Unity 2022.3.62f2c1. Repo lưu mã nguồn phần sửa runtime, bộ nạp module, panel Ink, công cụ dựng và kiểm thử. Cần APK v16 Ink Dynamic hoặc runtime gốc trích từ v16 để dựng. APK game, thư viện bên thứ ba, mod và dữ liệu người chơi nằm ngoài Git. Thư mục history lưu một số bản sửa cũ để tra cứu.

## Bản cập nhật v32

[Runtime v32](src/bc7/README.md) giải mã ảnh BC7 (TextureFormat 25) khi chuẩn bị tài nguyên và khi nạp trong game. Nếu gặp lỗi ở ảnh `ice` của mod Kỹ Năng Dị Hỏa Lục Thức, cập nhật runtime rồi nhập lại ZIP gốc.

[Ink v32](src/ink32/README.md) mở rộng ảnh giới thiệu theo đúng tỷ lệ. Khi mở thẻ khác, thẻ cũ tự thu lại. Thay đổi giao diện cần APK v32.

- APK `TOI_v32_Ink.apk` đã tích hợp runtime v32. Nếu đang dùng gói rời cũ, chọn **Dùng bản tích hợp**.
- Để giữ APK v31.1, tải `TOI_v32.toirt` từ [GitHub Releases](https://github.com/xcloudx12345/TOI-ModBridge-Runtime/releases) và vào **Mod Manager → Quản lý runtime → Chọn gói**.

Đóng hẳn game và Mod Manager rồi mở lại, kiểm tra phiên bản v32 trước khi nhập mod. Xem [kết quả kiểm thử ngoại tuyến](VERIFICATION.md) và [SHA-256 của gói](src/bc7/TOI_v32.toirt.sha256).

## Phác thảo giao diện

<a href="docs/concept-art/README.md">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/concept-art/hac-may-banner-night.webp">
    <img src="docs/concept-art/hac-may-banner-day.webp" width="100%" alt="Hạc Mây với hạc trắng dưới cành mai">
  </picture>
</a>

**Hạc Mây** · [Trục ngày](docs/concept-art/hac-may-day.webp) · [Trục đêm](docs/concept-art/hac-may-night.webp) · [Chi tiết cành mai](docs/concept-art/canh-mai.webp) · [So sánh với Sơn Hà](docs/concept-art/ink-31.webp)

Trong Ink v32, vào **Bảo trì → Đổi tranh** để chọn Sơn Hà hoặc Hạc Mây. Chạm mặt trời hoặc mặt trăng để chuyển giữa sáng và tối.

| Ink 21.3 · Quyển trục | Ngọc Bội · Song ngư hồ sen |
| :---: | :---: |
| [![Hai chế độ sáng tối và thứ tự nạp](docs/concept-art/ink-21-3.webp)](docs/concept-art/ink-21-3.webp) | [![Cá và sen trên mặt quạt Ngọc Bội](docs/concept-art/song-ngu.webp)](docs/concept-art/song-ngu.webp) |

[Xem đủ 19 bản phác thảo](docs/concept-art/README.md) từ Ink v11 đến quạt Ngọc Bội 1.4.1. Giao diện thực tế của v32 có thể khác các mẫu này.

## Bản cập nhật v31.1

APK v31.1 sửa điều kiện chặn Dọn rác lịch sử và Nén bộ nhớ đệm bằng cách theo dõi Activity Unity và khóa tệp theo phiên. Dịch vụ nền và trình chọn tệp cũng dùng tiến trình chính của ứng dụng, nên việc thấy tiến trình đó còn tồn tại chưa xác định được game đang mở. Hai tác vụ vẫn kiểm tra phiên trước khi chạm dữ liệu. Xem [mã nguồn và cách dựng bản sửa bảo trì](src/ink31/maintenance31_1/README.md).

Bản này giữ runtime v31, hai lựa chọn tranh Sơn Hà và Hạc Mây, chế độ sáng tối, cùng 126 thay đổi giao diện từ tệp UI Editor. Tranh mặc định là Sơn Hà của v29 đã trau chuốt. Đổi tranh trong Bảo trì → Đổi tranh. [Thư mục v31](src/ink31/README.md) lưu mã nguồn Java, bản vá C#, dữ liệu bố cục, công cụ tạo tranh và kiểm thử. [Bản v30](RUNTIME-v30.md) bổ sung điều phối vòng cập nhật khi trở về menu. [Ngọc Bội](mods/ngoc-boi/README.md) có mã nguồn riêng cho quạt gom nút nổi.

Cài đè TOI_v31.1_Ink.apk lên v31. Người dùng đang chọn runtime rời cũ cần chọn Dùng bản tích hợp hoặc nhập TOI_v31.toirt để nhận thay đổi runtime v31. Riêng bản sửa bảo trì v31.1 nằm trong APK. Bản dựng đã qua kiểm tra ngoại tuyến, chữ ký và tính toàn vẹn. Chưa xác nhận trực tiếp trong game. Kết quả kiểm tra mới được ghi ở cuối VERIFICATION.md.

Các hướng dẫn v27 dưới đây được giữ lại để dựng nền. Script build.sh ở gốc vẫn là quy trình v27. Với v30, v31 và v31.1, dùng hướng dẫn trong từng thư mục phiên bản.

## Sử dụng bản nền v27

1. Lưu tiến trình, đóng game và cài đè TOI_v27_Ink.apk. Bản sửa thông tin mod nằm trong giao diện APK. Bạn có thể giữ gói runtime đang chọn. Gói TOI_v27.toirt có cùng nội dung runtime với v26 và không cập nhật giao diện trên APK cũ.
2. Khi có bản cập nhật, vào Mod Manager → Quản lý runtime → Chọn gói và chọn tệp .toirt. Chờ thông báo xác nhận, đóng hẳn game và Mod Manager rồi mở lại. Dùng mục này riêng với chức năng nhập mod ZIP.
3. Để quay lại, chọn Dùng bản tích hợp và khởi động lại. Nếu lần nạp bị ngắt trước khi hàm khởi tạo bridge trả về, lần mở sau sẽ chọn bản tích hợp. Crash muộn trong game cần quay lại thủ công. Bản tích hợp không thay đổi khi nhập gói.
4. Thử mở nhân vật, phóng to, đổi trang phục, chuyển thẻ nhiều lần và quan sát chuyển động. Kiểm tra NPC trên thế giới thử mới và thử hủy tạo. Nếu có lỗi, xuất ZIP chẩn đoán mới trong Horus. Chạy `python3 src/diagnose.py duong-dan.zip` để đối chiếu PID, runtime, mốc W16 và W17.

## Chi tiết mod và bảo trì

Trong Mod của tôi, chạm tên, ảnh hoặc mũi tên để mở và thu gọn từng mod. Nút Bật/Tắt và Gỡ hoạt động riêng. Thứ tự nạp vẫn dùng màn hình xếp mod. Phần chi tiết có loại gói, số tệp và dung lượng. Khi mở thẻ, Ink đọc tên gốc, tác giả, phiên bản, mã và mô tả ngay cả khi mod đang tắt hoặc chưa vào game. Nội dung giữ nguyên ngôn ngữ tác giả sử dụng, tối đa 24.000 đơn vị UTF-16 cho mô tả.

Panel ưu tiên ModExportData.cache của gói đã nhập, tiếp đến bản đang dùng trong ModExportData/MB_<id>, cuối cùng là project-v1.txt từ runtime v26 trở lên. Mỗi tệp cache được đọc riêng trên luồng nền với giới hạn 16 MiB. Thông báo khi thiếu tệp, vượt giới hạn, thiếu thông tin dự án hoặc lỗi đọc khác với khi đã đọc được dự án nhưng mô tả trống. Thu gọn rồi mở lại để thử lại khi lỗi. Trong log trình quản lý, mod.details ghi mã rút gọn, trạng thái nguồn và cờ có mô tả, không ghi nội dung. Xem [kết quả kiểm tra hội thoại v25](RUNTIME-v25.md) để biết phạm vi bản sửa Tru Tiên trước đó.

Mục **Bảo trì** thu gọn mặc định. Chọn **Ẩn ảnh mod khỏi Thư viện** để tạo dấu .nomedia và yêu cầu Android quét lại thư mục mod. Chọn đúng thư mục mod khi xử lý bản nguồn đã giải nén. **Dung lượng & dọn dẹp** mở thống kê. Chỉ dọn tệp thừa hoặc nén bộ nhớ đệm sau khi lưu và thoát game. Cả hai tiện ích đều tùy chọn.

## Dựng bản cập nhật

Cần Bash, Python 3.11+, Mono với mcs, Mono.Cecil 0.11, JDK 17 và OpenSSL. Đặt CECIL trỏ đến đường dẫn tuyệt đối của Mono.Cecil.dll, MONO_PATH chứa thư mục tương ứng và TOI_KEYS trỏ đến thư mục khóa riêng. Dùng đường dẫn tuyệt đối cho các biến môi trường.

```bash
export TOI_BASE_RUNTIME=/path/to/runtime-v16.zip
bash build.sh module 27
```

Đặt DOTNET8 trỏ đến dotnet 8 để chạy thêm các bài kiểm thử hội thoại và tải lại thế giới và truyền thông tin mod giữa C# và Java. Sửa Routes.cs, Live.cs hoặc fix17.cs trong src trước khi tăng phiên bản. Khi không chỉ định số, script dùng phiên bản v27. Luôn chỉ định phiên bản mới khi phát hành. Bản dựng nằm trong thư mục riêng dưới out. Chỉ phát hành tệp TOI_v*.toirt đã kiểm tra. Tệp test-update.toirt chỉ là dữ liệu kiểm thử. Gói chứa trọn runtime.zip gồm 372 tệp, có chữ ký RSA 3072 SHA-256 trên bảng phiên bản, đích, mã SHA-256 toàn ZIP và từng tệp. Giới hạn 64 MiB nén, 192 MiB sau giải nén. Có thể chọn lại phiên bản đã ký từ v17. Không có tải tự động qua mạng.

Để dựng APK, đặt TAP43_APK trỏ đến TOI_1.1.329_AutoPort_Graft_Stage3d43.apk để liên kết bộ đọc cache của panel, APK trỏ đến v16, ANDROID_JAR trỏ đến android.jar API 34, BT trỏ đến thư mục có d8.jar và apksigner.jar. Đặt CLASSPATH chứa smali, baksmali 2.5.2 và các phụ thuộc. Chạy `bash build.sh apk`. Để chỉ cập nhật thư viện trên Ink 21.3 đã ký, xem [hướng dẫn native v24](RUNTIME-v24.md). Có thể chạy `bash audit.sh` trong thư mục đầu ra APK nếu đã cài pyelftools. Các bài test14, test15, test16 và test_timeline dùng ZIP cũ riêng trên máy. Bộ kiểm tra Mesh.cs cần ward.dll.

Cần dựng APK mới khi thay UI Android, bộ nạp Java, khóa công khai, thư viện native nằm ngoài runtime.zip hoặc đổi nền game. Phần chuẩn bị mod và phần chạy game đều kiểm tra chữ ký và dùng cùng bản đã chọn sau khi khởi động lại. Thay gói giữa phiên không thay DLL đang chạy. ZIP nén sẵn trong APK giữ vai trò dự phòng.

## Khóa ký và khôi phục

backup/signing.enc chứa test.p12, pass, module.pem và module.pass. Dùng AES-256-GCM và PBKDF2-HMAC-SHA256 với 600.000 vòng. Mật khẩu mở bản sao được giữ riêng trên máy và trong GitHub Actions Secret TOI_SIGNING_RECOVERY. Chỉ chạy trên máy tin cậy. Người có quyền sửa workflow có thể dùng secret để mở bản sao. Không in giá trị ra log. Giữ bản ngoại tuyến của recovery.pass vì giao diện GitHub không đọc lại giá trị này.

```bash
umask 077
java backup/Vault.java restore /private/new-directory backup/signing.enc /private/recovery.pass
```

Thư mục đích phải chưa tồn tại. Khóa module phải khớp module.pub đã ghim trong APK. Xem [kết quả kiểm tra](VERIFICATION.md).
