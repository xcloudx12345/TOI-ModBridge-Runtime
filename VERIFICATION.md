# Ink v17 · 26/12/2026

## Kết quả trên máy dựng

- APK v16 đầu vào có SHA-256 c1d4a52da63252f439eb5b8b624a6555af2ec0122f3881a6b84f5b348d412f09.
- Runtime v16 đầu vào có SHA-256 302f41f7bf9da8143e99fcdafd0aa3ef7b97dee5733f7d4b091cffe9e879350d.
- APK v17 phát hành có SHA-256 57a0f63174a88a738ee23fd899fab722f2dc50d0298ff12aea67caa5d773509a. Đã kiểm 54.648 mục, CRC, căn chỉnh, DEX, chữ ký v2/v3 cùng chứng thư v16. Chỉ classes2.dex và assets/modbridge/runtime.zip đổi CRC. Từng lần đóng gói APK có thể khác mã băm.
- Runtime v17 có SHA-256 9717e2cb716a85e185a3cee856988e91647413efe1371b7d54056a37a897963c. Bốn DLL thay đổi gồm BridgeRuntime, MobileMusiRuntime, Il2CppInterop.Runtime và UnityEngine.Il2CppAssetBundleManager. Đã đối chiếu 117 assembly interop và hai đầu vào game.
- TOI_v17.toirt có SHA-256 17eb88d2aec85f5dd3c31fa5a6e9d5e4abe89ce8d3dce242c80899774bbef405. Gói dựng độc lập và gói dựng cùng APK giống nhau từng byte. ZIP bên trong trùng bản tích hợp.
- 20 kiểm tra IL đạt. Đã mô phỏng thứ tự nạp Fatury và MUSI, bỏ qua đối số đối tượng không đáng tin, chuyển sang xử lý gốc khi cần, chờ NPC theo đúng thế giới, hủy và gọi lại một lần. Đã mô phỏng vòng đời liveness và lỗi callback, kiểm tra 5 export trên libil2cpp.so. Bên gọi Begin phải luôn gọi End trên cùng luồng trong finally.
- Đã thử gói thay đổi độc lập, gói sai chữ ký, dữ liệu bị sửa, file bị cắt, cache hỏng, DLL thừa, khởi động gián đoạn và về bản tích hợp bằng JVM với lớp Android giả lập. Đã kiểm tra nhánh DrawMesh, chuyển đổi bundle và tách phiên log.
- Quét 346 DLL, phân giải 1.540/1.540 tham chiếu API thuộc nhóm được chọn từ DLL gốc. 936 khai báo khớp thư viện đóng gói, 809 thuộc thư viện ngoài phạm vi. Không còn tên thiếu hoặc lệch chữ ký trong 131 điểm Unity mà bộ quét tự nhận diện. Có 12 điểm cần đối chiếu thủ công với metadata. Vẫn còn 375 cảnh báo phân giải trong mã interop sinh tự động như v16. Chưa có căn cứ coi toàn bộ là lỗi khi chạy.

## Giới hạn

Chưa cài APK, chạy game hoặc xác nhận hình động v17 trên Android. Mô phỏng không kiểm tra được hành vi thực tế của Dobby, tương tác giữa các mod, tải tệp Android và thời điểm game giải phóng đối tượng. Hai đường EffectCmdCtrl.SetPlayerUnit và ActionBarrierAndFloor chưa đủ bằng chứng để thay đổi. Cần log v17 khi dùng mod hiệu ứng. Bộ phân tích log chỉ báo dấu hiệu quan sát được.

## Ink v27 · 27/12/2026

- Trên 22 tệp ModExportData.cache lấy từ các ZIP cục bộ, không có project-v1.txt, v26 trả về 0 bản ghi. v27 đọc được 22 bản ghi có mô tả, kể cả cache 6.057.590 byte. Hai gói khác nhau cùng mã FMQkR0 vẫn cho hai mô tả riêng. Mẫu gồm cả các bản ZIP trùng nhau.
- Chạy CacheTest.java và bộ mẫu bằng JVM với JsonReader Android và các lớp chuyển từ classes2.dex của bản dựng. Kiểm tra ưu tiên gói đã nhập, gói đang dùng, bản ghi dự phòng, file hỏng, quá lớn, thư mục con, tên trường thay thế, tiếng Việt, chữ Hán, mô tả ngắn và trống. Chưa kiểm thử thao tác trên màn hình Android.
- 51 dòng PASS trong quá trình dựng. Kiểm tra chữ ký APK v2/v3, CRC mọi tệp, liên kết bộ đọc 3d43, chữ ký module và tính đồng nhất với runtime tích hợp. SHA-256 runtime.zip giống v26. Kiểm tra API và ký hiệu native đạt, còn 375 cảnh báo interop tự sinh như v26.


## Ink v31 và v31.1 · 29/12/2026

- APK v31 có SHA-256 f0c8e4e8f20a1604d151acac6b379d7ff769dbb8caf0dc9c8603d32a62150592. Module v31 có SHA-256 1062b61a9a8dbd80bf9b21cde3ce4e5113be47e9450101d3b7d5cdc3f7149e54. Gói runtime tích hợp giống gói module. Đã kiểm 117 assembly và 2 đầu vào game, chữ ký module, chứng thư APK v2/v3, căn chỉnh thư viện và CRC mọi tệp.
- 540 trường hợp kích thước và mật độ màn hình đạt kiểm tra vùng chạm mặt trời hoặc mặt trăng của hai tranh. Mô phỏng 128 mục UI Editor qua hai lượt cho Unity Text và hai lượt cho TextMeshPro đạt. Trong 128 mục có 126 mục thay đổi. Tên công pháp và cấp thuần thục giữ theo dữ liệu đang chơi, chỉ nhận định dạng từ mẫu. JIT 48 phương thức đạt. Đây là mô phỏng với lớp thay thế và kiểm tra IL, chưa phải kiểm thử thiết bị.
- APK v31.1 có SHA-256 5527691bbcf3a1b61b9406520370b410c90a21a61b4a8dcc3a393f73985906d1. So với v31, chỉ classes2.dex thay đổi. Trong 166 lớp Java sau dịch ngược, chỉ StorageState31 thay đổi. Runtime, tranh, manifest và các thư viện native giữ nguyên.
- Kiểm thử bằng các JVM riêng với callback Android giả lập và khóa tệp thật đạt các trường hợp chỉ có dịch vụ nền, trình chọn tệp, màn hình quyền riêng tư, Unity trước khi tạo, Unity ở nền, đổi cấu hình, nhiều Activity chồng nhau, đóng mở nhiều lượt, tiến trình chết khi giữ khóa và tiến trình mở lại. Thư mục riêng không đọc được sẽ từ chối bảo trì bằng thông báo riêng. Cả Dọn rác lịch sử và Nén bộ nhớ đệm gọi kiểm tra trước khi lấy đường dẫn kho.
- Bộ kiểm thử cache, thứ tự nạp 2.048 dòng, tìm tiếng Việt, di chuyển mod, khóa nhóm, lưu bản nháp, hoàn tác, chữ ký module, gói hỏng và phục hồi đều đạt trong lần dựng. Chưa chạy hai chức năng bảo trì với dữ liệu người dùng và chưa cài thử APK v31.1 trên thiết bị.

## Ink v32 và runtime v32

- Trên ZIP mẫu 3860301301, v31 chuyển được 462/467 bundle. Năm ảnh BC7 gặp lỗi gồm ice, rose, lotus, surgeA và surgeB. Với v32, BundlePreparation và BridgeRuntime mỗi bên chuyển được 467/467 bundle. Đầu ra của 462 bundle cũ giữ nguyên. Dữ liệu RGBA của 51.773.440 điểm ảnh BC7 khớp từng byte với Pillow. Kiểm thử thêm 19.235 khối tổng hợp với tám chế độ BC7.
- So với runtime v31, chỉ BundlePreparation.dll và BridgeRuntime.dll thay đổi. Bộ nạp xác minh chữ ký, từ chối gói bị sửa hoặc cắt ngắn và phục hồi sau khi khởi động bị gián đoạn. SHA-256 runtime.zip tích hợp và trong module cùng là 010a712265c3bf794f5ea4025972ff232cbc6157393c914310a9f81d41847d7c.
- Kiểm thử đạt 10.000 lượt mở và thu thẻ, 750 bố cục ảnh, danh sách 2.048 mục và 540 bố cục nút sáng tối. Đọc được mô tả ở 23/23 mẫu. Đã kiểm tra CRC của 54.656 mục APK và xác minh chữ ký v2, v3. Xem [mã kiểm tra APK](src/ink32/TOI_v32_Ink.apk.sha256) và [mã kiểm tra module](src/bc7/TOI_v32.toirt.sha256).
- Các kiểm tra diễn ra ngoại tuyến. Chưa cài APK v32, thử giao diện trên Android hoặc chạy mod trong game.
