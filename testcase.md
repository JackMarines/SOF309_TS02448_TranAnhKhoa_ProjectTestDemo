# TÀI LIỆU TEST CASE (`testcase.md`)

> Kỹ thuật thiết kế: **phân vùng tương đương**, **phân tích giá trị biên**, **negative test**, bám sát `BUSINESS_RULES.md` (BR-AUTH, BR-PROD, BR-DISC).
> Kết quả ghi theo lần chạy thực tế: `mvn test -Pjunit`, `mvn test -Ptestng`, `mvn test -Pselenium`.
> **Tổng: 87 lượt chạy JUnit (45 nhóm TC) + 21 TestNG + 17 Selenium.** Không sửa code DEV (`src/main/`); Fail được ghi nhận trung thực là **bug của DEV**.

## Tổng kết kết quả

| Bộ test | Số TC (method) | Lượt chạy | Pass | Fail |
| :--- | :---: | :---: | :---: | :---: |
| JUnit 5 | 45 nhóm | 87 | 85 | 2 |
| TestNG (smoke = 5) | 21 | 21 | 20 | 1 |
| Selenium | 17 | 17 | 16 | 1 |

### Bug DEV phát hiện (nguyên nhân các TC Fail)
| Bug | Mô tả | TC Fail |
| :--- | :--- | :--- |
| BUG-01 | `DiscountService` so ngưỡng coupon 500.000 với `subtotal` thay vì `afterBulk` (trái BR-DISC-03). `100000×5 + SALE10` → code trả 427.500, đúng phải 475.000 (không giảm). `VIP50K` → code 425.000, đúng 475.000. | TC_JU_12, TC_JU_13 |
| BUG-02 | `products.jsp` hidden input `name="productId"` nhưng `ProductServlet.doPost` đọc `"id"` → sửa sản phẩm bị hiểu là thêm mới → báo "Ma san pham da ton tai: SP001". | TC_SE_16 |
| BUG-03 | `ProductServlet.doPost` không kiểm tra đăng nhập (trái BR-PROD-01), chưa login vẫn thêm được sản phẩm. | TC_TN_21 |

---

## 1. Phần JUnit 5 — Unit Test (Tầng `Service`)
*Phạm vi: `AuthService`, `ProductService`, `DiscountService`. Code: `src/test/java/com/demo/junit/`.*

### 1.1 `DiscountServiceTest` (BR-DISC)
| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Giảm theo số lượng (6 bộ biên: qty 1,4,5,9,10,20) | `DiscountService.calculateFinalPrice` | `price=100000`, qty=`1/4/5/9/10/20`, coupon="" | `100000 / 400000 / 475000 / 855000 / 900000 / 1800000` | Pass |
| TC_JU_02 | Coupon null không giảm thêm | `calculateFinalPrice` | `100000, 4, null` | `400000` | Pass |
| TC_JU_03 | Đầu vào không hợp lệ (price 0, -1; qty 0, -5) | `calculateFinalPrice` | `(0,1) (-1,1) (100000,0) (100000,-5)` | `IllegalArgumentException` | Pass |
| TC_JU_04 | SALE10 áp dụng (afterBulk 600.000) | `calculateFinalPrice` | `200000, 3, SALE10` | `540000` | Pass |
| TC_JU_05 | SALE10 giảm tối đa 100.000 | `calculateFinalPrice` | `2000000, 1, SALE10` | `1900000` | Pass |
| TC_JU_06 | SALE10 biên afterBulk = 500.000 | `calculateFinalPrice` | `500000, 1, SALE10` | `450000` | Pass |
| TC_JU_07 | SALE10 dưới ngưỡng không giảm | `calculateFinalPrice` | `100000, 4, SALE10` | `400000` | Pass |
| TC_JU_08 | VIP50K áp dụng (600.000) | `calculateFinalPrice` | `600000, 1, VIP50K` | `550000` | Pass |
| TC_JU_09 | VIP50K biên = 500.000 | `calculateFinalPrice` | `500000, 1, VIP50K` | `450000` | Pass |
| TC_JU_10 | VIP50K dưới ngưỡng 499.999 | `calculateFinalPrice` | `499999, 1, VIP50K` | `499999` | Pass |
| TC_JU_11 | Mã giảm giá không hợp lệ | `calculateFinalPrice` | `100000, 1, ABC` | `IllegalArgumentException("Ma giam gia khong hop le: ABC")` | Pass |
| TC_JU_12 | **Ngưỡng coupon tính theo afterBulk** (SALE10) | `calculateFinalPrice` | `100000, 5, SALE10` (subtotal 500k, afterBulk 475k) | `475000` (không giảm) | **Fail** (BUG-01, thực tế 427500) |
| TC_JU_13 | **Ngưỡng coupon tính theo afterBulk** (VIP50K) | `calculateFinalPrice` | `100000, 5, VIP50K` | `475000` (không giảm) | **Fail** (BUG-01, thực tế 425000) |

### 1.2 `AuthServiceTest` (BR-AUTH)
| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_14 | Login hợp lệ | `AuthService.login` | `admin / Admin@123` | Trả User role `ADMIN` | Pass |
| TC_JU_15 | Login sai mật khẩu | `login` | `admin / wrong` | `IllegalArgumentException` | Pass |
| TC_JU_16 | Mật khẩu phân biệt hoa/thường | `login` | `admin / admin@123` | `IllegalArgumentException` | Pass |
| TC_JU_17 | Tài khoản không tồn tại | `login` | `nobody / Abc12345` | `IllegalArgumentException` | Pass |
| TC_JU_18 | Tài khoản bị khóa | `login` | `lockeduser / Lock@123` | `IllegalStateException` | Pass |
| TC_JU_19 | Username null / "" / "   " | `login` | username rỗng | `IllegalArgumentException` | Pass |
| TC_JU_20 | Password null / "" | `login` | password rỗng | `IllegalArgumentException` | Pass |
| TC_JU_21 | Đăng ký hợp lệ | `AuthService.register` | `newuser, new@fpt.edu.vn, Abc123, Abc123` | role `USER`, active, id > 0 | Pass |
| TC_JU_22 | Biên username (3/4/20/21 ký tự, `_`, `-`, khoảng trắng) | `register` | `abc, abcd, 20×a, 21×a, ab_12, ab-12, "ab 12"` | Hợp lệ: 4, 20, `ab_12`; còn lại ném `IllegalArgumentException` | Pass |
| TC_JU_23 | Username trùng không phân biệt hoa/thường | `register` | `ADMIN` | `IllegalArgumentException` | Pass |
| TC_JU_24 | Email sai định dạng (6 bộ) | `register` | `abc, abc@, abc@fpt, @fpt.edu.vn, "a b@fpt.edu.vn", ""` | `IllegalArgumentException` | Pass |
| TC_JU_25 | Email trùng không phân biệt hoa/thường | `register` | `ADMIN@minishop.vn` | `IllegalArgumentException` | Pass |
| TC_JU_26 | Biên password (5/6/20/21, thiếu hoa, thiếu số) | `register`, `isValidPassword` | `Abc12, Abc123, 20 ký tự, 21 ký tự, abc123, Abcdef` | Hợp lệ: 6 và 20 ký tự; còn lại không hợp lệ | Pass |
| TC_JU_27 | Xác nhận mật khẩu không khớp | `register` | `Abc123 / Abc124` | `IllegalArgumentException` | Pass |
| TC_JU_28 | Password null | `isValidPassword` | `null` | `false` | Pass |
| TC_JU_29 | Đăng ký xong login được | `register` + `login` | `newuser / Abc123` | Trả đúng user | Pass |

### 1.3 `ProductServiceTest` (BR-PROD)
| Mã TC | Tên Test Case | Class / Method đích | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_30 | Lấy toàn bộ sản phẩm | `ProductService.findAll` | — | 4 sản phẩm | Pass |
| TC_JU_31 | Tìm theo code/name/category, không phân biệt hoa/thường | `search` | `sp001, keychron, PHU KIEN, man hinh, xyz_khong_co, SP` | `1, 1, 2, 1, 0, 4` kết quả | Pass |
| TC_JU_32 | Keyword rỗng / khoảng trắng | `search` | `"", "   "` | Toàn bộ 4 sản phẩm | Pass |
| TC_JU_33 | Keyword null | `search` | `null` | Toàn bộ 4 sản phẩm | Pass |
| TC_JU_34 | Thêm hợp lệ, code tự viết hoa | `create` | `sp005, Webcam Logitech, 1200000, 10, Phu kien` | Code `SP005`, tổng 5 | Pass |
| TC_JU_35 | Thêm trùng mã (khác hoa/thường) | `create` | `sp001 ...` | `IllegalArgumentException` | Pass |
| TC_JU_36 | Mã rỗng / khoảng trắng / null | `create` | `"", "  ", null` | `IllegalArgumentException` | Pass |
| TC_JU_37 | Biên độ dài tên | `create` | name 2/3/100/101 ký tự | 3 và 100 hợp lệ; 2 và 101 lỗi | Pass |
| TC_JU_38 | Biên giá | `create` | `-1, 0, 1, 1e9, 1e9+1` | `1` và `1e9` hợp lệ; còn lại lỗi | Pass |
| TC_JU_39 | Biên số lượng | `create` | `-1, 0, 10000, 10001` | `0` và `10000` hợp lệ; còn lại lỗi | Pass |
| TC_JU_40 | Danh mục rỗng | `create` | `"  "` | `IllegalArgumentException` | Pass |
| TC_JU_41 | Cập nhật giữ nguyên mã của chính mình | `update` | `id=1, SP001, ...` | Cập nhật thành công | Pass |
| TC_JU_42 | Cập nhật trùng mã sản phẩm khác | `update` | `id=1, SP002` | `IllegalArgumentException` | Pass |
| TC_JU_43 | Cập nhật ID không tồn tại | `update` | `id=999` | `IllegalArgumentException` | Pass |
| TC_JU_44 | Xóa ID tồn tại | `delete` | `id=1` | `true`, còn 3 sản phẩm | Pass |
| TC_JU_45 | Xóa ID không tồn tại | `delete` | `id=999` | `false` | Pass |

---

## 2. Phần TestNG — Servlet / Group Test (Tầng `Servlet`)
*Phạm vi: `LoginServlet`, `RegisterServlet`, `ProductServlet` (mock `HttpServletRequest/Response/HttpSession/RequestDispatcher` bằng Mockito). Code: `src/test/java/com/demo/testng/`.*
*Chạy tất cả: `mvn test -Ptestng` — chỉ smoke: `mvn test -Ptestng -Dgroups=smoke`.*

| Mã TC | Tên Test Case | Class / Method đích | Group | Input | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_TN_01 | Login hợp lệ redirect `/products` | `LoginServlet.doPost` | `smoke`, `regression` | `admin / Admin@123` | Lưu `currentUser` vào session, `sendRedirect("/products")` | Pass |
| TC_TN_02 | Login sai mật khẩu | `LoginServlet.doPost` | `regression` | `admin / sai` | `error="Mat khau khong chinh xac"`, forward `login.jsp`, không redirect | Pass |
| TC_TN_03 | Login tài khoản khóa | `LoginServlet.doPost` | `regression` | `lockeduser / Lock@123` | `error="Tai khoan da bi khoa"`, forward | Pass |
| TC_TN_04 | Login để trống | `LoginServlet.doPost` | `regression` | `"" / ""` | Có `error`, forward | Pass |
| TC_TN_05 | GET login có `registered=true` | `LoginServlet.doGet` | `regression` | `registered=true` | Có `success`, forward `login.jsp` | Pass |
| TC_TN_06 | Đăng ký hợp lệ redirect login | `RegisterServlet.doPost` | `smoke`, `regression` | `newuser, new@fpt.edu.vn, Abc123, Abc123` | `sendRedirect("/login?registered=true")` | Pass |
| TC_TN_07 | Đăng ký username trùng | `RegisterServlet.doPost` | `regression` | `admin` | `error="Username da ton tai"`, giữ lại `username`, forward | Pass |
| TC_TN_08 | Đăng ký xác nhận mật khẩu sai | `RegisterServlet.doPost` | `regression` | `Abc123 / Abc999` | `error="Xac nhan mat khau khong khop"` | Pass |
| TC_TN_09 | Đăng ký email sai định dạng | `RegisterServlet.doPost` | `regression` | `khong-phai-email` | `error="Email khong dung dinh dang"`, giữ lại `email` | Pass |
| TC_TN_10 | GET register forward | `RegisterServlet.doGet` | `regression` | — | Forward `register.jsp` | Pass |
| TC_TN_11 | GET `/products` chưa đăng nhập | `ProductServlet.doGet` | `smoke`, `regression` | session null | `sendRedirect("/login")`, không forward | Pass |
| TC_TN_12 | GET `/products` đã đăng nhập | `ProductServlet.doGet` | `smoke`, `regression` | session có `currentUser` | Set `products`, forward `products.jsp` | Pass |
| TC_TN_13 | Tìm kiếm theo keyword | `ProductServlet.doGet` | `regression` | `keyword=keychron` | `products` có 1 phần tử | Pass |
| TC_TN_14 | Xóa sản phẩm tồn tại | `ProductServlet.doGet` | `regression` | `action=delete&id=1` | `success="Xoa san pham thanh cong!"`, SP bị xóa | Pass |
| TC_TN_15 | Xóa sản phẩm không tồn tại | `ProductServlet.doGet` | `regression` | `action=delete&id=999` | `error="Khong tim thay san pham de xoa"` | Pass |
| TC_TN_16 | Mở form sửa | `ProductServlet.doGet` | `regression` | `action=edit&id=2` | Set `editingProduct` | Pass |
| TC_TN_17 | Thêm sản phẩm hợp lệ | `ProductServlet.doPost` | `regression` | `id="", sp005, Webcam Logitech, 1200000, 10` | `success="Them san pham thanh cong!"` | Pass |
| TC_TN_18 | Cập nhật sản phẩm | `ProductServlet.doPost` | `regression` | `id=1, SP001, Ban phim moi, ...` | `success="Cap nhat san pham thanh cong!"` | Pass |
| TC_TN_19 | Giá không phải số | `ProductServlet.doPost` | `regression` | `price=abc` | `error="Gia hoac so luong phai la so hop le"` | Pass |
| TC_TN_20 | Vi phạm nghiệp vụ (tên 2 ký tự) | `ProductServlet.doPost` | `regression` | `name=ab` | `error="Ten san pham phai tu 3-100 ky tu"` | Pass |
| TC_TN_21 | **POST `/products` chưa đăng nhập phải bị chặn** (BR-PROD-01) | `ProductServlet.doPost` | `smoke`, `regression` | session null, dữ liệu hợp lệ | `sendRedirect("/login")`, không thêm sản phẩm | **Fail** (BUG-03) |

---

## 3. Phần Selenium — E2E UI Automation Test (Page Object Model)
*Phạm vi: Đăng ký (`/register`), Đăng nhập (`/login`), CRUD + Tìm kiếm sản phẩm (`/products`). Page Object: `pages/{Base,Login,Register,Product}Page`. Test: `tests/*SeleniumTest`. Chạy `mvn test -Pselenium` (test tự khởi động Tomcat cổng 8089 + Chrome headless).*

| Mã TC | Tên Test Case | Trang / Page Object | Các bước thực hiện | Expected Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký thành công | `RegisterPage` | Nhập `newuser01 / new01@fpt.edu.vn / Abc123 / Abc123`, bấm `#btn-register` | Chuyển `/login?registered=true`, thấy `#success-msg` | Pass |
| TC_SE_02 | Đăng ký username đã tồn tại | `RegisterPage` | Nhập `admin ...`, bấm đăng ký | `#error-msg` = "Username da ton tai" | Pass |
| TC_SE_03 | Đăng ký xác nhận mật khẩu sai | `RegisterPage` | `Abc123` / `Abc999` | `#error-msg` = "Xac nhan mat khau khong khop" | Pass |
| TC_SE_04 | Đăng ký username 3 ký tự | `RegisterPage` | `abc` | `#error-msg` chứa "Username phai tu 4-20 ky tu" | Pass |
| TC_SE_05 | Đăng nhập thành công | `LoginPage` | `admin / Admin@123`, bấm `#btn-login` | URL `/products`, `#welcome-user` = "Xin chao, admin" | Pass |
| TC_SE_06 | Đăng nhập sai mật khẩu | `LoginPage` | `admin / SaiMatKhau1` | `#error-msg` = "Mat khau khong chinh xac" | Pass |
| TC_SE_07 | Đăng nhập tài khoản bị khóa | `LoginPage` | `lockeduser / Lock@123` | `#error-msg` = "Tai khoan da bi khoa" | Pass |
| TC_SE_08 | Đăng nhập để trống | `LoginPage` | Không nhập, bấm đăng nhập | `#error-msg` chứa "khong duoc de trong" | Pass |
| TC_SE_09 | Vào `/products` khi chưa đăng nhập | `ProductPage` | Mở `/products` | Bị chuyển về `/login` | Pass |
| TC_SE_10 | Thêm sản phẩm hợp lệ | `ProductPage` | Điền `SP005 ...`, bấm `#btn-save` | `#success-msg`, bảng có 5 dòng, thấy `SP005` | Pass |
| TC_SE_11 | Thêm sản phẩm tên 2 ký tự | `ProductPage` | `name=ab` | `#error-msg` = "Ten san pham phai tu 3-100 ky tu", không thêm | Pass |
| TC_SE_12 | Thêm sản phẩm trùng mã | `ProductPage` | `SP001` | `#error-msg` chứa "Ma san pham da ton tai", vẫn 4 dòng | Pass |
| TC_SE_13 | Tìm kiếm theo từ khóa | `ProductPage` | `keychron`, bấm `#btn-search` | 1 dòng (`SP001`) | Pass |
| TC_SE_14 | Tìm kiếm không có kết quả | `ProductPage` | `khong_ton_tai_xyz` | 0 dòng | Pass |
| TC_SE_15 | Bấm Sửa → form điền sẵn | `ProductPage` | Bấm `#btn-edit-1` | `#product-code` = `SP001` | Pass |
| TC_SE_16 | **Cập nhật sản phẩm** | `ProductPage` | Bấm sửa SP001, đổi tên/giá/SL, bấm lưu | `#success-msg` "Cap nhat san pham thanh cong!", tên mới hiển thị, vẫn 4 dòng | **Fail** (BUG-02: báo "Ma san pham da ton tai: SP001") |
| TC_SE_17 | Xóa sản phẩm | `ProductPage` | Bấm `#btn-delete-4` | `#success-msg` "Xoa san pham thanh cong!", còn 3 dòng | Pass |

> Ảnh chụp màn hình từng TC: `target/extent-report/screenshots/`. Báo cáo Extent: `target/extent-report/selenium-report.html`.
