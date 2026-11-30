# Siêu Năng Lực Siêu Yếu — v0.6.1
Minecraft Java **1.21.11** / Fabric. Mod chơi được hoàn toàn một mình, không độ hiếm gacha, không boss mới.

## Cơ chế mới

- **16 dị năng thường có thể sưu tầm và sở hữu đồng thời.** Sử dụng Lõi Dị Năng để gacha; tất cả có xác suất như nhau. Dị năng chưa có sẽ được thêm vào bộ sưu tập mà **không thay thế** dị năng đã có.
- Gacha trùng dị năng thường đã sở hữu = **1 Mảnh Dị Năng**. Dùng mảnh qua menu để xóa vĩnh viễn 1 điều kiện của một dị năng. Không thể chế tạo Mảnh Dị Năng.
- Dị năng thường **tự kích hoạt** khi đáp ứng đúng điều kiện. Có thể dùng nhiều loại cùng lúc. Các dị năng đặc biệt **không có hồi chiêu mặc định**; người chơi phải làm điều kiện chuyển từ không thỏa sang thỏa để kích hoạt lại — có thể combo khéo léo.
- Các buff dễ spam (cúi + cầm đồng hồ, đứng Deep Dark + cúi...) có hồi chiêu 20–45 giây để tránh duy trì vô hạn.
- **8 Gen Siêu Năng** là phương án ổn định: chỉ **trang bị 1 Gen** tại một thời điểm, nhấn **G** để thi triển, không phải đáp ứng điều kiện. Gen không xóa hoặc chặn 16 dị năng thường đã sưu tầm.
- Đổi Gen bằng cách dùng vật phẩm Gen mới, mở menu **phím 1** để so sánh **hai cột** và Giữ/Thay. Nếu Giữ, trả lại vật phẩm Gen mới; nếu Thay, Gen cũ trả vào túi đồ (chỉ trang bị 1).
- Menu phím 1 giờ cho phép lật từng dị năng đã sưu tầm, xem hai/ba điều kiện và xóa điều kiện theo từng dị năng. Nút bấm ở **dải riêng phía dưới**, không đè lên văn bản.

## 16 dị năng thường

| Dị năng | Điều kiện | Kết quả | Hồi chiêu gốc |
|---|---|---|---|
| Hoán Vị Tức Thời | Cầm Ender Pearl; còn tối đa 50% máu | Đổi vị trí với quái | Không |
| Cấm Vực Trì Hoãn | Cúi và cầm Clock | Làm chậm quái, tăng tốc bản thân | 20s |
| Nghịch Trọng Lực | Rơi nhanh, cầm Feather | Quái bay lên, bản thân rơi chậm | Không |
| Mặt Gương Phản Chiếu | Đứng dưới mưa, cầm Glass Pane | Đẩy và làm yếu quái | Không |
| Bất Khả Tri | Deep Dark, đang cúi | Tàng hình và tăng tốc | 22s |
| Cộng Hưởng Tinh Thể | Đứng trên Amethyst Block, cầm Amethyst Shard | Xung kích, đào nhanh | 20s |
| Nén Không Gian | Y≤0, cầm Eye of Ender | Kéo quái, tăng Strength | 20s |
| Điểm Bão Hòa | Đói ≤6, cầm Honey Bottle | Tái sinh, tăng no | 45s |
| **Lôi Điện Tụ Kích** | Đang giông; cầm Copper Ingot; đứng trên Copper Block | Gọi sét xuống quái | Không |
| **Kết Giới Địa Thạch** | Trên Stone; cầm Shield; có ít nhất 2 quái gần | Dựng tường đá 3×2 | Không |
| **Băng Lộ** | Trên Packed Ice; cầm Snowball; có nước trong 4 block | Đóng băng nước thành Frosted Ice | Không |
| **Hỏa Trận** | Ở Nether; cầm Blaze Rod; cúi | Dựng vòng lửa phía trước | Không |
| **Bạo Phong** | Y>100; cầm Feather; chạy nước rút | Đẩy quái bằng sức gió | Không |
| **Mộc Tù** | Trên Moss Block; cầm Vine; quái gần | Tạo mạng nhện trói quái | Không |
| **Âm Vực** | Deep Dark; cầm Sculk Sensor; quái gần | Làm yếu và phát sáng quái | Không |
| **Thủy Triều Nghịch** | Ở dưới nước; cầm Nautilus Shell; Ocean/River | Nâng quái lên, tăng lướt nước | Không |

Những dị năng gây thay đổi block thực sự cần **3 điều kiện**, khó hơn buff đơn thuần. Để dùng lại kỹ thuật không hồi chiêu: rời block đặc biệt, ngừng cúi, chuyển vật phẩm khỏi tay, hay làm mất một điều kiện rồi tái lập. Không có giới hạn hồi chiêu nếu không kích hoạt khế ước tạo hạn chế riêng.

## 8 Gen Siêu Năng — lựa chọn an toàn và ổn định

| Gen | Kỹ thuật phím G | Hồi chiêu |
|---|---|---|
| Trọng Lực | Nâng quái gần, rơi chậm | 32s |
| Dừng Thời Gian | Gần như đứng yên quái trong 4 giây (không đóng băng server) | 60s |
| Dịch Chuyển | Dịch chuyển khoảng 12 block theo hướng nhìn đến nơi an toàn | 24s |
| Không Gian | Tạo sóng xung kích đẩy lùi | 25s |
| Hỏa Năng | Thiêu đốt quái, cho kháng lửa ngắn | 28s |
| Băng Năng | Làm chậm mạnh quái gần | 32s |
| Điện Năng | Gây choáng ngắn, đánh dấu và làm yếu quái | 28s |
| Tái Tạo | Hồi máu và tăng hấp thụ vừa phải | 44s |

**Gen Điều Khiển Từ Xa đã loại bỏ.** Gen Dịch Chuyển có texture mới PNG 32×32 trong suốt, đã sửa trạng thái ô tím-đen. Tất cả 8 Gen có icon và công thức riêng; sử dụng **Phôi Gen Siêu Năng** để chế tạo. Vật phẩm Gen cũ không còn trong game có thể biến mất khi mở world mới — nên sao lưu world cũ.

## 7 Khế Ước Ràng Buộc

Khế ước không yêu cầu phí bằng máu, XP, thức ăn, Ender Pearl hay nguyên liệu **khi kích hoạt**: **cái giá hoàn toàn là debuff lên người chơi hoặc sự hạn chế của dị năng**. Vẫn cần chế tạo vật phẩm khế ước. Cầm khế ước và **chuột phải**; tiêu thụ 1 khế ước, chịu debuff ngay. Kỹ thuật thường hoặc Gen đầu tiên kích hoạt thành công trong 60 giây được cường hóa. Nếu hết hạn mà chưa dùng thì mất quyền cường hóa. Không chồng khế ước.

| Khế ước | Cường hóa | Cái giá chiến thuật |
|---|---|---|
| **Bộc Phát** | Cường độ x1,85 | Slowness II trong 10 giây |
| **Trường Hiệu** | Thời lượng x2, cường độ x1,2, tầm x1,25 | Hunger II 25 giây |
| **Viễn Vực** | Tầm x2,1 và cường độ x1,15 | Blindness 7 giây |
| **Ẩn Tầm** | Cường độ x1,35; tầm x1,65 | Darkness 13 giây; thời lượng kỹ thuật x0,7 |
| **Quá Tải** | Cường độ x1,7 | Weakness II 12 giây; Glowing 15 giây; thời lượng x0,65 |
| **Phong Ấn** | Cường độ x1,5; tầm x1,3; thời lượng x1,4 | Slowness II 20 giây; hồi chiêu x1,9; kỹ thuật 0 hồi chiêu bị khóa 15 giây |
| **Gia Tốc** | Hồi chiêu x0,45, cường độ x1,2, tầm x1,25 | Weakness II 17 giây; thời lượng x0,5 |

Các phép nhân ảnh hưởng hiệu ứng tương ứng khi kỹ thuật có thông số tầm, thời gian, cường độ. Đối với chiêu không hồi chiêu, chỉ Phong Ấn mới đặt thêm 15 giây hồi chiêu, như một phần của khế ước.

## Chế tạo

Có **17 công thức**: Lõi Dị Năng, Phôi Gen, 8 Gen và 7 Khế Ước. Nằm trong `src/main/resources/data/weakpowers/recipe/`. **Mảnh Dị Năng không chế tạo được** vì chỉ lấy từ gacha trùng. Quy trình GitHub Actions tự kiểm tra toàn bộ 18 texture/model, các công thức hợp lệ và không còn file Điều Khiển Từ Xa.

## Cài đặt

Minecraft Java 1.21.11, Fabric Loader và Fabric API phù hợp. Vào [GitHub Actions](https://github.com/thanhkimpham312-code/powers/actions/workflows/build-weak-powers.yml), chọn lượt build **v0.6.1** có dấu xanh, tải `Super-Weak-Powers-0.6.1-Verified-Fabric-1.21.11`. Giải nén, lấy file `super-weak-powers-0.6.1.jar` vào thư mục `mods`, chỉ giữ **một** phiên bản Super Weak Powers trong thư mục mod. File tải có SHA256SUMS và chứng thực nguồn gốc GitHub.

**Cảnh báo:** Kỹ thuật gọi sét, dựng tường, Hỏa Trận, Mộc Tù thay đổi thế giới thật. Nên sao lưu world trước khi chơi bản cập nhật lớn. Build thành công chưa thay thế việc kiểm thử trực tiếp trong game.
