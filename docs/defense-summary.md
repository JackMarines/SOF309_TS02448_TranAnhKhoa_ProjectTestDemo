# Bảng trình bày / bảo vệ

| Báo cáo / Trình bày | JUnit | TestNG | Selenium |
| :--- | :--- | :--- | :--- |
| **Testcase** | 45 nhóm TC (TC_JU_01–45), 87 lượt chạy, trong `testcase.md` §1 | 21 TC (TC_TN_01–21), **5 TC tag `smoke`** | 17 TC UI: Register 4, Login 5, Product CRUD+Search 8 |
| **Các class đã code** | `AuthServiceTest`, `ProductServiceTest`, `DiscountServiceTest` | `LoginServletTestNG`, `RegisterServletTestNG`, `ProductServletTestNG` + `testng.xml` | `pages/`: `BasePage`, `LoginPage`, `RegisterPage`, `ProductPage`; `tests/`: `BaseSeleniumTest`, `ReportExtension`, `RegisterSeleniumTest`, `LoginSeleniumTest`, `ProductCrudSeleniumTest` |
| **Kết quả & Report** | `mvn test -Pjunit`: 87 chạy, 85 Pass, **2 Fail** (BUG-01). Report: `target/surefire-reports/` | `mvn test -Ptestng`: 21 chạy, 20 Pass, **1 Fail** (BUG-03). `-Dgroups=smoke`: 5 chạy, 4 Pass, 1 Fail. Report: `target/surefire-reports/emailable-report.html`, `index.html` | `mvn test -Pselenium`: 17 chạy, 16 Pass, **1 Fail** (BUG-02). Report: `target/extent-report/selenium-report.html` + `screenshots/` |

## Bug DEV tìm được (không sửa theo yêu cầu đề)
1. **BUG-01** `DiscountService`: ngưỡng coupon 500.000 tính trên `subtotal`, đúng BR-DISC-03 là `afterBulk`.
2. **BUG-02** `products.jsp` gửi `productId`, `ProductServlet` đọc `id` → Sửa thành Thêm mới.
3. **BUG-03** `ProductServlet.doPost` thiếu kiểm tra đăng nhập (BR-PROD-01).

## Report đã lưu (trong repo)
- JUnit: [`reports/junit/`](reports/junit/)
- TestNG: [`reports/testng/emailable-report.html`](reports/testng/emailable-report.html), [`index.html`](reports/testng/index.html)
- Smoke: [`reports/smoke/emailable-report.html`](reports/smoke/emailable-report.html)
- Selenium: [`reports/selenium/selenium-report.html`](reports/selenium/selenium-report.html) + [`screenshots/`](reports/selenium/screenshots/)
- Test Plan: [`test-plan.md`](test-plan.md) — Minh chứng AI: [`ai-evidence.md`](ai-evidence.md)

## Lệnh chạy
```bash
mvn test -Pjunit
mvn test -Ptestng
mvn test -Ptestng -Dgroups=smoke
mvn test -Pselenium          # tự khởi động Tomcat (cổng 8089) + Chrome headless; thêm -Dheaded=true để xem trình duyệt
```
