# Test Plan — Mini Shop (SOF309)

## 1. Mục tiêu
Kiểm thử tự động ứng dụng Mini Shop (Servlet-JSP) theo `BUSINESS_RULES.md`: xác thực, phân quyền, quản lý sản phẩm, tính tiền và giảm giá. Chỉ viết test và tài liệu, không sửa `src/main/`.

## 2. Phạm vi
| Trong phạm vi | Ngoài phạm vi |
| :--- | :--- |
| `AuthService`, `ProductService`, `DiscountService` | `AppServer` (chỉ dùng để chạy app) |
| `LoginServlet`, `RegisterServlet`, `ProductServlet` | `LogoutServlet` |
| Trang `/register`, `/login`, `/products` | Hiệu năng, bảo mật nâng cao, trình duyệt khác Chrome |

## 3. Chiến lược theo tầng
| Tầng | Công cụ | Cách làm | Dữ liệu / điều kiện |
| :--- | :--- | :--- | :--- |
| Unit (Service) | JUnit 5 | Phân vùng tương đương, giá trị biên, negative; `@ParameterizedTest` | `DataStore.reset()` trước mỗi test |
| Servlet | TestNG + Mockito | Mock request/response/session/dispatcher, kiểm tra redirect/forward/attribute; group `smoke`, `regression` | Mock mới cho mỗi test |
| UI E2E | Selenium + Page Object Model | 3 luồng Register, Login, CRUD + Search; screenshot mỗi TC | Tomcat nhúng cổng 8089, Chrome headless |

## 4. Kỹ thuật thiết kế test case
- **Phân vùng tương đương:** hợp lệ / không hợp lệ cho từng trường.
- **Giá trị biên:** username 3/4/20/21; password 5/6/20/21; tên SP 2/3/100/101; giá 0/1/1e9/1e9+1; SL -1/0/10000/10001; giảm theo SL 4/5/9/10; ngưỡng coupon 499.999/500.000.
- **Negative:** đầu vào rỗng/null, trùng dữ liệu, sai định dạng, chưa đăng nhập, tài khoản khóa.
- Expected result lấy từ `BUSINESS_RULES.md`, không suy từ code → test phát hiện được sai lệch của DEV.

## 5. Tiêu chí hoàn thành
- Đủ số lượng tối thiểu: JUnit ≥ 12, TestNG ≥ 8 (≥ 3 `smoke`), Selenium ≥ 8.
- Mọi TC có kết quả Pass/Fail thực tế trong `testcase.md`.
- Report đã lưu tại `docs/reports/` (Surefire, TestNG HTML, Extent + screenshot).
- Mọi Fail đều truy được về bug DEV cụ thể (BUG-01..03).

## 6. Rủi ro
| Rủi ro | Xử lý |
| :--- | :--- |
| DataStore dùng chung (singleton) giữa các test | `reset()` trước mỗi test; Tomcat dùng chung classloader với test |
| Selenium flaky do trang tải lại | `clickAndWaitReload` chờ trang mới trước khi đọc kết quả |
| Cổng 8080 bị chiếm | Selenium dùng cổng 8089 (`-Dapp.port=...` để đổi) |

## 7. Lệnh chạy
```bash
mvn test -Pjunit
mvn test -Ptestng
mvn test -Ptestng -Dgroups=smoke
mvn test -Pselenium
```
Kết quả từng TC: [`testcase.md`](../testcase.md). Tổng hợp bảo vệ: [`defense-summary.md`](defense-summary.md).
