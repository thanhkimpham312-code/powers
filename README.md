# Siêu Năng Lực Siêu Yếu — v0.7.1

Minecraft Java **1.21.11**, Fabric Loader + Fabric API. Chơi hoàn toàn một mình, không độ hiếm gacha, không boss mới.

## 1. Hệ thống dị năng: chỉ 3 ô

**Lõi Dị Năng** (`/give @s weakpowers:power_core`) có xác suất ngang nhau cho **18 dị năng thường** (gồm kỹ thuật tình huống, thao túng môi trường và nội tại đặc thù).

- Khi còn 0–2 dị năng, roll được dị năng mới thì tự thêm vào ô trống.
- Khi **đủ 3 dị năng**, roll được dị năng mới sẽ mở trạng thái **chờ quyết định**. Nhấn **1**, dùng hai nút ◀/▶ để chọn **ô hiện tại** cần thay, xem hai năng lực cạnh nhau, rồi chọn **THAY Ô NÀY** hoặc **GIỮ 3 DỊ NĂNG**. Không mất dị năng khi chỉ mở menu.
- Nếu roll trùng một dị năng **hiện đang sở hữu**, được **Mảnh Dị Năng** thay vì nhận thêm bản sao. Chỉ nhận mảnh qua gacha trùng, **không có công thức chế tạo**.
- Một mảnh giúp xóa **vĩnh viễn một** điều kiện kích hoạt của một dị năng có điều kiện. Dị năng nội tại không có điều kiện nên không cần mảnh.
- Người chơi không thể kích hoạt Gen khi đang sở hữu bất kỳ dị năng thường nào.

## 2. Gen Siêu Năng hoàn toàn loại trừ dị năng thường

8 Gen vẫn là lựa chọn **ổn định, không cần điều kiện**, dùng phím **G**, có hồi chiêu tương đối ngắn: Trọng Lực, Dừng Thời Gian, Dịch Chuyển, Không Gian, Hỏa Năng, Băng Năng, Điện Năng, Tái Tạo.

**Chỉ được trang bị một Gen hoặc tối đa ba dị năng thường — tuyệt đối không được cả hai.**

- Chuột phải vào vật phẩm Gen khi chưa có sức mạnh: trang bị ngay.
- Khi đã có dị năng thường hoặc Gen khác, Gen mới vào trạng thái chờ. Mở menu **1** để so sánh và xác nhận.
- Chuyển từ 1–3 dị năng sang Gen: các dị năng bị thay được **hoàn trả bằng số Lõi Dị Năng tương ứng**, Gen mới được trang bị.
- Chuyển từ Gen sang dị năng thường: vật phẩm Gen cũ được trả vào túi đồ.
- Đổi Gen: vật phẩm Gen cũ được trả vào túi; nếu hủy đổi, Gen mới được trả lại.
- Khi nâng cấp thế giới v0.6 trở về trước có hơn ba dị năng: giữ tối đa ba (theo thứ tự danh sách), các ô dư được hoàn trả Lõi; nếu vừa có Gen vừa có dị năng thì ưu tiên giữ dị năng và trả Gen dưới dạng vật phẩm. **Sao lưu world trước khi nâng cấp.**

## 3. Dị năng đặc biệt vẫn tác động lên thế giới

Đây **không chỉ là mod buff**. Các dị năng dưới đây vẫn có hiệu ứng ngoài thế giới thật:

| Dị năng | Kỹ thuật tác động thế giới | Điều kiện |
|---|---|---|
| Lôi Điện Tụ Kích | **Gọi sét thật** vào quái gần nhất | Trời có giông; cầm Copper Ingot; đứng Copper Block |
| Kết Giới Địa Thạch | **Dựng tường Stone Bricks 3×2** | Đứng trên Stone; cầm Shield; ít nhất 2 quái ở gần |
| Băng Lộ | **Biến nước thành Frosted Ice** | Đứng Packed Ice; cầm Snowball; có nước gần |
| Hỏa Trận | **Dựng vòng lửa** trên vùng trống trước mặt | Ở Nether; cầm Blaze Rod; đang cúi |
| Mộc Tù | **Đặt mạng nhện quanh quái** | Đứng Moss Block; cầm Vine; có quái gần |
| Bạo Phong | Đẩy lùi quái bằng lực vật lý | Y > 100; cầm Feather; đang chạy nước rút |
| Thủy Triều Nghịch | Nâng quái bằng dòng nước, tăng bơi | Đang ở dưới nước; cầm Nautilus Shell; biome Ocean/River |

Các kỹ thuật tác động thế giới **không có hồi chiêu mặc định**, nhưng phải làm mất và tái lập ít nhất một điều kiện giữa hai lần kích hoạt. Điều kiện được kiểm tra **mỗi tick**, tránh bỏ lỡ khoảnh khắc rơi hoặc chạy nước rút. Nếu kỹ thuật cần mục tiêu, vị trí nước/trống mà thiếu thì không kích hoạt.

**Để thử bằng lệnh:** Trong world bật cheat, dùng `/tag @s add weakpowers.owned.loi_dien` để nhận Lôi Điện Tụ Kích, hoặc `/tag @s add weakpowers.owned.ket_gioi` để nhận Kết Giới Địa Thạch (nhớ giữ giới hạn ba dị năng).

## 4. Dị năng nội tại mới — không cần điều kiện

| Dị năng | Tác dụng |
|---|---|
| **Lâm Thủ** | Đào tất cả khối thuộc nhóm **lá cây nhanh hơn 50%**, trong chế độ Sinh Tồn |
| **Khắc Tinh Nhện** | Gây **thêm đúng 1 sát thương thô** lên nhện thường hoặc nhện hang bằng đòn đánh trực tiếp |

Cả hai là các dị năng gacha như bình thường: **không có điều kiện kích hoạt, không hồi chiêu**. Lâm Thủ được tính vào tốc độ phá khối; Khắc Tinh Nhện cộng vào sát thương trước khi xử lý giáp/kháng (không phải thêm một đòn riêng). Hai nội tại cũng tính vào giới hạn **3 ô**.

Các dị năng dạng buff (Cấm Vực, Bất Khả Tri, Cộng Hưởng, Nén Không Gian, Điểm Bão Hòa...) vẫn còn. Buff dễ duy trì thường xuyên có hồi chiêu 20–45 giây.

## 5. Bảy Khế Ước Ràng Buộc

Các khế ước vẫn có thể dùng với hệ dị năng **hoặc** hệ Gen, không thay đổi số ô. **Cái giá là debuff/hạn chế kỹ thuật, không phải trả thêm máu/XP/vật liệu khi ký.** Chuột phải dùng một khế ước; sức mạnh của lần thi triển thành công tiếp theo trong 60 giây được khuếch đại. Không được chồng nhiều khế ước.

| Khế ước | Lợi ích | Cái giá |
|---|---|---|
| Bộc Phát | Mạnh ×1,85 | Slowness II 10 giây |
| Trường Hiệu | Thời lượng ×2, mạnh ×1,2, tầm ×1,25 | Hunger II 25 giây |
| Viễn Vực | Tầm ×2,1, mạnh ×1,15 | Blindness 7 giây |
| Ẩn Tầm | Mạnh ×1,35, tầm ×1,65 | Darkness 13 giây, thời lượng kỹ thuật ×0,7 |
| Quá Tải | Mạnh ×1,7 | Weakness II + Glowing, thời lượng ×0,65 |
| Phong Ấn | Mạnh ×1,5, tầm ×1,3, thời lượng ×1,4 | Slowness II, hồi chiêu dài hơn (kỹ thuật không hồi bị khóa 15 giây) |
| Gia Tốc | Hồi chiêu ×0,45, mạnh ×1,2, tầm ×1,25 | Weakness II, thời lượng ×0,5 |

## 6. Texture, công thức và bảo mật

- Có **18 vật phẩm** (Lõi, Mảnh, Phôi Gen, 8 Gen, 7 Khế Ước), mỗi vật phẩm có **texture 32×32 riêng** và model JSON.
- Có **17 công thức chế tạo** (tất cả trừ Mảnh Dị Năng).
- Không có item mới cho nội tại Lâm Thủ/Khắc Tinh Nhện: chúng nằm trong pool gacha Lõi Dị Năng.
- Quy trình GitHub Actions kiểm tra JSON, texture, công thức, mã nguồn, JAR, SHA-256 và chứng thực GitHub.
- File v0.7.1: [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml), artifact **Super-Weak-Powers-0.7.1-Verified-Fabric-1.21.11**.
- Giải nén và giữ **duy nhất** JAR mới cùng Fabric API trong `mods`. Sao lưu world vì dữ liệu sở hữu được giới hạn ba ô.

**Lưu ý:** Build được không có nghĩa đã kiểm thử thực tế trong Minecraft. Sét, lửa và tường có thể làm thay đổi công trình, nên thử nghiệm trên world sao lưu.


## v0.7.1: sửa crash khi vào game

Minecraft 1.21.11 dùng Mojang mappings cho `Player.getDestroySpeed(BlockState)`. Bản trước vô tình dùng tên Yarn `getBlockBreakingSpeed` trong mixin Lâm Thủ nên Loader không tìm ra phương thức khi khởi động, khiến game crash trước khi vào menu. Bản sửa dùng đúng `getDestroySpeed`. Không cần tắt mod khác. Nếu gặp lỗi khác, gửi tiếp `latest.log`.
