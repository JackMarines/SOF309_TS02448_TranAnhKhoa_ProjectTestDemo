# BUSINESS RULES — Mini Shop (Servlet - JSP)

Tài liệu này mô tả các quy tắc nghiệp vụ của ứng dụng **Mini Shop** (dùng làm đầu vào cho Gen AI + RAG ở Yêu cầu Y2).

---

## 1. Xác thực & Tài khoản (`AuthService` / `LoginServlet` / `RegisterServlet`)

### BR-AUTH-01: Đăng nhập (`login`)
* `username` và `password` không được rỗng/null.
* Tài khoản phải tồn tại trong danh sách người dùng (`users.csv`).
* Tài khoản phải ở trạng thái hoạt động (`active == true`). Tài khoản bị khóa (`lockeduser`) không được đăng nhập.
* Mật khẩu phải khớp chính xác (phân biệt hoa/thường).
* Đăng nhập thành công: lưu `currentUser` vào `HttpSession` và chuyển hướng sang `/products`.

### BR-AUTH-02: Đăng ký (`register`)
* `username`: từ **4 đến 20 ký tự**, chỉ gồm chữ cái, số và dấu gạch dưới `_`. Không được trùng với tài khoản đã có (không phân biệt hoa/thường).
* `email`: đúng định dạng email hợp lệ và không được trùng với email đã đăng ký.
* `password`: từ **6 đến 20 ký tự**, bắt buộc có **ít nhất 1 chữ hoa** và **ít nhất 1 chữ số**.
* `confirmPassword`: phải khớp với `password`.
* Đăng ký thành công: tạo user mới với `role = USER`, `active = true`, chuyển hướng sang `/login?registered=true`.

---

## 2. Quản lý Sản phẩm (`ProductService` / `ProductServlet`)

### BR-PROD-01: Phân quyền truy cập
* Mọi thao tác trên `/products` (`GET`, `POST`) yêu cầu người dùng đã đăng nhập (`session.getAttribute("currentUser") != null`). Nếu chưa đăng nhập, chuyển hướng về `/login`.

### BR-PROD-02: Ràng buộc dữ liệu Sản phẩm (Thêm mới & Cập nhật)
* `code` (Mã sản phẩm): không được rỗng; không được trùng với sản phẩm khác (khi cập nhật thì cho phép giữ nguyên mã của chính mình). Hệ thống tự chuẩn hóa viết hoa.
* `name` (Tên sản phẩm): độ dài từ **3 đến 100 ký tự**.
* `price` (Đơn giá): phải **lớn hơn 0** và **<= 1.000.000.000** (1 tỷ).
* `quantity` (Số lượng tồn): từ **0 đến 10.000**.
* `category` (Danh mục): không được rỗng.

### BR-PROD-03: Tìm kiếm & Xóa
* Tìm kiếm (`search(keyword)`): tìm theo `code`, `name`, hoặc `category` (không phân biệt hoa/thường). Nếu `keyword` rỗng trả về toàn bộ danh sách.
* Xóa (`delete(id)`): trả về `true` nếu tìm thấy và xóa thành công; `false` nếu ID không tồn tại.

---

## 3. Tính tiền & Giảm giá (`DiscountService.calculateFinalPrice`)

### BR-DISC-01: Đầu vào
* `unitPrice` phải **> 0**.
* `quantity` phải **> 0**.

### BR-DISC-02: Giảm giá theo số lượng (Bulk Discount)
* `quantity` từ **1 đến 4**: không giảm (`0%`).
* `quantity` từ **5 đến 9**: giảm **5%** trên tổng tiền hàng (`subtotal`).
* `quantity` từ **10 trở lên**: giảm **10%** trên tổng tiền hàng (`subtotal`).

### BR-DISC-03: Áp mã giảm giá (Coupon) — tính trên số tiền sau khi đã giảm theo số lượng (`afterBulk`)
* Không nhập mã (`null` hoặc rỗng): không giảm thêm.
* Mã `SALE10`: nếu `afterBulk >= 500.000` thì giảm thêm **10%**, nhưng **tối đa 100.000đ**. Nếu `afterBulk < 500.000` thì không được giảm thêm.
* Mã `VIP50K`: nếu `afterBulk >= 500.000` thì giảm thẳng **50.000đ**. Nếu `afterBulk < 500.000` thì không được giảm thêm.
* Mã khác: ném `IllegalArgumentException("Ma giam gia khong hop le: ...")`.
