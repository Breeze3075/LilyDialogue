# LilyDialogue 1.0.0

Giao diện hội thoại NPC tiếng Việt cho LilyValley. BetonQuest quản lý nhánh thoại, điều kiện và tiến độ A05. LilyDialogue hiển thị nội dung, phát tiếng dân làng và xử lý lựa chọn.

![Bản xem trước tạo từ texture của plugin](preview.png)

## Cài trên server

Dùng Java 21, Leaf 1.21.11, BetonQuest 3.3.0, FancyNpcs 2.9.2, ItemsAdder và bộ A05 hiện có.

1. Tải [bản cài cloud](dist/LilyDialogue_100_Cloud.zip). Dừng server và sao lưu `plugins/BetonQuest/QuestPackages/lilya05/package.yml`.
2. Chép gộp thư mục `plugins` của bản cài vào server. Nếu đã sửa hội thoại trên cloud, đối chiếu với [bản local trước khi tích hợp](before.yml) trước khi ghi đè.
3. Khởi động lại và chạy `/iazip`. Vào lại game và chấp nhận pack mới.
4. Kiểm tra `/lilydialogue status`. OP có thể chạy `/lilydialogue preview` để xem bốn lựa chọn của Bren.

Cuộn chuột để chọn. Chuột phải hiện hết chữ, chuyển trang hoặc xác nhận. Shift thoát. Dùng `/lilydialogue chat` nếu pack hiển thị lỗi và `/lilydialogue hud` để bật lại.

## Phát triển

- [Hướng dẫn build](BUILD.txt) dùng JDK 21 và các thư viện tự cung cấp. Chạy `Build.java` theo hướng dẫn để tạo lại font, texture và ảnh xem trước. Chép `configs/config.yml` vào thư mục `configs` cùng cấp với `resourcepack` trong namespace `lilydialogue`.
- [Cấu hình plugin](config.yml) chỉnh camera, tốc độ chữ và giọng NPC. [Gói A05](package.yml) tích hợp 8 NPC.
- [Hướng dẫn kiểm thử và hoàn tác](Huong_dan.txt) đi kèm bản cài.

Đã kiểm tra khởi động trên Leaf và nạp hội thoại. Cần xác nhận vị trí HUD, thao tác chuột và tương thích MythicHUD trong game. Trạng thái tải pack thành công không xác nhận riêng bộ chữ LilyDialogue.
