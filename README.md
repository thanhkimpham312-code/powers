# Siêu Năng Lực Siêu Yếu — v0.8.0

Minecraft Java **1.21.11**, Fabric Loader/Fabric API. **Bản này là một cuộc chuyển đổi hệ thống** so với v0.7.1.

## Thiết kế mới

- **24 dị năng chính thức, toàn bộ là nội tại đặc thù**, không cần điều kiện kích hoạt, không hồi chiêu, không sử dụng phím G.
- Người chơi chỉ sở hữu tối đa **3 dị năng**. Lõi Dị Năng gacha 1 trong 24 loại, **xác suất ngang nhau**, không phân độ hiếm.
- Khi đang đủ 3 ô và roll một dị năng mới, **phím 1** mở menu so sánh 2 cột. Dùng ◀/▶ để chọn một trong 3 ô cần thay, chọn **THAY Ô NÀY** hoặc **GIỮ + HOÀN PHÍ**. Giữ sẽ hoàn trả đúng 1 Lõi Dị Năng đã dùng.
- Roll trùng dị năng đang sở hữu nhận **1 Mảnh Dị Năng**. Tích **3 mảnh** có thể gacha thêm 1 lần từ nút trong menu phím 1. Nếu không thích kết quả, nút Giữ hoàn lại 3 mảnh. Mảnh không thể chế tạo.
- **Gen Siêu Năng đã bị xóa hoàn toàn:** không còn vật phẩm, phôi, công thức, kỹ thuật, phím G hay giao diện Gen.
- **7 Khế Ước Ràng Buộc trở thành 7 vật phẩm buff**, khác nhau rõ ràng. Chuột phải nhận buff **ngay lập tức**, đồng thời chịu một debuff chiến thuật. Không chờ kích hoạt dị năng và không tốn thêm tài nguyên ngoài vật phẩm khế ước.
- Không thêm boss, không cần nhiều người, chơi hoàn toàn một mình.

## 24 dị năng nội tại trong pool gacha

### 8 nội tại khai thác

| Dị năng | Tác dụng |
|---|---|
| Lâm Thủ | Đào mọi loại **lá nhanh hơn 50%** |
| Thớ Gỗ | Chặt các loại thân gỗ nhanh hơn 35% |
| Thạch Công | Đào khối dùng cuốc chim nhanh hơn 20% |
| Cát Hành | Đào cát, cát đỏ và sỏi nhanh hơn 50% |
| Trầm Thạch | Đào obsidian/crying obsidian nhanh hơn 25% |
| Tinh Kính | Phá kính và tấm kính nhanh hơn 40% |
| Địa Nhiệt | Đào netherrack nhanh hơn 40% |
| Băng Thủ | Phá băng (Ice, Packed/Blue/Frosted Ice) nhanh hơn 35% |

### 8 nội tại săn quái

| Dị năng | Tác dụng với đòn đánh trực tiếp |
|---|---|
| Khắc Tinh Nhện | +1 sát thương với Spider/Cave Spider |
| Phá Cốt | +1 sát thương với Skeleton/Stray/Wither Skeleton |
| Táng Ảnh | +1 sát thương với Zombie/Husk/Drowned |
| Tiêu Nổ | +1,5 sát thương với Creeper |
| Đoạn Giới | +2 sát thương với Enderman |
| Diệt Hỏa | +1,5 sát thương với Blaze |
| Sát Côn | +1,5 sát thương với Silverfish/Endermite |
| Vệ Thành | +1 sát thương với Pillager/Vindicator/Evoker |

### 8 nội tại thích nghi môi trường

| Dị năng | Lợi ích tự động |
|---|---|
| Dạ Nhãn | Night Vision khi trời đêm |
| Thủy Phổi | Water Breathing khi lặn dưới nước |
| Vũ Bộ | Speed I khi đứng dưới mưa |
| Vũ Lạc | Slow Falling khi rơi đủ cao |
| Tuyết Hành | Speed I trên Snow/Snow Block |
| Nham Giáp | Fire Resistance trên Magma Block |
| Nê Hành | Speed I khi đứng trên Mud |
| Lướt Thủy | Dolphin's Grace khi bơi dưới nước |

*Dị năng thích nghi tự hoạt động khi bạn gặp môi trường thích hợp. Đây là hiệu ứng nội tại, không phải điều kiện kích hoạt kỹ thuật; không cần cầm vật phẩm, không có nút kích hoạt hoặc hồi chiêu.*

## 7 khế ước buff — chuột phải dùng ngay

| Khế ước | Buff nhận được | Debuff phải chịu |
|---|---|---|
| **Dũng Lực** | Strength II, 25 giây | Slowness II, 15 giây |
| **Tốc Hành** | Speed II, 25 giây | Hunger I, 30 giây |
| **Thiết Bích** | Resistance II, 16 giây | Slowness II, 20 giây |
| **Hư Ảnh** | Invisibility, 28 giây | Blindness, 6 giây |
| **Khai Phá** | Haste III, 45 giây | Weakness I, 30 giây |
| **Tái Sinh** | Regeneration II 15 giây + Absorption I 30 giây | Mining Fatigue I, 20 giây |
| **Phi Hành** | Jump Boost III + Slow Falling, 30 giây | Weakness I, 30 giây |

Mỗi khế ước giữ **texture riêng và công thức chế tạo cũ**; đã đổi tên, công dụng và mô tả tooltip tiếng Việt/Anh cho phù hợp. Không cần sở hữu dị năng để dùng khế ước buff. Có thể dùng nhiều loại nhưng các buff/debuff trùng nhau tuân theo cơ chế hiệu ứng Minecraft.

## Công thức và vật phẩm

Chỉ còn **9 vật phẩm** (Lõi Dị Năng, Mảnh Dị Năng, 7 Khế Ước). Cả 9 có texture riêng 32×32 và model Minecraft 1.21.11; **8 công thức chế tạo** dành cho Lõi và 7 Khế Ước. Mảnh Dị Năng chỉ có từ gacha trùng.

Xem JSON trong `src/main/resources/data/weakpowers/recipe/`; không còn file gene, vật phẩm Gen hay Phôi Gen.

## Nâng cấp từ v0.7.1 và dữ liệu thế giới

- Các dị năng thường cũ (gọi sét, dựng tường, buff điều kiện...) không còn trong pool; khi vào world, game xóa tag của sức mạnh đã ngừng hỗ trợ và **trả lại 1 Lõi Dị Năng cho mỗi tag** để gacha nội tại mới.
- Hai dị năng Lâm Thủ và Khắc Tinh Nhện đang sở hữu vẫn được giữ nguyên.
- Hệ trang bị Gen cũ bị hủy; tag Gen đang trang bị được quy đổi thành Lõi Dị Năng. **Vật phẩm Gen cũ trong túi đồ không có registry tương ứng nữa**, nên có thể biến mất khi mở world phiên bản mới. Hãy sao lưu world và cất đồ cần giữ trước khi nâng cấp.
- Mảnh Dị Năng cũ vẫn tồn tại và hiện dùng để gacha lại (3 mảnh/lần).
- Tên gốc của 7 vật phẩm khế ước `weakpowers:<name>_pact` giữ nguyên nên các vật phẩm khế ước trong túi có thể sử dụng buff theo hệ mới.

## Build và an toàn

[Mở GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml) → chọn build v0.8.0 có dấu xanh → tải `Super-Weak-Powers-0.8.0-Verified-Fabric-1.21.11`. Giải nén artifact, lấy JAR và kiểm tra `SHA256SUMS.txt`. Quy trình build kiểm tra mã nguồn, tài nguyên, thử **khởi động máy chủ Fabric** và xin chứng thực nguồn gốc GitHub.

Cài Fabric Loader + Fabric API, chỉ giữ **một phiên bản** Super Weak Powers trong thư mục `mods`. Chưa thử trực tiếp trên máy của bạn có nhiều mod khác; nếu gặp crash, gửi log mới. Sao lưu world trước khi nâng cấp lớn.
