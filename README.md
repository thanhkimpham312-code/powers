# Character Styles v0.3.1 — Hidden Gem: toandaden

Minecraft Java **1.21.11 / Fabric Loader + Fabric API**. Đây là **mod Character riêng**, nằm trên nhánh `character-mod` của repository `powers`. Không thay đổi mod `weakpowers` trên nhánh `main`.

## Vật phẩm mới: Hidden Gem - toandaden

- **ID:** `characterstyles:hidden_gem_toandaden`
- **Hình biểu tượng:** **texture pixel-art riêng 64×64**: tinh thể Sát Thủ đen/xám đậm, lõi tím và các tia xanh lam; không còn dùng texture Echo Shard.
- **Cách dùng:** cầm viên Gem, **chuột phải** → mở khóa vĩnh viễn toandaden (Sát Thủ) và chuyển sang nhân vật này.
- **Tiêu hao:** chỉ mất **1 viên Gem trong lần mở khóa đầu tiên**, không mất HP/XP. Sau đó có thể chọn lại toandaden trong menu **C** mà không cần Gem mới.
- Nếu đang ở thời gian khóa đổi nhân vật 30 giây, chuột phải sẽ báo còn bao nhiêu giây; **không tiêu hao Gem khi thất bại**.
- Khi chưa mở khóa, menu C có thẻ Sát Thủ nhưng nút sẽ ghi **CẦN GEM**, không thể chọn lách qua vật phẩm.
- Người đã chọn toandaden trong bản v0.2.0 **được tự động công nhận đã mở khóa** khi đăng nhập vào world v0.3.1, không cần tìm Gem lại.

**Công thức chế tạo** (bàn crafting 3×3):

```text
Obsidian     Echo Shard     Obsidian
Echo Shard   Amethyst Shard Echo Shard
Obsidian     Echo Shard     Obsidian
```

Trong Creative hoặc để thử nhanh: `/give @s characterstyles:hidden_gem_toandaden`.

## SON giờ là nội tại tự động — xóa keybind

**Đã xóa hoàn toàn keybind phím 1 dành cho SON.** Không còn nút kích hoạt SON, không cần nhấn phím **R** cho toandaden.

Khi chọn Sát Thủ, nếu **SON đã hết hồi chiêu**, đòn tấn công hợp lệ đầu tiên từ **quái thù địch hoặc người chơi khác** sẽ bị **chặn hoàn toàn, không trừ HP**. Sau khi chặn, SON bắt đầu **hồi 60 giây**; trong thời gian đó các đòn tiếp theo vẫn gây sát thương như bình thường. Hết 60 giây, SON tự sẵn sàng chặn đòn kế tiếp. SON không chặn rơi, lửa, dung nham, ngạt hoặc những loại sát thương môi trường.

**Giữ nguyên đặc điểm Sát Thủ:** 5 tim tối đa, 15 điểm đói tối đa, Speed II, Hero of the Village III, và khi dùng bàn enchant có 80% cơ hội tăng một cấp phù phép (không vượt cấp tối đa bình thường). Áo da màu đen và hiệu ứng khói riêng không thay đổi.

## Ba nhân vật khác

Kiếm Khách Gió (Lướt Phong, R, 14 giây), Pháp Sư Lửa (Viêm Hoàn, R, 22 giây), Hộ Vệ Đá (Địa Chấn, R, 26 giây) không thay đổi. Dùng **C** để mở menu chọn nhân vật và **R** cho kỹ năng chủ động của ba nhân vật này. Khi đã mở khóa toandaden, cũng có thể chuyển lại từ menu C sau thời gian chờ 30 giây.

## Cài đặt

1. Cài Minecraft Java 1.21.11, Fabric Loader và Fabric API.
2. Vào [GitHub Actions của nhánh character-mod](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml?query=branch%3Acharacter-mod), chọn lượt build **v0.3.1** thành công.
3. Tải artifact `Character-Styles-0.3.1-Fabric-1.21.11`, giải nén để lấy `character-styles-0.3.1.jar`.
4. Xóa mọi bản `character-styles-0.2.0.jar` hoặc `character-styles-0.3.0.jar` cũ khỏi `mods`, đưa JAR mới vào. Có thể cài song song với `super-weak-powers`.

Bản build CI kiểm tra mã, công thức, item model, compile Java, khởi động thử Fabric, kiểm tra checksum JAR và chứng thực GitHub. **Khởi động server không thay thế việc kiểm thử tính năng tận tay trong Minecraft.** Nên sao lưu world trước khi cập nhật.

## v0.3.1 — Texture riêng cho Hidden Gem

- Bổ sung `assets/characterstyles/textures/item/hidden_gem_toandaden.png` (64×64 RGBA trong suốt), thiết kế **đen – tím – xanh lam** độc quyền cho toandaden.
- Model `assets/characterstyles/models/item/hidden_gem_toandaden.json` dùng trực tiếp texture của mod, **không tham chiếu Echo Shard**.
- Tên item, ID, công thức, cách chuột phải mở khóa, và SON nội tại **không đổi**.
- Bổ sung kiểm thử asset và kiểm tra texture có thực sự được đóng gói trong JAR.
