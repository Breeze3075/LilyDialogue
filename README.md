# LilyDialogue 1.0.0

Giao diện hội thoại NPC tiếng Việt cho LilyValley. BetonQuest quản lý nhánh thoại, điều kiện và tiến độ A05. LilyDialogue hiển thị nội dung, phát tiếng dân làng và xử lý lựa chọn.

![Bản xem trước tạo từ texture của plugin](preview.png)

## Cài trên server

Dùng Java 21, Leaf 1.21.11, BetonQuest, FancyNpcs, ItemsAdder.

## Phát triển

- [Hướng dẫn build](BUILD.txt) dùng JDK 21 và các thư viện tự cung cấp. Chạy `Build.java` theo hướng dẫn để tạo lại font, texture và ảnh xem trước. Chép `configs/config.yml` vào thư mục `configs` cùng cấp với `resourcepack` trong namespace `lilydialogue`.
- [Cấu hình plugin](config.yml) chỉnh camera, tốc độ chữ và giọng NPC. [Gói A05](package.yml) tích hợp 8 NPC.
- [Hướng dẫn kiểm thử và hoàn tác](Huong_dan.txt) đi kèm bản cài.

Đã kiểm tra khởi động trên Leaf và nạp hội thoại. Cần xác nhận vị trí HUD, thao tác chuột và tương thích MythicHUD trong game. Trạng thái tải pack thành công không xác nhận riêng bộ chữ LilyDialogue.
