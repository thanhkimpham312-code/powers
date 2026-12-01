# Siêu Năng Lực Siêu Yếu v0.10.1

**Minecraft Java 1.21.11 • Fabric Loader 0.19.5 • Fabric API**

Bản này tăng từ **24 lên đúng 50 dị năng chính thức**. Có thể chơi hoàn toàn một mình, không thêm boss, không có cấp độ hiếm, không Gen, không Mảnh Dị Năng.

## Luật chơi

- Chuột phải **Lõi Dị Năng** để gacha một năng lực ngẫu nhiên **chưa sở hữu**. Tất cả năng lực chưa sở hữu có xác suất ngang nhau.
- Sở hữu **tối đa 5 dị năng**. Khi đủ 5 ô, kết quả mới hiện trong **menu phím 1** để so sánh hai cột, chuyển ô bằng ◀/▶ và bấm **THAY Ô NÀY** hoặc **GIỮ + HOÀN LÕI**. Chọn giữ được trả lại một Lõi. **Lần roll thứ 6** (khi đã đủ 5 ô) yêu cầu chọn 1 trong 5 dị năng để thay.
- **Tất cả 50 dị năng đều là nội tại đặc thù**, không cấp potion buff, không cần nhấn nút riêng hay chờ hồi chiêu. Một số chỉ phát huy tác dụng khi bạn gặp loại khối, quái hoặc nguồn sát thương cụ thể.
- **Chỉ 7 Khế Ước Ràng Buộc cấp buff.** Chuột phải khi đủ điều kiện, không đủ điều kiện không bị mất khế ước; không kèm debuff.
- Không cần thêm vật phẩm mới cho 26 dị năng: chúng nằm trực tiếp trong pool của Lõi. Số vật phẩm vẫn là 8 (Lõi + 7 Khế Ước), có 8 công thức và texture riêng.

## 20 dị năng khai thác

| Dị năng | Tác dụng |
|---|---|
| Lâm Thủ | Đào lá nhanh hơn 50% |
| Thớ Gỗ | Chặt thân gỗ nhanh hơn 35% |
| Thạch Công | Đào khối dùng cuốc chim nhanh hơn 20% |
| Cát Hành | Đào cát và sỏi nhanh hơn 50% |
| Trầm Thạch | Đào obsidian và crying obsidian nhanh hơn 25% |
| Tinh Kính | Phá kính nhanh hơn 40% |
| Địa Nhiệt | Đào netherrack nhanh hơn 40% |
| Băng Thủ | Phá các loại băng nhanh hơn 35% |
| **Đạo Rơm** | Phá khối rơm nhanh hơn 50% |
| **Tạc Nham** | Đào basalt, smooth basalt, polished basalt nhanh hơn 40% |
| **Hắc Thạch** | Đào blackstone và các biến thể nhanh hơn 35% |
| **Thâm Thạch** | Đào deepslate và cobbled deepslate nhanh hơn 30% |
| **Vi Thạch** | Đào End Stone nhanh hơn 45% |
| **Tiết Len** | Phá khối len nhanh hơn 45% |
| **Quặng Sư** | Đào tất cả khối quặng tên kết thúc bằng `_ore` nhanh hơn 15% |
| **Âm Thạch** | Đào sculk và các biến thể nhanh hơn 40% |
| **Nấm U** | Phá Nether Wart Block / Warped Wart Block nhanh hơn 50% |
| **Đồng Mài** | Đào quặng đồng và các khối đồng thường nhanh hơn 35% |
| **Phá Trạch** | Phá các khối gạch xây thường, Nether Bricks, Mud Bricks nhanh hơn 40% |
| **Hồn Cát** | Đào Soul Sand / Soul Soil nhanh hơn 50% |

## 18 dị năng chiến đấu đặc thù

Các cộng sát thương dưới đây áp dụng cho **đòn đánh trực tiếp** (không cộng cho mũi tên); không tạo potion buff và không tự tấn công.

| Dị năng | Loại quái | Sát thương cộng |
|---|---|---:|
| Khắc Tinh Nhện | Nhện thường, nhện hang | +1 |
| Phá Cốt | Skeleton, Stray, Wither Skeleton | +1 |
| Táng Ảnh | Zombie, Husk, Drowned | +1 |
| Tiêu Nổ | Creeper | +1,5 |
| Đoạn Giới | Enderman | +2 |
| Diệt Hỏa | Blaze | +1,5 |
| Sát Côn | Silverfish, Endermite | +1,5 |
| Vệ Thành | Pillager, Vindicator, Evoker | +1 |
| **Sắc Dược** | Witch | +1,5 |
| **Truy Dạ** | Phantom | +2 |
| **Tán Dịch** | Slime, Magma Cube | +1,5 |
| **Biển Trấn** | Guardian, Elder Guardian | +1,5 |
| **Linh Phá** | Ghast | +2 |
| **Trảm Vàng** | Piglin, Piglin Brute, Zombified Piglin | +1 |
| **Nanh Thú** | Hoglin, Zoglin | +1,5 |
| **Phá Giáp** | Shulker | +2 |
| **Đoạn Hồn** | Vex | +2 |
| **Trảm Phong** | Breeze | +1,5 |

## 12 dị năng môi trường và phòng vệ

| Dị năng | Tác dụng |
|---|---|
| Dạ Khai | Đào khối nhanh hơn 25% vào ban đêm |
| Thủy Phôi | Đào khối nhanh hơn 30% khi đang ở dưới nước |
| Vũ Công | Đào khối nhanh hơn 20% khi đứng dưới mưa |
| Vũ Lạc | Giảm 30% sát thương rơi |
| Tuyết Hành | Phá tuyết nhanh hơn 50% |
| Nham Giáp | Giảm 30% sát thương từ lửa |
| Nê Công | Phá bùn và đất sét nhanh hơn 40% |
| Lướt Thủy | Đánh quái trực tiếp khi đang dưới nước được thêm 1 sát thương |
| **Kiên Bạo** | Giảm 20% sát thương từ vụ nổ |
| **Kháng Tiễn** | Giảm 20% sát thương từ vật phóng |
| **Thị Nước** | Giảm 40% sát thương ngạt nước |
| **Kháng Hàn** | Giảm 40% sát thương đóng băng |

Các chỉ số giảm sát thương có thể tương tác với giáp/kháng phép theo quy tắc Minecraft; chúng không cấp hiệu ứng Resistance.

## 7 khế ước buff — điều kiện kích hoạt là cái giá

| Khế ước | Buff nhận được | Điều kiện để chuột phải |
|---|---|---|
| Dũng Lực | Strength II — 25 giây | Máu ≤ 50% và có 1 quái thù địch trong 7 khối |
| Tốc Hành | Speed II — 25 giây | Chạy nước rút, thanh đói ≥ 14, Y ≥ 64 |
| Thiết Bích | Resistance II — 16 giây | Khiên tay phụ, ít nhất 2 quái thù địch trong 8 khối |
| Hư Ảnh | Invisibility — 28 giây | Cúi người vào ban đêm |
| Khai Phá | Haste III — 45 giây | Y ≤ 32 và cầm cuốc sắt tay phụ |
| Tái Sinh | Regeneration II 15 giây + Absorption I 30 giây | Máu ≤ 50%, đứng trên khối thạch anh tím |
| Phi Hành | Jump Boost III + Slow Falling — 30 giây | Y ≥ 100 và cầm lông vũ tay phụ |

Khi **thiếu điều kiện**, vật phẩm không bị tiêu hao; mô tả item trong game hiển thị từng điều kiện. Không khế ước nào gây debuff.

## Cài đặt

1. Vào [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml).
2. Chọn lượt build có dấu xanh phiên bản **v0.10.1**.
3. Tải artifact `Super-Weak-Powers-0.10.1-Verified-Fabric-1.21.11`; giải nén và lấy `super-weak-powers-0.10.1.jar`.
4. Đưa JAR vào thư mục `mods` của Fabric 1.21.11 cùng Fabric API. Xóa các JAR Super Weak Powers cũ khỏi thư mục `mods`.

**Nâng cấp từ v0.9.0:** 24 dị năng hiện có được giữ lại trong world; 26 dị năng mới tự xuất hiện trong pool gacha. Gen và Mảnh Dị Năng vẫn bị loại bỏ. Hãy sao lưu world trước khi nâng cấp. GitHub Actions kiểm tra cấu trúc JAR, tài nguyên, khởi động máy chủ Fabric và chứng thực SHA-256; việc build xanh chưa thay thế kiểm tra mọi năng lực bằng tay trong game.

## Thay đổi v0.10.1

- Nâng số ô dị năng mỗi người chơi từ **3 lên 5**. Người đang có 3 dị năng giữ nguyên và có thể roll thêm hai ô trống.
- Sau khi đủ 5 ô, lần roll mới được đưa vào trạng thái chờ. Menu phím **1** hiển thị **5 dị năng** và dùng ◀/▶ chọn ô bị thay, hoặc giữ nguyên và nhận lại Lõi Dị Năng.
- **50 dị năng nội tại** và **7 khế ước buff có điều kiện** giữ nguyên. Không có Gen, không có Mảnh Dị Năng.
