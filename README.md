# LilyDialogue 1.2.0

Giao diện hội thoại NPC tiếng Việt cho LilyValley, dùng chung cho các nhiệm vụ BetonQuest. BetonQuest quản lý nhánh thoại, điều kiện và tiến độ. LilyDialogue hiển thị nội dung, phát tiếng dân làng và xử lý lựa chọn.

![Bản xem trước tạo từ texture của plugin](preview.png)

## Yêu cầu

Java 21, Leaf 1.21.11, BetonQuest 3.3.0 và ItemsAdder. FancyNpcs 2.9.2 hỗ trợ tương tác trực tiếp với NPC và cần cho A05.

# Điều khiển trong hội thoại

| Khóa | Mặc định | Tác dụng |
| --- | --- | --- |
| `camera` | true | Xoay về NPC một lần khi mở |
| `lock-camera` | false | Giữ hướng sau khi xoay, hoặc giữ hướng ban đầu nếu tắt camera |
| `lock-movement` | false | Chặn đi bộ và nhảy. Vẫn cho rơi, dịch chuyển và di chuyển trên phương tiện |
| `zoom.enabled` | false | Thu hẹp góc nhìn khi HUD mở |
| `zoom.strength` | 0.20 | Mức giảm FOV mục tiêu, từ 0.05 đến 0.40 |
| `sounds.scroll` | true | Tiếng click khi chuyển lựa chọn |
| `sounds.confirm` | true | Tiếng click khi xác nhận câu trả lời |
| `sounds.volume` / `sounds.pitch` | 0.45 / 1.15 | Âm lượng và cao độ chung của tiếng xác nhận |

Ví dụ chỉ bật khóa và zoom cho một hội thoại. Nếu đã có `speakers`, thêm mục vào cùng danh sách.

```yaml
speakers:
  lilydemo/thu_thu:
    lock-camera: true
    lock-movement: true
    zoom:
      enabled: true
      strength: 0.20
```

Shift đóng HUD và trả lại góc nhìn bình thường. Zoom dùng gói tin riêng cho client 1.21.11 và không sửa tốc độ trên server. Hiệu ứng thay đổi theo tốc độ và thiết lập FOV Effects của client. Khóa góc nhìn được hiệu chỉnh theo tick nên có thể rung nếu rê chuột. Dùng `/lilydialogue preview` thử cấu hình chung trước khi kiểm tra NPC thật.
