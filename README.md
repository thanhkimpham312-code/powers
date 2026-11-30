# Siêu Năng Lực Siêu Yếu v0.4.0
Minecraft Java **1.21.11**, Fabric Loader + Fabric API.

## Hệ thống sức mạnh

- **10 dị năng gacha**, xác suất ngang nhau; mỗi dị năng thường tự động kích hoạt khi đáp ứng **2 điều kiện** về trạng thái, biome, thời tiết hoặc vật phẩm.
- Lõi Dị Năng `/give @s weakpowers:power_core` gacha kỹ thuật. Gacha trùng kỹ thuật đã sở hữu -> nhận 1 Mảnh Dị Năng. Một mảnh giúp xóa vĩnh viễn 1 điều kiện của 1 dị năng thường.
- Nếu gacha ra dị năng khác, **phím 1** mở menu **2 cột song song**: HIỆN TẠI / DỊ NĂNG MỚI, mô tả, điều kiện và hồi chiêu. Bấm GIỮ hoặc THAY. Không có độ hiếm.
- **3 Gen Siêu Năng ổn định** là **3 dị năng riêng**, chế tạo chứ không có trong gacha. Chúng thay thế hoàn toàn dị năng hiện tại, không cộng dồn. Gen không có điều kiện kích hoạt; nhấn **G** để thi triển, có hồi chiêu riêng.
- **Phôi Gen Siêu Năng** `/give @s weakpowers:supergene` là nguyên liệu dùng để chế tạo 3 Gen bên dưới, không còn là buff thụ động.
- Chơi một mình hoàn toàn được. Không có boss mới, phản tác dụng sau buff, đột biến, hay độ hiếm.

| Dị năng gacha | Điều kiện | Kỹ thuật |
| --- | --- | --- |
| Hoán Vị Tức Thời | Cầm ngọc Ender; HP ≤50% | Đổi vị trí với quái, kháng cự |
| Cấm Vực Trì Hoãn | Cúi; cầm đồng hồ | Giảm tốc quái, tăng tốc bản thân |
| Nghịch Trọng Lực | Rơi nhanh; cầm lông vũ | Quái bay lên, bản thân rơi chậm |
| Mặt Gương Phản Chiếu | Đứng mưa; cầm tấm kính | Đẩy lùi và làm yếu quái |
| Bất Khả Tri | Deep Dark; cúi | Tàng hình + tăng tốc |
| Cộng Hưởng Tinh Thể | Đứng Amethyst; cầm mảnh Amethyst | Xung kích, Đào Nhanh |
| Nén Không Gian | Y ≤0; cầm Eye of Ender | Hút quái + Strength |
| Điểm Bão Hòa | Đói ≤6 điểm; cầm chai mật ong | Hồi phục + hấp thụ |
| **Lôi Điện Tụ Kích** | Trời đang giông; cầm thỏi đồng | Gọi tia sét thực xuống quái gần nhất |
| **Kết Giới Địa Thạch** | Đứng trên đá; cầm khiên | Tạo bức tường gạch đá 3×2 |

## Ba Gen Siêu Năng độc lập

| Vật phẩm | Lệnh lấy | Phím G thi triển |
| --- | --- | --- |
| Gen Trọng Lực | `/give @s weakpowers:gene_gravity` | Nhấc quái trong 12 block, nhận Slow Falling, hồi 65 giây |
| Gen Khí Tượng | `/give @s weakpowers:gene_weather` | Tạo giông, gọi sét và kháng lửa, hồi 90 giây |
| Gen Kiến Tạo | `/give @s weakpowers:gene_matter` | Dựng tường gạch đá 5×3, hồi 65 giây |

Cả 3 dùng **Phôi Gen Siêu Năng** làm thành phần chế tạo; có texture PNG 32×32 riêng. Các công thức ở `src/main/resources/data/weakpowers/recipe`.

## Khế Ước Ràng Buộc (Binding Vows)

**Cầm khế ước, chuột phải** để ký. Phải có dị năng thường và đã hết hồi chiêu; không thể dùng với Gen. Khi ký sẽ **mất tài nguyên và tiêu thụ khế ước ngay**, nhận 60 giây để **tự đáp ứng điều kiện kích hoạt**. Nếu kịp kích hoạt, **lần kỹ thuật đó được cường hóa** và ràng buộc biến mất. Không đáp ứng kịp -> mất giá, không nhận tăng cường. Không chồng nhiều ràng buộc; không bỏ qua điều kiện; không có debuff sau đó.

| Khế ước | Giá phải trả | Cường hóa kỹ thuật |
| --- | --- | --- |
| Sinh Mệnh | 4 tim máu | +1 cấp hiệu ứng, tăng lực đẩy, sét có thêm lần |
| Sinh Tồn | 5 đùi thức ăn | Nhân đôi thời lượng hiệu ứng |
| Tri Thức | 5 cấp XP | Bán kính tác động tăng lên 14 block |
| Hư Không | 2 Ender Pearl | Bán kính lên 17 block, tăng tốc khi kích hoạt |
| Hỏa Diệm | 3 Blaze Powder | Thiêu đốt quái xung quanh, tăng thêm đòn sét |
| Tinh Thể | 4 Amethyst Shard | +1 cấp buff và kết giới rộng 7 block |
| Thiên Không | 6 lông vũ | Tăng thời lượng hiệu ứng trọng lực, thêm Slow Falling |

Rê chuột lên vật phẩm để xem giá, cường hóa, giới hạn và cách dùng bằng tiếng Việt/Anh.

## Tải bản build

Mở [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml) -> chọn build thành công trên nhánh `main` -> Artifact **Super-Weak-Powers-0.4.0-Fabric-1.21.11** -> giải nén và cài JAR cùng Fabric API.

**Lưu ý:** Sét có thể gây cháy; tường đá là block thật và tồn tại đến khi phá. Sao lưu thế giới thử nghiệm trước khi chơi.

**Dữ liệu cũ:** Gen thường `gen_sieu_nang` được chuyển sang Gen Trọng Lực khi chơi bản mới; bản cũ có buff passive ngoài ô năng lực sẽ được chuyển thành lựa chọn trong menu phím 1, không giữ khả năng cộng dồn.
