# Runtime v32 cho Ink v31.1

Vào Quản lý runtime → Chọn gói → TOI_v32.toirt. Đóng hẳn game và Mod Manager rồi mở lại. Kiểm tra Gói v32 trước khi thêm ZIP gốc. Không cần thay APK.

Cả BundlePreparation và BridgeRuntime đều từ chối Texture2D mã 25 ở ConvertTexture. Patch.cs thêm nhánh giải mã BC7 vào hai DLL. Dùng lại phần đọc dữ liệu nội tuyến và .resS, cập nhật RGBA32, ghi các cấp mip và thống kê sẵn có. Không thêm DLL phụ thuộc mới. Bảng phân vùng và các chỉ số neo lấy theo phụ lục UNORM của Khronos ARB_texture_compression_bptc. Mỗi ký tự chứa mã vùng ở hai bit thấp và cờ neo ở bit thứ ba.

Dựng trong thư mục mới dưới out, cùng cấp với ink31. Cần đầu ra ink31/patched và ink31/jclasses, Jit.runtimeconfig.json, Mono với mcs và Mono.Cecil, DOTNET8 trỏ đến dotnet 8.0.6 trên Linux, JDK, OpenSSL và TOI_KEYS như v31. Để thử cần thêm liblz4.so.1, Python với Pillow 10.2 và ZIP mẫu gốc 3860301301 đúng SHA-256. Không đưa mod vào Git.

    bash ../../src/bc7/build.sh
    bash ../../src/bc7/package.sh
    bash ../../src/bc7/test.sh /sdcard/Download/3860301301_Ky_Nang_Di_Hoa_Luc_Thuc-20261229T045426Z-1-001.zip

Kiểm tra ngoại tuyến dùng liblzma qua Python để giải nén khối UnityFS trước khi gọi Convert, vì thư viện native Android không chạy trong .NET Linux. Cùng dữ liệu đầu vào tái hiện được 5 lỗi mã 25 trên v31. Test so sánh RGBA với Pillow, kiểm tra 462 kết quả v31 còn lại và kiểm tra gói có chữ ký bằng bộ nạp Java v31. Chưa kiểm tra trực tiếp trong game hay thực thi DLL của mod.
