# Character Styles — v0.2.0

Mod **Minecraft Java 1.21.11 • Fabric**, tách biệt và cài song song được với **Siêu Năng Lực Siêu Yếu**. Mã nguồn trên nhánh `character-mod` của repository `powers`, không thay đổi nhánh `main`.

## Nhân vật đầu tiên: toandaden — Sát Thủ

| Thuộc tính | Giá trị |
|---|---|
| Tên nhân vật | **toandaden (Sát Thủ)** |
| Máu tối đa | **5 tim (10 HP)**, thay vì 10 tim bình thường |
| Thanh đói tối đa | **15 điểm đói**, thay vì 20 (giao diện đói Minecraft vẫn có thể hiển thị 20 nấc nhưng bị giới hạn 15) |
| Nội tại | **Speed II** và **Hero of the Village III** thường trực khi chọn nhân vật |
| Chuyên môn enchant | Khi dùng **bàn phù phép**, mỗi lượt enchant thành công có **80% xác suất tăng thêm 1 cấp** cho các phù phép nhận được, **không vượt cấp tối đa vanilla**; không tác động lên sửa đồ ở đe/anvil hoặc lệnh `/enchant` |
| Kỹ năng đặc biệt | **SON** — nhấn **phím 1** để kích hoạt lớp bảo vệ **chặn đúng một đòn tấn công tiếp theo** từ quái thù địch hoặc người chơi khác (bao gồm đạn được xác định chủ sở hữu) |
| Hồi chiêu SON | **60 giây**, tính từ khi kích hoạt. Không thể chồng SON khi đang có lớp chặn |
| Phạm vi SON | Lớp bảo vệ duy trì tới khi có một đòn hợp lệ, đổi nhân vật hoặc chết; **không chặn** sát thương rơi, lửa, ngạt hay môi trường |
| Ngoại hình | Áo da **đen** được tặng lần đầu chọn, không tự đè lên giáp; aura **khói đen** |

**Cách dùng:** Nhấn **C** mở menu, chọn `toandaden`, sau đó nhấn **1** để kích hoạt **SON**. Khi đòn tấn công của kẻ địch bị chặn, hiển thị thông báo. Trên bàn enchant, hiệu ứng tăng cấp là xác suất, không đảm bảo mọi lượt; các phép đã ở cấp tối đa không được tăng thêm.

**Lưu ý phím 1:** Minecraft mặc định cũng dùng phím **1** để chọn ô hotbar đầu tiên. Nếu bị trùng hoặc khiến bạn chọn nhầm ô, vào **Options → Controls → Key Binds** để đổi phím chọn Hotbar Slot 1 hoặc gán SON sang phím khác. Mod vẫn mặc định SON là 1.

## Ba nhân vật khác (giữ nguyên)

| Nhân vật | Nội tại | Kỹ năng phím **R** | Hồi chiêu |
|---|---|---|---|
| Kiếm Khách Gió | Speed I khi chạy nước rút | Lướt Phong: đẩy quái, lướt nhẹ và tăng tốc | 14 giây |
| Pháp Sư Lửa | Kháng lửa | Viêm Hoàn: đốt quái gần, yêu cầu có mục tiêu | 22 giây |
| Hộ Vệ Đá | Resistance I | Địa Chấn: tăng giáp tạm và làm chậm quái | 26 giây |

Mỗi nhân vật có áo da nhuộm màu và hiệu ứng hạt riêng. Chỉ được sở hữu **một nhân vật tại một thời điểm**, đổi nhân vật phải chờ 30 giây. Các kỹ năng và đổi nhân vật được kiểm tra phía server; đổi nhân vật không tự làm mới thời gian hồi kỹ năng.

## Cài đặt

1. Cài Minecraft Java **1.21.11**, Fabric Loader và Fabric API tương thích.
2. Mở [GitHub Actions của Character Styles](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml?query=branch%3Acharacter-mod) và tải artifact **Character-Styles-0.2.0-Fabric-1.21.11** từ lượt build thành công.
3. Giải nén, chép file `character-styles-0.2.0.jar` vào `mods`. Xóa file `character-styles-0.1.0.jar` cũ để tránh xung đột. Không cần xóa `super-weak-powers` vì hai mod có ID khác nhau.

GitHub Actions kiểm tra mã nguồn/JAR, thử khởi động máy chủ Fabric và chứng thực SHA-256. **Khởi động thành công chưa thay thế việc thử thao tác enchant, SON và giao diện trực tiếp trong game.** Sao lưu world trước khi cập nhật.
