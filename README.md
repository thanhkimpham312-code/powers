# Hidden Gem – SON / SONHUB (Minecraft Java 1.21.11)

**Phiên bản 0.4.0 • Fabric Loader + Fabric API.** Mod độc lập, sử dụng ID `characterstyles` để thay thế Character Styles trước đó; **không còn hệ nhân vật** hoặc menu chọn.

## Hidden Gem – SON

ID chính: `characterstyles:hidden_gem_son`. Texture riêng tinh thể đen–tím–xanh lam 64×64. Cầm viên Gem và **chuột phải** để mở khóa.

**Viên Gem thứ nhất**: mở khóa **SON**, dùng **phím 1**. Khi ngắm một quái thù địch hoặc người chơi khác phía trước (tầm 20 khối, không bị che khuất), SON khóa mục tiêu và tạo **viền đỏ phát sáng** bằng hiệu ứng Glowing và đội scoreboard màu đỏ. Không có hồi chiêu lúc khóa.

Mục tiêu bị khóa **không tự hết hạn trong phiên chơi**. Khi chính mục tiêu thực hiện **đòn tấn công kế tiếp** (kể cả đạn được gán chủ sở hữu), đòn bị chặn hoàn toàn, viền đỏ được xóa, SON **dùng lại ngay lập tức**. Nếu đang khóa một mục tiêu mà người dùng bị **kẻ địch khác đánh**, dấu bị gỡ, đòn vẫn trúng và SON **hồi 10 giây**. Nếu mục tiêu chết/biến mất, dấu cũng được gỡ mà không hồi chiêu. Không thể đồng thời khóa hai mục tiêu.

**Viên Gem thứ hai**: mở khóa **ultimate SONHUB**, thay thế SON ở phím 1, tiêu hao viên thứ hai. Sau khi đã có đủ hai Gem, dùng thêm Gem sẽ không tiêu hao.

## SONHUB – Lãnh địa

Nhấn **1** tạo một lãnh địa **bán kính 20 khối** với tâm cố định tại nơi đứng, thời gian tồn tại **20 giây**. Một vòng hạt bụi đỏ đánh dấu ranh giới. **Mọi quái thù địch đang ở trong vòng không thể gây sát thương bằng các đòn tấn công**, kể cả vào người chơi khác hoặc sinh vật khác. Quái vẫn đi lại, tấn công về mặt hoạt ảnh nhưng đòn đánh bị vô hiệu. Người chơi PvP không bị hạn chế bởi lãnh địa; quái ở ngoài phạm vi vẫn có thể đánh bình thường.

Không được mở chồng nhiều lãnh địa của cùng một người. Sau khi lãnh địa hết 20 giây, có thể kích hoạt lại; **không có thời gian hồi bổ sung**, vì chưa quy định riêng cho ultimate.

## Công thức chế tạo

```
Obsidian       Echo Shard        Obsidian
Echo Shard     Amethyst Shard    Echo Shard
Obsidian       Echo Shard        Obsidian
```

Lệnh lấy thử: `/give @s characterstyles:hidden_gem_son 2`.

## Tương thích bản cũ

- Người đã mở khóa **toandaden** bằng Gem cũ sẽ có **SON cấp 1**. Item ID cũ `characterstyles:hidden_gem_toandaden` vẫn còn đăng ký và đổi tên hiển thị thành **Hidden Gem – SON**, hoạt động như Gem mới; chỉ item mới có công thức chế tạo.
- **Bỏ toàn bộ hệ nhân vật**, nên không còn 5 tim, 15 đói, Speed II, Hero of the Village III, áo giáp hoặc cộng enchant 80%. Không cần menu, phím C hoặc R.
- Dấu SON có hiệu lực không giới hạn thời gian **khi người chơi và mục tiêu còn trong phiên máy chủ**. Để tránh bị sót glow/đội, dấu sẽ gỡ khi người chơi logout hoặc mục tiêu chết; không lưu qua restart server.
- Phím **1** có thể xung đột với chọn Hotbar Slot 1 mặc định. Có thể đổi trong Options → Controls → Key Binds.
- Thế giới cũ cần **sao lưu trước khi nâng cấp**. Mod cài cùng `super-weak-powers` bình thường.

## Tải JAR

[GitHub Actions của nhánh character-mod](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml?query=branch%3Acharacter-mod) → chọn lượt build thành công của v0.4.0 → artifact **Hidden-Gem-SON-0.4.0-Fabric-1.21.11**. Giải nén, chép `character-styles-0.4.0.jar` vào `mods` và xóa JAR Character Styles cũ.

Workflow kiểm tra mã, ảnh/recipe, biên dịch, khởi động Minecraft/Fabric thật, xác minh JAR và mã SHA-256. Chưa thử thủ công toàn bộ tình huống đánh dấu/SONHUB cùng các mod khác.
