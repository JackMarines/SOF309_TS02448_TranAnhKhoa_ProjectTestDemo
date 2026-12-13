# Minh chứng sử dụng AI (Prompt + bản AI sinh + bản chỉnh sửa)

Công cụ: Claude Code (Gen AI). Ngữ cảnh RAG: nạp `BUSINESS_RULES.md`, `README.md` và toàn bộ source `src/main/` làm context trước khi sinh test.

## 1. Thiết kế Test Case (Gen AI + RAG)
**Prompt (tóm tắt ý):** "Đọc project và file đề, thiết kế test case theo `BUSINESS_RULES.md` (phân vùng tương đương, giá trị biên, negative) cho JUnit (Service), TestNG (Servlet, group smoke), Selenium (Register/Login/CRUD). Tối thiểu 28 TC."

**Bản AI sinh:** danh sách TC cho 3 tầng, dùng giá trị biên username 3/4/20/21, password 5/6/20/21, tên 2/3/100/101, giá 0/1/1e9/1e9+1, số lượng -1/0/10000/10001, bulk 4/5/9/10, coupon 499.999/500.000.

**Bản chỉnh sửa:**
- Expected result lấy từ `BUSINESS_RULES.md`, không lấy theo hành vi code hiện tại → lộ bug `DiscountService` (ngưỡng coupon tính theo `subtotal` thay vì `afterBulk`).
- Thêm TC `100000×5 + SALE10/VIP50K` (subtotal 500k nhưng afterBulk 475k) để bắt đúng bug đó.
- Gộp các TC cùng phân vùng vào `@ParameterizedTest` để gọn.

## 2. Viết Page Object & Test Script
**Prompt (tóm tắt ý):** "Viết Selenium POM (`BasePage`, `LoginPage`, `RegisterPage`, `ProductPage`), test tự khởi động Tomcat, chụp screenshot và xuất Extent Report."

**Bản AI sinh (lần 1):** page object click rồi đọc kết quả ngay; `@BeforeMethod` TestNG không có `alwaysRun`.

**Bản chỉnh sửa (code cuối):**
- Thêm `BasePage.clickAndWaitReload()` chờ phần tử cũ bị detach (trang reload) trước khi đọc kết quả.
- `ctx.setDelegate(true)` để Tomcat dùng chung `DataStore` singleton với test → có thể `reset()` dữ liệu trước mỗi test.
- `ReportExtension` (`AfterTestExecutionCallback`) chụp screenshot cả Pass lẫn Fail, ghi Extent Report.

## 3. Xử lý lỗi & Debug (stack trace đưa cho AI)
| Lỗi | Log | AI hỗ trợ | Cách xử lý |
| :--- | :--- | :--- | :--- |
| `mvn test -Ptestng -Dgroups=smoke` → 5/5 Fail | `NullPointerException` ở `req` trong test | Chỉ ra `@BeforeMethod` không thuộc group `smoke` nên bị bỏ qua khi lọc group | Thêm `@BeforeMethod(alwaysRun = true)` → smoke chạy 5 test, 1 Fail đúng bug |
| `searchNoResult` expected `<0>` but was `<4>` | `AssertionFailedError` | Race condition: đếm dòng trước khi trang tải lại | Thêm `clickAndWaitReload` |
| `searchNoResult` | `unhandled inspector error: Node with given id does not belong to the document` | Phần tử cũ bị detach khi chờ `stalenessOf` | Tự viết điều kiện chờ bắt `WebDriverException` |
| `updateProduct` timeout chờ `#success-msg` | `TimeoutException` | Phân tích HTML: hidden input `name="productId"` nhưng servlet đọc `"id"` | **Không sửa DEV**; giữ Fail, ghi BUG-02; đổi assertion để báo đúng nguyên nhân |

## 4. Tối ưu & Review code
AI đề xuất → quyết định của sinh viên:
| Đề xuất | Quyết định |
| :--- | :--- |
| Sửa `DiscountService` dùng `afterBulk` | Không sửa (đề cấm sửa `src/main`); ghi BUG-01 |
| Sửa `name="productId"` → `name="id"` trong `products.jsp` | Không sửa; ghi BUG-02 |
| Thêm kiểm tra đăng nhập cho `ProductServlet.doPost` | Không sửa; ghi BUG-03 |
| Xóa sản phẩm bằng GET (`?action=delete`) nên đổi sang POST (CSRF) | Ghi nhận khuyến nghị, không phải Fail theo BR |
| Dùng `@ParameterizedTest` thay lặp test | Áp dụng |

## 5. Viết GitHub Actions workflow (Y5)
**Prompt (tóm tắt ý):** "Viết GitHub Actions: tự chạy test khi push/pull request, hỗ trợ chạy group smoke, upload report lên Artifacts."

**File YAML:** [`.github/workflows/test.yml`](../.github/workflows/test.yml)

**Giải thích của AI:**
| Phần | Ý nghĩa |
| :--- | :--- |
| `on: push, pull_request, workflow_dispatch` | Tự chạy khi push/PR; chạy tay được và chọn `group` = `all`/`smoke` |
| `setup-java` Temurin 17 + `cache: maven` | Khớp `maven.compiler.target=17`, cache `~/.m2` cho nhanh |
| JUnit → TestNG smoke → TestNG đầy đủ → Selenium | Mỗi bước dùng đúng profile pom (`-Pjunit`, `-Ptestng -Dgroups=smoke`, `-Pselenium`) |
| Sau mỗi bước copy `target/surefire-reports` | Mỗi lần chạy ghi đè thư mục này nên phải copy ngay vào `reports/<tên>/` |
| `upload-artifact` với `if: always()` | Upload report kể cả khi test Fail (artifact `mini-shop-test-reports`) |
| Chrome | `ubuntu-latest` có sẵn Chrome, Selenium Manager tự tải chromedriver |

Quyết định của mình: dùng `continue-on-error: true` ở các bước test vì có 3 bug DEV đã biết (không được sửa). Nhờ đó vẫn thu thập và upload report khi có test Fail. Hệ quả: job hiển thị xanh dù có test Fail, kết quả thật xem trong report/artifact. Workflow chưa được chạy trên GitHub tại thời điểm viết.
