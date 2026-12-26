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
