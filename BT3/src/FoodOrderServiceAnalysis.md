# Báo cáo phân tích & thiết kế giải pháp: OrderFoodService

## 1. Bối cảnh bài toán
Hệ thống cần xây dựng một module gọi đồ ăn tại chỗ để khách hàng có thể đặt món mà không cần rời ghế đang chơi game. Module trung tâm là `OrderFoodService`, có nhiệm vụ điều phối nghiệp vụ đặt món và phụ thuộc vào `InventoryRepository` (kiểm tra kho) và `UserAccountRepository` (trừ tiền tài khoản). Hai repository này được tiêm vào service thông qua `ApplicationContext` theo hướng Dependency Injection.

## 2. Mục tiêu thiết kế
### Yêu cầu chính
1. Người dùng gửi yêu cầu đặt món.
2. Hệ thống kiểm tra: món còn trong kho hay không, tài khoản có đủ số dư hay không.
3. Nếu hợp lệ: trừ số lượng trong kho, trừ tiền trong tài khoản, trả kết quả thành công.
4. Nếu không hợp lệ: trả lỗi tương ứng, không thực hiện giao dịch.

### Mục tiêu kiến trúc
- Tách biệt trách nhiệm
- Loose Coupling
- Có thể thay thế repository dễ dàng
- Dễ test, dễ bảo trì

## 3. Định nghĩa Input / Output
### 3.1 Input
Dữ liệu đầu vào của `OrderFoodService`:
- `userId`: định danh người dùng
- `foodName`: tên món ăn, ví dụ: `"Mì xào bò"`
- `quantity`: số lượng món muốn đặt
- `price`: giá tiền hoặc tổng tiền cần thanh toán

### 3.2 Output
#### Trường hợp thành công
- Trạng thái: `ORDER_SUCCESS`
- Thông báo: `"Đặt món thành công"`
- Kho bị trừ số lượng tương ứng
- Tài khoản bị trừ tiền tương ứng

#### Trường hợp thất bại
- Trạng thái: `ORDER_FAILED`
- Thông báo lỗi cụ thể:
    - `"Món đã hết hàng"`
    - `"Số dư tài khoản không đủ"`

## 4. Thiết kế kiến trúc phần mềm
### 4.1 Các thành phần chính
- **`OrderFoodService`**: chịu trách nhiệm điều phối nghiệp vụ đặt món.
- **`InventoryRepository`**: kiểm tra tồn kho, cập nhật giảm số lượng món.
- **`UserAccountRepository`**: kiểm tra số dư, trừ tiền thanh toán.
- **`ApplicationContext`**: khởi tạo các đối tượng, tiêm repository vào service, quản lý dependency.

## 5. Loose Coupling và Dependency Injection
### Cách đảm bảo loose coupling
- `OrderFoodService` không khởi tạo repository trực tiếp bằng `new`
- Service chỉ phụ thuộc vào interface hoặc abstraction
- `ApplicationContext` đảm nhiệm việc tạo và inject phụ thuộc

### Lợi ích
- Dễ thay repository khi đổi nguồn dữ liệu
- Dễ tạo mock để test
- Giảm phụ thuộc chéo giữa các module
- Dễ mở rộng chức năng

## 6. Logic xử lý nghiệp vụ
1. Nhận yêu cầu đặt món từ người dùng
2. Kiểm tra tồn kho món ăn
3. Nếu kho không đủ hoặc bằng 0: dừng xử lý, trả lỗi hết hàng
4. Kiểm tra số dư tài khoản
5. Nếu số dư âm hoặc không đủ: dừng xử lý, trả lỗi thanh toán
6. Nếu cả hai điều kiện hợp lệ: trừ kho, trừ tiền, xác nhận đơn hàng thành công

## 7. Cơ chế xử lý lỗi
### 7.1 Lỗi hết hàng
- **Điều kiện:** kho trả về số lượng = 0 cho món cần đặt
- **Xử lý:** không cho đặt hàng, không trừ tiền, không tạo đơn hàng, trả thông báo `"Món đã hết hàng"`

### 7.2 Lỗi số dư không đủ
- **Điều kiện:** số dư tài khoản < 0 hoặc số dư < tổng tiền cần thanh toán
- **Xử lý:** không tiếp tục đơn hàng, không trừ kho, trả thông báo `"Số dư tài khoản không đủ"`

## 8. Lưu đồ xử lý
Bắt đầu
↓
Nhận thông tin đặt món (userId, foodName, quantity, price)
↓
Kiểm tra tồn kho món ăn
↓
Kho còn đủ hàng?
├─ Không → Trả lỗi "hết hàng" → Kết thúc
└─ Có
↓
Kiểm tra số dư tài khoản
↓
Số dư hợp lệ và đủ tiền?
├─ Không → Trả lỗi "không đủ tiền" → Kết thúc
└─ Có
↓
Trừ số lượng trong kho
↓
Trừ tiền trong tài khoản
↓
Trả kết quả thành công
↓
Kết thúc

text

## 9. Trách nhiệm từng module
- **`OrderFoodService`**: điều phối nghiệp vụ, không chứa logic truy cập dữ liệu trực tiếp, gọi repository thông qua abstraction
- **`InventoryRepository`**: tra cứu tồn kho, cập nhật số lượng món
- **`UserAccountRepository`**: kiểm tra số dư, trừ tiền tài khoản
- **`ApplicationContext`**: khởi tạo object, tiêm repository vào service, quản lý vòng đời component

## 10. Kiểm tra tình huống bẫy dữ liệu
### Case 1: Món hết hàng
- Input: `foodName = "Mì xào bò"`, `quantity = 1`, kho trả về 0
- Expected Output: `ORDER_FAILED`, thông báo `"Món đã hết hàng"`

### Case 2: Số dư tài khoản âm
- Input: `price = 50000`, số dư = -10000
- Expected Output: `ORDER_FAILED`, thông báo `"Số dư tài khoản không đủ"`

### Case 3: Số dư nhỏ hơn giá món
- Input: `price = 50000`, số dư = 30000
- Expected Output: `ORDER_FAILED`, thông báo `"Số dư tài khoản không đủ"`

## 11. Kết luận
Giải pháp `OrderFoodService` được thiết kế theo hướng:
- Tách biệt trách nhiệm
- Dependency Injection qua `ApplicationContext`
- Loose Coupling giữa service và repository
- Xử lý lỗi rõ ràng
- Đảm bảo không đặt món khi hết hàng hoặc thiếu tiền

Mô hình này phù hợp để mở rộng trong tương lai như: thêm khuyến mãi, thêm nhiều phương thức thanh toán, thêm nhiều nguồn kho, thêm logging và audit đơn hàng.