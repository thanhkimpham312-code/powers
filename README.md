# Character Styles v0.3.2 — Nhận Sát Thủ bằng Hidden Gem

Dành cho **Minecraft Java 1.21.11 • Fabric + Fabric API**. Dự án độc lập ở nhánh `character-mod` của repository `powers`. Không thay đổi `Super Weak Powers` trên nhánh `main`.

## Nhận nhân vật: Không cần menu

- **Đã xóa màn hình chọn nhân vật và keybind C.** Không còn nút để chọn nhân vật từ menu.
- Muốn trở thành **toandaden – Sát Thủ**, cầm **Hidden Gem – toandaden** và **nhấn chuột phải**. Ngay lúc đó nhân vật đổi sang Sát Thủ, không yêu cầu chờ 30 giây để đổi.
- ID vật phẩm: `characterstyles:hidden_gem_toandaden`. Dùng texture pixel-art riêng **64×64** đen–tím–xanh.
- **Chỉ tiêu hao viên Hidden Gem trong lần mở khóa đầu tiên**. Nhân vật được lưu bằng tag người chơi và tồn tại sau khi thoát vào lại thế giới.
- Nếu đã mở khóa ở bản trước, dùng Hidden Gem lần nữa có thể đưa người chơi trở lại toandaden **mà không mất vật phẩm**. Người chơi đã chọn Sát Thủ ở bản cũ vẫn được nhận diện.
- Đã loại bỏ tính năng **tặng áo da/trang phục** khi nhận Sát Thủ; không cần mặc trang phục để có các sức mạnh. Áo da đã nhận trong các bản cũ không bị tự xóa khỏi túi đồ.

Công thức crafting Hidden Gem (3×3):

```text
Obsidian      Echo Shard      Obsidian
Echo Shard    Amethyst Shard  Echo Shard
Obsidian      Echo Shard      Obsidian
```

Để lấy thử trong Creative:

```mcfunction
/give @s characterstyles:hidden_gem_toandaden
```

## Chỉ số và sức mạnh của toandaden

| Khả năng | Thiết lập |
|---|---|
| Máu tối đa | **5 tim / 10 HP** |
| Thanh đói tối đa | **15 điểm đói** (HUD vanilla vẫn có 20 nấc nhưng không thể vượt 15 khi là Sát Thủ) |
| Buff thường trực | **Speed II** và **Hero of the Village III** |
| Phù phép | Qua bàn enchant: **80% xác suất nâng các enchant thêm 1 cấp**, không vượt giới hạn cấp enchant Minecraft |
| Nội tại SON | **Tự động chặn hoàn toàn một đòn tấn công** kế tiếp từ quái thù địch hoặc người chơi khác, kể cả đạn có nguồn tấn công hợp lệ |
| Hồi SON | **30 giây kể từ lúc chặn đòn**; hết hồi chiêu tự bảo vệ lại. Không cần bấm phím |
| SON không chặn | Sát thương rơi, lửa/dung nham, ngạt, môi trường |
| Ngoại hình | **Không yêu cầu hoặc tự cấp trang phục**; người chơi có thể mặc giáp bình thường |

## Các nhân vật cũ

Ba nhân vật Kiếm Khách Gió, Pháp Sư Lửa và Hộ Vệ Đá vẫn được giữ trong mã để không ảnh hưởng dữ liệu thế giới cũ, nhưng **không còn menu để chọn chúng**; mod hiện chỉ có cách kích hoạt mới qua Hidden Gem dành cho toandaden. Phím **R** chỉ còn phục vụ các kỹ năng chủ động nếu một thế giới cũ đang sở hữu một trong ba nhân vật đó. SON luôn tự động, không có phím riêng.

## Cài đặt

1. Cài Minecraft Java 1.21.11 với Fabric Loader và Fabric API.
2. Mở [lượt build của nhánh character-mod trên GitHub](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml?query=branch%3Acharacter-mod) và tải artifact **Character-Styles-0.3.2-Fabric-1.21.11** của bản build thành công.
3. Giải nén lấy `character-styles-0.3.2.jar`, bỏ các JAR `character-styles` cũ khỏi thư mục `mods` rồi đưa bản mới vào.
4. Sao lưu world trước khi cập nhật. Mod này cài đồng thời được với `super-weak-powers`.

CI kiểm tra nguồn, dữ liệu, biên dịch Java, khởi động máy chủ Fabric thật, kiểm tra texture và nội dung JAR, kiểm SHA-256 và chứng thực GitHub. **CI không thay thế kiểm thử tình huống SON trong game bằng tay.**
