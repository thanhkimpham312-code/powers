# Character Styles — Mod nhân vật Minecraft 1.21.11

**Bản 0.1.0 • Fabric Loader + Fabric API • Mod hoàn toàn độc lập với Siêu Năng Lực Siêu Yếu.**

Mỗi người chơi **chỉ chọn được một nhân vật tại một thời điểm**. Bạn có thể chuyển nhân vật sau 30 giây (để tránh lạm dụng đổi liên tục). Chọn bằng **phím C**, tung chiêu bằng **phím R**, toàn bộ quyền lợi và cooldown được xác thực trên server. Không cần gacha, boss hay mạng nhiều người để chơi.

## 3 nhân vật — 3 phong cách

| Nhân vật | Phong cách | Nội tại | Kỹ năng R | Hồi chiêu | Dấu hiệu ngoại hình |
|---|---|---|---|---|---|
| **Kiếm Khách Gió** | Cơ động, cận chiến áp sát | Speed I khi đang chạy nước rút | **Lướt Phong**: lao nhẹ theo hướng nhìn, đẩy quái bán kính 6 khối, Speed II 5 giây | 14 giây | Áo da **xanh lơ** + aura **mây trắng** |
| **Pháp Sư Lửa** | Khống chế vùng, mạnh khi có nhiều quái | Fire Resistance khi dùng nhân vật | **Viêm Hoàn**: đốt quái trong 8 khối, chủ động tạo vòng hạt lửa; cần có ít nhất 1 quái | 22 giây | Áo da **đỏ cam** + aura **ngọn lửa** |
| **Hộ Vệ Đá** | Đỡ đòn, hỗ trợ tự sinh tồn | Resistance I khi dùng nhân vật | **Địa Chấn**: Absorption II 9 giây, Resistance II 6 giây, Slowness III lên quái xung quanh | 26 giây | Áo da **xám bạc** + aura **tia chí mạng** |

**Ngoại hình:** Mỗi nhân vật được tặng **một áo da đã nhuộm màu độc quyền** ngay lần đầu chọn (không tự trang bị đè lên giáp của bạn). Áo nằm trong túi đồ, bạn có thể mặc để hiện ngoại hình đặc trưng. Mỗi lựa chọn còn có hiệu ứng hạt đặc trưng nhìn thấy trong thế giới game và chủ đề màu riêng trong GUI. **Chưa thay model 3D hoặc skin nhân vật hoàn chỉnh** trong bản đầu; đây là nền tảng để bổ sung bộ trang phục/model riêng sau.

### Cách chơi

- Mở thế giới chơi đơn, nhấn **C** và chọn một trong 3 nhân vật.
- Nếu thích màu áo nhân vật, mở túi và **mặc áo da được tặng**; nếu bạn đang mặc giáp khác, game không tự thay.
- Nhấn **R** khi chiến đấu để dùng chiêu riêng. Hồi chiêu hiện trong menu C và thanh hành động.
- Chuyển nhân vật bằng menu C sau 30 giây; bộ kỹ năng cũ bị thay bằng bộ kỹ năng nhân vật mới. Mỗi nhân vật chỉ tặng áo lần đầu.
- Quyền chọn nhân vật lưu trong **scoreboard tags** của người chơi nên duy trì khi thoát vào lại world. Hồi chiêu phiên chơi hiện lưu tạm trong bộ nhớ máy chủ.

## Cài đặt

1. Minecraft Java **1.21.11**, Fabric Loader và Fabric API đúng bản.
2. Vào **GitHub Actions** của nhánh `character-mod`, chọn build có dấu tích xanh và tải artifact **Character-Styles-0.1.0-Fabric-1.21.11**.
3. Giải nén để lấy `character-styles-0.1.0.jar` và `SHA256SUMS.txt`.
4. Chép JAR vào thư mục `mods`. Mod này **có ID khác hoàn toàn (`characterstyles`)** với `weakpowers`, vì vậy có thể cài song song.

## An toàn & giới hạn

- Chỉ sử dụng Minecraft, Fabric Loader và Fabric API; không có truy cập mạng riêng, không chạy tiến trình ngoài hoặc đọc ghi tệp hệ điều hành.
- CI kiểm tra mã nguồn, đóng gói JAR, khởi động thử server Fabric và tạo SHA-256/chứng thực GitHub.
- Chưa kiểm thử đồ họa với toàn bộ mod của bạn hoặc server nhiều người. Nên sao lưu world trước khi cài hoặc nâng cấp.

**Mã nguồn hiện ở nhánh `character-mod` của repository `powers`, hoàn toàn tách biệt với nhánh `main` của mod Siêu Năng Lực Siêu Yếu.**
