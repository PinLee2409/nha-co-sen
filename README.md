# Nhà Có Sen (PawMew)

Nhà Có Sen là nền tảng web kết nối người nuôi chó mèo với người nhận chăm thú cưng. Mỗi khi chủ nuôi về quê, đi du lịch, công tác hay bận việc, bé vẫn có người cho ăn, dắt đi dạo, tắm rửa và để mắt tới. Sản phẩm xuất hiện trên giao diện với tên **PawMew**.

## Bài toán

Gửi thú cưng thường dựa vào người quen hoặc hội nhóm trên mạng: khó biết người nhận có đáng tin không, giá cả và trách nhiệm không rõ ràng, và khi đã gửi thì chủ nuôi không biết bé đang ra sao. Nhà Có Sen đưa cả quá trình đó lên một nơi: người chăm được xét duyệt, giá niêm yết trước, thanh toán qua hệ thống và có nhật ký chăm sóc để chủ nuôi theo dõi.

## Người dùng

**Chủ nuôi** tạo hồ sơ cho từng bé (loài, giống, cân nặng, tiêm phòng, bệnh lý), tìm người chăm, đặt lịch, thanh toán, theo dõi bé và đánh giá sau khi nhận lại.

**Người chăm (sitter)** đăng ký tài khoản bình thường, sau đó nộp hồ sơ làm người chăm kèm giấy tờ để duyệt. Người chăm tự đặt dịch vụ, giá và loại bé nhận chăm.

**Quản trị viên** duyệt hồ sơ người chăm, theo dõi và gỡ các đơn bị kẹt, ghi nhận hoàn tiền và trả tiền công, ẩn các đánh giá vi phạm.

## Dịch vụ

Có bốn loại: **gửi bé lưu trú**, **dắt đi dạo**, **tắm và chải chuốt**, và **ghé nhà chăm bé**. Tùy dịch vụ, bé được chăm tại nhà người chăm hoặc tại nhà chủ nuôi.

## Một lần đặt lịch diễn ra thế nào

1. Chủ nuôi chọn người chăm, dịch vụ, bé và thời gian.
2. Người chăm nhận hoặc từ chối trong 24 giờ. Lịch trùng bị chặn.
3. Được nhận thì hai bên thấy số điện thoại của nhau (gọi hoặc nhắn Zalo), chủ nuôi thanh toán qua VNPay để xác nhận lịch.
4. Người chăm bấm bắt đầu, rồi ghi nhật ký trong lúc chăm. Chủ nuôi đọc ngay trong đơn.
5. Trả bé xong thì người chăm bấm hoàn thành (quên bấm thì đơn tự đóng sau 24 giờ), tiền công được ghi cho người chăm.
6. Chủ nuôi chấm sao và nhận xét, người chăm trả lời một lần.

Lịch có thể bị từ chối, hết hạn hoặc hủy. Hủy trước giờ hẹn ít nhất 24 giờ thì được hoàn đủ; khách hủy sát giờ thì người chăm và nền tảng giữ lại một phần; người chăm hay quản trị viên hủy thì khách được hoàn đủ. Thông tin của bé được lưu đúng như lúc đặt, nên sửa hồ sơ sau đó không làm đổi lịch cũ. Các thay đổi quan trọng của đơn được báo trong ứng dụng và qua email.

## Đã làm được

- Đăng ký, đăng nhập, hồ sơ cá nhân và hồ sơ thú cưng.
- Nộp và duyệt hồ sơ người chăm, khai dịch vụ và giá, trang tìm người chăm.
- Đặt lịch, nhận hoặc từ chối, chặn trùng lịch, bắt đầu và hoàn thành đơn.
- Thanh toán VNPay (môi trường thử), hủy đơn và hoàn tiền theo chính sách.
- Nhật ký chăm sóc dạng khung chat một chiều (chỉ chữ).
- Đánh giá sao, trả lời đánh giá, điểm trung bình trên hồ sơ.
- Thông báo trong ứng dụng và email.
- Trang quản trị: tổng quan, đơn đặt lịch, người chăm, đánh giá, hoàn tiền, tiền công.

## Chưa làm

- Ảnh trong nhật ký chăm sóc (chưa có nơi lưu ảnh tải lên).
- Lịch rảnh của người chăm, bài viết và tin tức, quản lý danh mục loài trên giao diện.
- Chuyển tiền tự động: hoàn tiền và tiền công do quản trị viên chuyển khoản rồi ghi nhận.

## Kiến trúc

Hệ thống chia thành các microservice, mỗi service giữ database riêng. Frontend gọi qua một API Gateway chung, các service tìm nhau bằng Eureka và gửi sự kiện cho nhau qua RabbitMQ.

| Thành phần | Cổng | Lo việc gì |
| --- | --- | --- |
| `frontend` | 3000 | Giao diện web |
| `pawmew/api-gateway` | 8080 | Cổng vào chung |
| `pawmew/identity-pet-service` | 8081 | Tài khoản, thú cưng, hồ sơ người chăm |
| `pawmew/booking-service` | 8082 | Đơn đặt lịch, nhật ký chăm sóc, đánh giá |
| `pawmew/payment-service` | 8083 | Thanh toán, hoàn tiền, tiền công |
| `pawmew/notification-service` | 8084 | Thông báo trong ứng dụng và email |
| `pawmew/discovery-server` | 8761 | Eureka |

Công nghệ: Java 21, Spring Boot, Spring Cloud, PostgreSQL, Redis, RabbitMQ, Next.js, React, Tailwind CSS và Docker.

## Chạy trên máy

Cần có JDK 21, Node.js và Docker.

**1. Bật PostgreSQL, Redis và RabbitMQ** (lần đầu sẽ tự tạo các database):

```bash
docker compose -f docker-compose.infra.yml up -d
```

**2. Tạo file `pawmew/.env`** (đã được gitignore, đừng commit):

```properties
# Chuỗi bí mật tự đặt, các service dùng để gọi nhau
pawmew.internal.api-key=
# VNPay sandbox, để thử thanh toán
pawmew.vnpay.tmn-code=
pawmew.vnpay.hash-secret=
# Brevo, để gửi email
pawmew.brevo.api-key=
pawmew.mail.sender-email=
```

**3. Chạy backend** từ thư mục `pawmew`, mỗi service một cửa sổ (hoặc chạy trong IDE). Bật `discovery-server` trước, rồi `identity-pet-service`, sau đó các service còn lại. Ví dụ:

```bash
./mvnw -pl discovery-server spring-boot:run
```

**4. Chạy frontend:**

```bash
cd frontend
npm install
npm run dev
```

Mở http://localhost:3000. Trang quản trị ở http://localhost:3000/admin. Chưa có màn tạo quản trị viên: đăng ký một tài khoản thường rồi đổi cột `role` thành `ADMIN` trong bảng `users` của `pawmew_identity_db`.

Khóa ký token được tạo mới mỗi lần `identity-pet-service` khởi động, nên khởi động lại là phải đăng nhập lại.
