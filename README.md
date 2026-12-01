# Siêu Năng Lực Siêu Yếu — v0.9.0
Minecraft **Java 1.21.11**, Fabric Loader + Fabric API.

## Hệ thống sau cập nhật

- **24 dị năng chính thức**, toàn bộ là **nội tại đặc thù**, **không tạo ra buff/hiệu ứng thuốc (potion status effect)**. Thay vào đó, dị năng tác động trực tiếp tới tốc độ phá từng nhóm khối, sát thương vào từng nhóm quái, giảm sát thương môi trường hay tác động tình huống cụ thể.
- Mỗi người chơi **tối đa 3 dị năng**. Lõi Dị Năng (`weakpowers:power_core`) gacha với xác suất bằng nhau giữa **các năng lực chưa sở hữu**. Không xuất hiện gacha trùng; không còn Mảnh Dị Năng.
- Khi đã đủ 3 ô, gacha ra dị năng mới thì phím **1** mở menu **so sánh 2 cột** và chọn 1 ô để thay. Bấm **Giữ** thì được **hoàn 1 Lõi Dị Năng**. Không có boss mới, chơi một mình bình thường.
- **Mảnh Dị Năng bị xóa hoàn toàn**: không còn item, texture, công thức, gacha mảnh, nút đổi mảnh trong menu. **Gen Siêu Năng đã bị bỏ từ bản trước**.

## 24 dị năng — không có potion buff

| Nhóm | Các năng lực và hiệu ứng nội tại |
|---|---|
| Khai thác (8) | Lâm Thủ: lá +50%; Thớ Gỗ: gỗ +35%; Thạch Công: khối cuốc chim +20%; Cát Hành: cát/sỏi +50%; Trầm Thạch: obsidian +25%; Tinh Kính: kính +40%; Địa Nhiệt: netherrack +40%; Băng Thủ: băng +35% tốc độ phá |
| Chiến đấu (8) | Khắc Tinh Nhện: +1 sát thương nhện; Phá Cốt: +1 với skeleton; Táng Ảnh: +1 zombie; Tiêu Nổ: +1,5 creeper; Đoạn Giới: +2 Enderman; Diệt Hỏa: +1,5 Blaze; Sát Côn: +1,5 silverfish/endermite; Vệ Thành: +1 illager |
| Đặc thù theo môi trường (8) | Dạ Khai: đào nhanh +25% về đêm; Thủy Phôi: đào nhanh +30% khi lặn; Vũ Công: đào +20% dưới mưa; Vũ Lạc: giảm 30% sát thương rơi; Tuyết Hành: phá tuyết +50%; Nham Giáp: giảm 30% sát thương lửa; Nê Công: phá bùn/đất sét +40%; Lướt Thủy: đánh quái thêm 1 sát thương khi lặn |

Các dị năng hoạt động tự động **không cần phím bấm, không có hồi chiêu**. Một số chỉ có tác dụng trong tình huống được mô tả, nhưng không cấp bất kỳ hiệu ứng Speed, Strength, Night Vision, Water Breathing, Resistance, Haste... nào. **Chỉ khế ước mới cấp các buff này.**

## 7 Khế Ước Ràng Buộc: cái giá là điều kiện kích hoạt

Cầm khế ước và chuột phải. Nếu **chưa đủ điều kiện**, không nhận buff và **không mất khế ước**. Nếu đủ, khế ước bị tiêu thụ và nhận buff ngay. **Không có debuff, mất máu/XP thêm hoặc mất nguyên liệu khi kích hoạt; điều kiện mới là cái giá chiến thuật.**

| Khế ước | Buff | Điều kiện kích hoạt bắt buộc |
|---|---|---|
| **Dũng Lực** | Strength II, 25 giây | Còn tối đa 50% máu **và** có ≥ 1 quái thù địch trong 7 khối |
| **Tốc Hành** | Speed II, 25 giây | Đang chạy nước rút, thanh đói ≥ 14, Y ≥ 64 |
| **Thiết Bích** | Resistance II, 16 giây | Cầm khiên ở tay phụ **và** có ≥ 2 quái thù địch trong 8 khối |
| **Hư Ảnh** | Invisibility, 28 giây | Đang cúi người **và** thời gian thế giới là ban đêm (tick 13000–23000) |
| **Khai Phá** | Haste III, 45 giây | Y ≤ 32 **và** cầm cuốc sắt ở tay phụ |
| **Tái Sinh** | Regeneration II 15 giây + Absorption I 30 giây | Máu tối đa 50% **và** đứng trên khối thạch anh tím |
| **Phi Hành** | Jump Boost III + Slow Falling, 30 giây | Y ≥ 100 **và** cầm lông vũ ở tay phụ |

Mỗi khế ước có tooltip riêng trong game ghi rõ **BUFF** và **ĐIỀU KIỆN**.

## Vật phẩm và công thức

Chỉ có **8 vật phẩm**: 1 Lõi Dị Năng và 7 Khế Ước Ràng Buộc, tất cả có texture riêng 32×32 và công thức chế tạo. Xem `src/main/resources/data/weakpowers/recipe`. Không có Gen, Phôi Gen hay Mảnh Dị Năng.

## Nâng cấp

Bản v0.9.0 giữ lại các dị năng có ID cũ nhưng **thay đổi tác dụng** của tám dị năng môi trường trước đó: giờ không còn phát hiệu ứng thuốc; chúng thay đổi đào khối hoặc sát thương thay vì Speed/Night Vision/Water Breathing. Nếu đang sở hữu dị năng bị loại trong các bản rất cũ, hệ thống hoàn trả Lõi Dị Năng cho tag không còn hỗ trợ.

**Mảnh Dị Năng trong túi đồ sẽ biến mất khi cập nhật**, vì mod không còn đăng ký item này. Hãy sao lưu world trước khi mở bằng bản v0.9.0, và dùng hết mảnh trong bản cũ nếu cần. Các khế ước cũ giữ ID nên vẫn dùng được, nhưng có **điều kiện kích hoạt mới** và không còn debuff.

## Build và kiểm tra

Vào [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml) và tìm bản build xanh của v0.9.0. Artifact: `Super-Weak-Powers-0.9.0-Verified-Fabric-1.21.11`. Giải nén để lấy `super-weak-powers-0.9.0.jar` và `SHA256SUMS.txt`.

Quy trình build kiểm tra mã, item và recipe, thử khởi động máy chủ Fabric, kiểm tra checksum và chứng thực nguồn gốc bằng GitHub. Build xanh **không đồng nghĩa đã thử mọi điều kiện khế ước trong Minecraft thật**; nên sao lưu world trước khi nâng cấp. Cài đặt Minecraft Java 1.21.11 + Fabric API và chỉ giữ một phiên bản mod trong `mods`.
