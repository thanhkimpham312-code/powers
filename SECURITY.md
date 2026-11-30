# File JAR bị trình duyệt hoặc Windows cảnh báo?

File `.jar` là mã Java có thể thực thi, vì thế trình duyệt và Windows có thể đánh dấu file mới tải từ Internet là **không thường gặp** hoặc **có thể nguy hiểm**, ngay cả khi mã nguồn không chứa yếu tố đáng ngờ. Nhưng cảnh báo cụ thể cũng có thể là phát hiện mã độc thật — **không được tự động coi đó là báo nhầm**.

## Các lớp xác minh của bản 0.5.1

1. Chỉ có thư viện chính thức được khai báo trong Gradle: Minecraft, Fabric Loader, Fabric API.
2. Trước khi build, quy trình kiểm tra mã nguồn cho dấu hiệu chạy tiến trình ngoài, kết nối mạng tùy ý, truy cập tệp hệ thống, tải mã động hoặc thư viện native.
3. Sau khi build, quy trình giải mã cấu trúc ZIP của JAR; không cho chứa file .exe/.dll/.bat/.ps1/.sh, JAR lồng nhau, class lạ, đường dẫn ZIP không an toàn.
4. GitHub Actions cấp cho job biên dịch quyền `contents: read` (quyền đọc). Job **riêng** mới có quyền viết chứng thực. Job đó kiểm tra SHA-256 lần nữa trước khi xin **GitHub artifact attestation**.
5. Artifact có file `SHA256SUMS.txt` kèm theo JAR. Có thể so sánh mã SHA-256 với file đã tải để kiểm tra tính toàn vẹn.

**Giới hạn:** Đây là kiểm tra sơ bộ về mã nguồn và chuỗi build, **không phải quét antivirus**; mã SHA-256 và chứng thực chứng minh file có xuất xứ đúng, **không có nghĩa đảm bảo file an toàn 100%**. Chúng cũng **không bảo đảm** Windows/Chrome ngừng hiển thị cảnh báo.

## Kiểm tra tệp đã tải trên Windows (PowerShell)

Giải nén GitHub Actions artifact, giữ `super-weak-powers-0.5.1.jar` và `SHA256SUMS.txt` trong cùng thư mục. Chạy:

```powershell
(Get-FileHash .\super-weak-powers-0.5.1.jar -Algorithm SHA256).Hash.ToLower()
Get-Content .\SHA256SUMS.txt
```

Hai chuỗi hex dài 64 ký tự phải **giống hệt nhau**. Trên máy cài [GitHub CLI](https://cli.github.com/), có thể kiểm chứng chứng thực nguồn gốc:

```powershell
gh attestation verify .\super-weak-powers-0.5.1.jar -R thanhkimpham312-code/powers
```

Chỉ dùng file từ [GitHub Actions chính chủ](https://github.com/thanhkimpham312-code/powers/actions). Nếu nhận được thông báo có **tên mối đe dọa cụ thể** (ví dụ `Trojan:...`) từ Defender, **không cài hoặc cố bỏ qua**. Hãy gửi thông tin cảnh báo và file log để điều tra.

## Nếu vẫn thấy 'tệp nguy hiểm'

Vui lòng cung cấp ảnh chụp thông báo, tên chương trình hiện cảnh báo (Chrome, Edge, Defender, SmartScreen) và, nếu có, tên mối đe dọa; nhờ vậy có thể phân biệt **độ uy tín thấp của file JAR mới** với **phát hiện virus thực tế**. Không tắt phần mềm bảo vệ.
