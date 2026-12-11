# Nhà Có Sen (PawMew)

Nhà Có Sen là nền tảng web kết nối người nuôi chó mèo với người nhận chăm thú cưng. Mỗi khi chủ nuôi về quê, đi du lịch, công tác hay bận việc, bé vẫn có người cho ăn, dắt đi dạo, tắm rửa và để mắt tới. Sản phẩm xuất hiện trên giao diện với tên **PawMew**.

## Bài toán

Gửi thú cưng thường dựa vào người quen hoặc hội nhóm trên mạng: khó biết người nhận có đáng tin không, giá cả và trách nhiệm không rõ ràng, và khi đã gửi thì chủ nuôi không biết bé đang ra sao. Nhà Có Sen đưa cả quá trình đó lên một nơi: người chăm được xác minh, giá niêm yết trước, thanh toán qua hệ thống và có nhật ký chăm sóc để chủ nuôi theo dõi.

## Người dùng

**Chủ nuôi** tạo hồ sơ cho từng bé (loài, giống, cân nặng, tiêm phòng, bệnh lý), tìm người chăm, đặt lịch, thanh toán, theo dõi bé và đánh giá sau khi nhận lại.

**Người chăm (sitter)** là chủ nuôi hoặc người yêu động vật muốn nhận chăm. Đăng ký tài khoản bình thường, sau đó nộp hồ sơ làm sitter kèm giấy tờ xác minh. Sitter tự đặt dịch vụ, giá, loại bé nhận chăm và lịch rảnh.

**Quản trị viên** duyệt hồ sơ sitter, quản lý danh mục loài và bài viết, xử lý hoàn tiền, trả tiền cho sitter và ẩn các đánh giá vi phạm.

## Dịch vụ

Có bốn loại: **gửi bé lưu trú**, **dắt đi dạo**, **tắm và chải chuốt**, và **ghé nhà chăm bé**. Tùy dịch vụ, bé được chăm tại nhà sitter hoặc tại nhà chủ nuôi.

## Một lần đặt lịch diễn ra thế nào

1. Chủ nuôi chọn sitter, dịch vụ, bé và thời gian.
2. Sitter nhận hoặc từ chối trong thời hạn phản hồi.
3. Được nhận thì chủ nuôi thanh toán qua VNPay, lịch được xác nhận.
4. Trong lúc chăm, sitter ghi nhật ký kèm hình ảnh để chủ nuôi theo dõi.
5. Kết thúc, chủ nuôi đánh giá, sitter có thể trả lời.

Lịch có thể bị từ chối, hết hạn hoặc hủy. Hủy sớm trong thời hạn cho phép thì miễn phí, hủy trễ thì tính theo chính sách hủy muộn. Thông tin của bé được lưu lại đúng như lúc đặt, nên sửa hồ sơ sau đó không làm đổi lịch cũ. Các thay đổi quan trọng được báo bằng thông báo trong ứng dụng.

## Kiến trúc

Hệ thống chia thành các microservice, mỗi service giữ database riêng: **identity-pet** lo tài khoản, thú cưng, hồ sơ sitter và tin tức; **booking** lo lịch đặt, lịch rảnh, nhật ký chăm sóc và đánh giá; **payment** lo giao dịch và hoàn tiền; **notification** lo thông báo. Frontend gọi qua một API Gateway chung, các service tìm nhau bằng Eureka.

Công nghệ sử dụng: Java 21, Spring Boot, Spring Cloud, PostgreSQL, Redis, RabbitMQ, Next.js, React, Tailwind CSS và Docker.

## Tình trạng

Dự án đang được phát triển. Phần mô tả trên là mục tiêu của sản phẩm. Hiện đã chạy được đăng ký, đăng nhập, hồ sơ cá nhân, API đăng ký làm sitter và trang chủ (dùng dữ liệu mẫu). Đặt lịch, thanh toán, nhật ký chăm sóc và thông báo chưa hoàn thiện.
