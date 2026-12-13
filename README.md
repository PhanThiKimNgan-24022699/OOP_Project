# OOP_Projcet
## Biểu đồ lớp

![Tổng quan](docs/p1_tong_quan.png)

Chi tiết từng phần:
- [Lớp nền, nhân vật, bom](docs/p2_nhan_vat.png)
- [Ô bản đồ và vật phẩm](docs/p3_o_vat_pham.png)
- [Bản đồ, Factory, Abstract Factory](docs/p4_ban_do.png)
- [Âm thanh, bảng xếp hạng, giao diện](docs/p5_giao_dien.png)

Bản PDF đầy đủ: [docs/class_diagram.pdf](docs/class_diagram.pdf)


Chia vai trò:
- Người A: Bản đồ và thế giới game (Vân Anh)
+ GameObj, Map, vòng lặp game
+ Đọc bản đồ từ file, 3 màn chơi
+ StaticObj, Wall, Brick, Portal
+ Item và 3 loại vật phẩm
+ Giao diện: menu, thắng/thua, điểm

- Người B: Nhân vật và chiến đấu (Ngân)
+ PlayerObj, Player, điều khiển bàn phím
+ Di chuyển, va chạm của nhân vật
+ Bomb, Flame
+ Enemy, Bot, Balloom, Oneal
+ Máu, chết, tính điểm khi giết quái

Kế hoạch từng tuần
- Tuần 1:
+ Người A: Viết GameObj, Map, vòng lặp game (đẩy lên sớm nhất, để B dùng). Đọc level1.txt, vẽ tường/gạch bằng ô màu. Dùng Factory để tạo đối tượng khi đọc file
+ Người B: Direction, PlayerObj, Player. Đọc phím mũi tên, nhân vật di chuyển 4 hướng
+ Kết quả cuối tuần: Mở game thấy bản đồ, nhân vật chạy được

- Tuần 2:
+ Người A: Hàm kiểm tra ô có đi qua được không (isPassable), cho B dùng. Thêm Portal. Soạn đủ 3 file bản đồ
+ Người B: Nhân vật không đi xuyên tường, gạch. Đặt bom, bom nổ sau 2 giây, lửa lan 4 hướng, bị tường chặn, mỗi hướng phá 1 gạch
+ Kết quả cuối tuần: Đặt bom phá gạch được

- Tuần 3:
+ Người A: Gạch vỡ thì hiện vật phẩm. 3 vật phẩm có tác dụng (tốc độ, tầm lửa, số bom). Thay ô màu bằng hình ảnh
+ Người B: Enemy, Bot, Balloom đi ngẫu nhiên. Lửa giết quái và người, mất máu
+ Kết quả cuối tuần: Có quái, nhặt được vật phẩm

- Tuần 4:
+ Người A: Hết quái thì mở cổng, vào cổng qua màn, đủ 3 màn. Menu, màn hình thắng/thua, hiển thị máu, điểm
+ Người B: Oneal đuổi theo người chơi. Quái chạm người thì mất máu. Giết quái được cộng điểm
+ Kết quả cuối tuần: Xong toàn bộ phần bắt buộc

- Tuần 5:
+ Người A: Lưu và đọc điểm cao nhất ra file. Âm thanh
+ Người B: Bom nổ lan truyền (lửa chạm bom khác thì nổ luôn). Tìm đường BFS cho Oneal
+ Kết quả cuối tuần: Có phần nâng cao

- Tuần 6:
+ Người A: Viết test case cho phần mình. Sửa lỗi
+ Người B: Viết test case cho phần mình. Sửa lỗi
+ Kết quả cuối tuần: Cập nhật biểu đồ lớp khớp code, tập trình bày


