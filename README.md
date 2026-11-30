# Siêu Năng Lực Siêu Yếu v0.5.1

Minecraft **Java 1.21.11**, Fabric Loader + Fabric API.

**Khái niệm:** Dị năng thường tương đối mạnh nhưng khó kích hoạt; Gen Siêu Năng là các kỹ thuật mạnh, quen thuộc và hoạt động ổn định, không có điều kiện kích hoạt. Chơi được hoàn toàn một mình, không độ hiếm, không boss mới.

## Cơ chế gacha và menu

- **Lõi Dị Năng**: chuột phải để gacha 1 trong **10 dị năng thường**, xác suất bằng nhau.
- Gacha trùng dị năng đã từng sở hữu: được **1 Mảnh Dị Năng**. Mảnh **không chế tạo được**, chỉ nhận qua gacha trùng.
- Gacha dị năng mới: nhấn **1** mở giao diện **hai cột so sánh**, chọn **Giữ** hoặc **Thay**.
- 1 Mảnh Dị Năng có thể xóa **vĩnh viễn đúng 1 điều kiện kích hoạt của mỗi dị năng thường**; kể cả kỹ thuật có 3 điều kiện cũng chỉ được xóa 1.
- Có thể đổi phím 1/G trong phần Controls.

## 10 dị năng gacha

| Dị năng | Điều kiện bắt buộc | Kỹ thuật |
|---|---|---|
| Hoán Vị Tức Thời | Cầm Ender Pearl; máu ≤ 50% | Đổi chỗ với quái gần nhất, tăng kháng cự |
| Cấm Vực Trì Hoãn | Cúi; cầm đồng hồ | Làm chậm quái, bản thân tăng tốc |
| Nghịch Trọng Lực | Đang rơi nhanh; cầm lông vũ | Cho quái bay lên, bản thân rơi chậm |
| Mặt Gương Phản Chiếu | Đứng dưới mưa; cầm tấm kính | Đẩy và làm yếu quái, tăng kháng cự |
| Bất Khả Tri | Deep Dark; đang cúi | Tàng hình, tăng tốc |
| Cộng Hưởng Tinh Thể | Đứng trên Amethyst Block; cầm Amethyst Shard | Xung kích, đào nhanh, hấp thụ |
| Nén Không Gian | Y ≤ 0; cầm Eye of Ender | Kéo quái, làm chậm và tăng sức đánh |
| Điểm Bão Hòa | Đói ≤ 6 điểm; cầm chai mật ong | Tái sinh và hấp thụ |
| **Lôi Điện Tụ Kích** | **Trời giông; cầm thỏi đồng; đứng trên khối đồng** | Gọi tia sét xuống quái gần nhất |
| **Kết Giới Địa Thạch** | **Đứng trên đá; cầm khiên; có ít nhất 2 quái thù địch trong phạm vi 8 khối** | Dựng tường đá 3×2 |

Kỹ thuật tác động trực tiếp lên thế giới có **3 điều kiện** (kỹ thuật khác có 2). Điều kiện không được thỏa sẽ không kích hoạt; không mất hồi chiêu. Tường là block thật; sét có thể gây cháy. Sao lưu thế giới thử nghiệm.

## 4 Gen Siêu Năng mạnh (không nằm trong gacha)

| Gen | Công dụng, nhấn G | Hồi chiêu |
|---|---|---|
| **Gen Trọng Lực** | Nâng quái trong vòng 15 khối, cho bản thân rơi chậm | 65 giây |
| **Gen Dừng Thời Gian** | Gần như đóng băng và làm yếu quái trong phạm vi 14 khối, 8 giây; không dừng server ticks | 115 giây |
| **Gen Dịch Chuyển** | Dịch chuyển tối đa 14 khối về trước tới vị trí có nền và đủ chỗ trống | 45 giây |
| **Gen Điều Khiển Từ Xa** | Kéo và làm quái bay lên trong phạm vi 16 khối | 70 giây |

Gen được **chế tạo từ Phôi Gen Siêu Năng**, có texture riêng và thay thế hoàn toàn dị năng trước đó. Gen không có điều kiện kích hoạt, nhưng vẫn có hồi chiêu. **Gen Khí Tượng và Gen Kiến Tạo đã bị loại bỏ**. Dị năng người chơi lưu từ v0.4 được chuyển lần lượt sang Gen Dừng Thời Gian/Gen Dịch Chuyển; vật phẩm cũ không còn tồn tại trong registry, nên cần sao lưu trước khi cập nhật.

## 7 Khế Ước Ràng Buộc chiến thuật

**Cầm và chuột phải** để ký. Khế ước áp dụng cho **bất kỳ dị năng nào, kể cả bốn Gen**. Trả chi phí và nhận debuff ngay lập tức; trong **60 giây** tiếp theo, lần kích hoạt thành công của kỹ thuật hiện tại được **khuếch đại**. Dị năng thường vẫn phải đáp ứng điều kiện; Gen vẫn phải nhấn G. Nếu không thi triển được trước hạn, mất chi phí. Không thể chồng nhiều khế ước.

| Khế ước | Giá và debuff người chơi | Buff dị năng / cái giá về chỉ số |
|---|---|---|
| Sinh Mệnh | 4 tim + Weakness II 15s | Cường độ x1.8, hồi chiêu x1.35 |
| Sinh Tồn | 5 đùi thức ăn + Slowness II 20s | Cường độ x1.2, tầm x1.25, thời lượng x1.6 |
| Tri Thức | 5 cấp XP + Weakness I 25s | Tầm x1.75, cường độ x1.15, hồi chiêu x1.25 |
| Hư Không | 2 Ender Pearl + Blindness 8s | Tầm x2, cường độ x1.3, thời lượng x0.7, hồi chiêu x1.15 |
| Hỏa Diệm | 3 Blaze Powder + Weakness II 20s | Cường độ x1.75, tầm x1.15, thời lượng x0.7, hồi chiêu x1.3 |
| Tinh Thể | 4 Amethyst Shard + Slowness II 25s | Cường độ x1.5, tầm x1.35, thời lượng x1.5, hồi chiêu x1.5 |
| Thiên Không | 6 lông vũ + Weakness II 15s | Hồi chiêu x0.55, tầm x1.3, cường độ x1.15, thời lượng x0.8 |

Chỉ số mang tính **cơ chế chung**, không phải thêm riêng buff không liên quan: tầm ảnh hưởng/quãng dịch chuyển, cấp hiệu ứng, thời gian, kích thước tường, số lần sét, lực kéo và hồi chiêu đều chịu ảnh hưởng phù hợp. Tooltip trên mỗi khế ước nêu rõ từng lợi ích và bất lợi.

## Chế tạo toàn bộ vật phẩm (trừ Mảnh Dị Năng)

Công thức nằm ở `src/main/resources/data/weakpowers/recipe/`. Gồm:

- **Lõi Dị Năng**: kim cương, ngọc Ender, thạch anh tím, redstone.
- **Phôi Gen Siêu Năng**: Nether Star, kim cương, Echo Shard và Ghast Tear.
- **4 Gen**: Phôi Gen + nguyên liệu chủ đề (đồng hồ/Echo Shard/Eye of Ender cho thời gian; Ender Pearl/Eye of Ender/kim cương cho dịch chuyển; Amethyst/Echo Shard/Ender Pearl cho điều khiển từ xa; Obsidian/Iron cho trọng lực).
- **7 Khế Ước**: sách ở giữa, nguyên liệu đặc trưng ở bốn cạnh: Redstone, chai mật ong, Bottle o' Enchanting, Ender Pearl, Blaze Powder, Amethyst Shard hoặc Feather.
- **Mảnh Dị Năng**: **không có công thức**, chỉ từ gacha trùng.

Có kiểm tra tự động trong `scripts/validate_assets.py` để xác minh đủ recipe, mô hình và texture PNG 32×32 cho 14 vật phẩm.

## Build

Vào [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml) → chọn build có dấu xanh ở `main` → tải Artifacts `Super-Weak-Powers-0.5.1-Verified-Fabric-1.21.11`. Giải nén file `.jar` vào thư mục `mods` cùng Fabric API cho Minecraft Java 1.21.11.

Build thành công không thay thế bước kiểm tra trong thế giới thật.


## Bản phân phối xác minh v0.5.1

Build này bổ sung kiểm tra tĩnh mã nguồn, kiểm tra cấu trúc JAR, checksum SHA-256 và chứng thực xuất xứ bằng GitHub Actions. **Chức năng gameplay không đổi so với v0.5.0.**

- Artifact tải về chứa **super-weak-powers-0.5.1.jar** cùng **SHA256SUMS.txt**.
- Sau khi tải, so sánh SHA-256 hoặc kiểm tra chứng thực bằng `gh attestation verify super-weak-powers-0.5.1.jar -R thanhkimpham312-code/powers`.
- Xem [SECURITY.md](SECURITY.md) để hiểu chi tiết các bước kiểm chứng và cách xử lý cảnh báo trình duyệt/antivirus.
- Một tệp JAR vẫn có thể bị Chrome/Windows cảnh báo do là tệp có thể thực thi chưa có uy tín tải xuống. Không tắt phần mềm bảo vệ; nếu báo tên mã độc cụ thể, đừng cài đặt cho tới khi điều tra được.
