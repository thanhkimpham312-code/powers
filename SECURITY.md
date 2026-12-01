# Character Styles — kiểm tra JAR

GitHub Actions trong nhánh `character-mod` kiểm tra API Java nghi vấn, biên dịch JAR, thử khởi động Fabric, kiểm tra cấu trúc JAR, tạo mã SHA-256 và chứng thực build. Đây **không phải trình antivirus** và không đảm bảo máy bạn hết mọi cảnh báo bảo mật.

Đối chiếu file `SHA256SUMS.txt` trong cùng thư mục với `character-styles-0.2.0.jar` bằng `sha256sum -c SHA256SUMS.txt` hoặc `Get-FileHash` trên Windows. Không tắt Windows Defender. Khi cảnh báo tên malware cụ thể, không cố bỏ qua và hãy gửi log.

Nhánh này là một dự án mod riêng. Mod `weakpowers` ở `main` không bị sửa đổi.
