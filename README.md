# Siêu Năng Lực Siêu Yếu – v0.2.1

Mod Minecraft Java **1.21.11** (Fabric). 8 siêu năng lực có điều kiện kích hoạt khó nhưng buff đủ mạnh để hữu dụng. Chơi hoàn toàn một mình, không có độ hiếm, đột biến, phản tác dụng hay boss mới.

## Hệ thống dị năng

- **Lõi Dị Năng** (`/give @s weakpowers:power_core`): gacha một trong 8 năng lực, xác suất ngang nhau. Dùng Lõi lần nữa để gacha tiếp.
- **Giữ hoặc đổi:** khi gacha ra năng lực chưa từng sở hữu, bấm **phím 1** chọn **GIỮ** hiện tại hoặc **THAY THẾ**.
- **Mảnh Dị Năng** (`/give @s weakpowers:power_fragment`): gacha trùng năng lực đã từng sở hữu nhận 1 mảnh; dùng 1 mảnh trong menu phím 1 để **xóa vĩnh viễn 1 trong 2 điều kiện** của năng lực, tối đa 1 điều kiện/năng lực.
- **Gen Siêu Năng** (`/give @s weakpowers:supergene`): cấy một lần để nhận Tốc Độ I và Nhìn Trong Bóng Tối thụ động, không cần điều kiện.
- **Khế Ước Sinh Mệnh** (`/give @s weakpowers:blood_pact`): tiêu hao 4 tim, kích hoạt năng lực bỏ qua điều kiện một lần và nhận Sức Mạnh II.
- **Khế Ước Sinh Tồn** (`/give @s weakpowers:hunger_pact`): tiêu hao 5 đùi thức ăn, kích hoạt năng lực bỏ qua điều kiện một lần và nhận Tốc Độ II.
- **Khế Ước Tri Thức** (`/give @s weakpowers:experience_pact`): tiêu hao 5 cấp XP, kích hoạt năng lực bỏ qua điều kiện một lần và nhận Kháng Cự II.

Khế ước tôn trọng hồi chiêu của dị năng. Năng lực đã xóa điều kiện và Gen Siêu Năng được lưu vào nhân vật.

## Danh sách 8 năng lực

| Dị năng | Điều kiện 1 | Điều kiện 2 | Kết quả |
| --- | --- | --- | --- |
| Hoán Vị Tức Thời | Cầm Ender Pearl | Máu ≤50% | Đổi vị trí với quái gần nhất, tăng kháng cự |
| Cấm Vực Trì Hoãn | Cúi người | Cầm đồng hồ | Làm chậm quái, tăng tốc bản thân |
| Nghịch Trọng Lực | Đang rơi nhanh | Cầm lông vũ | Làm quái bay lên, bản thân rơi chậm |
| Mặt Gương Phản Chiếu | Đứng dưới mưa | Cầm tấm kính | Đẩy lùi và suy yếu kẻ địch |
| Bất Khả Tri | Ở Deep Dark | Cúi người | Tàng hình và tăng tốc |
| Cộng Hưởng Tinh Thể | Đứng trên khối Amethyst | Cầm mảnh Amethyst | Xung kích, đào nhanh, hấp thụ |
| Nén Không Gian | Y≤0 | Cầm Eye of Ender | Kéo quái, làm chậm, tăng sức đánh |
| Điểm Bão Hòa | Thanh đói ≤6 | Cầm chai mật ong | Tái sinh, bổ sung dinh dưỡng |

Các dị năng tự kích hoạt khi thỏa hai điều kiện (hoặc điều kiện còn lại nếu dùng Mảnh Dị Năng xóa một điều kiện). Hồi chiêu khoảng 85–100 giây.

## Menu phím 1

Nhấn **1** để mở menu thông tin, xem điều kiện, hồi chiêu, mảnh hiện có và Gen đã cấy; chọn giữ/thay năng lực hoặc chọn điều kiện muốn xóa. Phím 1 có thể xung đột hotbar số 1; thay đổi trong Controls nếu cần.

## Công thức chế tạo

Công thức nằm tại `src/main/resources/data/weakpowers/recipe/`:
- Lõi Dị Năng từ amethyst, diamond, Ender Pearl và redstone.
- Gen Siêu Năng từ Nether Star, diamond, echo shard và ghast tear.
- Mỗi khế ước từ sách + nguyên liệu đặc trưng.

## Tải file JAR

Mở [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml), chọn **Build Super Weak Powers 1.21.11** trên nhánh `main`. Khi build thành công (dấu xanh), tải Artifact `Super-Weak-Powers-0.2.1-Fabric-1.21.11`, giải nén rồi chép JAR vào thư mục `mods` cùng Fabric API dành cho Minecraft Java 1.21.11.

**Đây là mã nguồn bản thử nghiệm; file JAR chưa được xác nhận build thành công hoặc thử nghiệm trong game.**

## Bản v0.2.1: texture riêng và sửa menu

- Cả **6 vật phẩm mới** đã có PNG riêng 32×32 pixel, nền trong suốt, không còn mượn texture vanilla.
- Sửa màn hình thông tin phím **1**: không gọi lại hiệu ứng nền mờ lúc render (tránh lỗi `Can only blur once per frame`).
- Khi nhận dữ liệu từ server, cập nhật các nút trên màn hình hiện có thay vì mở lại một màn hình mới.
- Nếu vẫn crash, gửi **crash-reports/*.txt** hoặc **logs/latest.log** để xác định lỗi thực tế.
