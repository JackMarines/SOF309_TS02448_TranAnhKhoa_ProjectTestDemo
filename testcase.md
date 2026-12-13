# TÀI LIỆU TEST CASE (`testcase.md`)

> **Hướng dẫn cho sinh viên:** Điền đầy đủ các test case đã thiết kế (từ Y2) và cập nhật kết quả sau khi chạy code test ở Y3, Y4. Ghi rõ từng test case thuộc phần nào (**JUnit**, **TestNG**, hoặc **Selenium**).

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)
*Phạm vi: `AuthService`, `ProductService`, `DiscountService`.*

| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | *(Ví dụ)* Tính giá không giảm | `DiscountService.calculateFinalPrice` | `price=100000, qty=4, coupon=""` | `400000` | *(SV điền)* |
| TC_JU_02 | | | | | |

---

## 2. Phần TestNG — Servlet / Integration & Group Test (Tầng `Servlet`)
*Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet` (có gắn `groups = {"smoke", ...}`).*

| Mã TC | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | *(Ví dụ)* Login hợp lệ redirect `/products` | `LoginServlet.doPost` | `smoke` | `admin / Admin@123` | `sendRedirect("/products")` | *(SV điền)* |
| TC_TN_02 | | | | | | |

---

## 3. Phần Selenium — E2E UI Automation Test (Các trang `JSP`)
*Phạm vi: Đăng ký (`/register`), Đăng nhập (`/login`), CRUD Sản phẩm (`/products`).*

| Mã TC | Tên Test Case | Trang / Page Object | Các bước thực hiện | Expected Result | Trạng thái (Pass/Fail) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | *(Ví dụ)* Đăng nhập thành công trên UI | `LoginPage` | Nhập `admin`, `Admin@123`, bấm `#btn-login` | Chuyển sang `/products`, thấy `#welcome-user` | *(SV điền)* |
| TC_SE_02 | | | | | |
