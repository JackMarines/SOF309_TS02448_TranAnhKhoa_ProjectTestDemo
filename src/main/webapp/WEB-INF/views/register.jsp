<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Dang ky - Mini Shop</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5" style="max-width: 480px;">
    <div class="card shadow-sm">
        <div class="card-body p-4">
            <h3 class="card-title text-center mb-4">Dang ky tai khoan</h3>

            <c:if test="${not empty error}">
                <div id="error-msg" class="alert alert-danger">${error}</div>
            </c:if>

            <form id="register-form" action="${pageContext.request.contextPath}/register" method="post">
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <input type="text" id="username" name="username" class="form-control"
                           value="${username}" placeholder="4-20 ky tu">
                </div>
                <div class="mb-3">
                    <label for="email" class="form-label">Email</label>
                    <input type="text" id="email" name="email" class="form-control"
                           value="${email}" placeholder="example@fpt.edu.vn">
                </div>
                <div class="mb-3">
                    <label for="password" class="form-label">Mat khau</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="6-20 ky tu, co chu hoa & so">
                </div>
                <div class="mb-3">
                    <label for="confirmPassword" class="form-label">Xac nhan mat khau</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Nhap lai mat khau">
                </div>
                <button type="submit" id="btn-register" class="btn btn-success w-100">Dang ky</button>
            </form>

            <div class="text-center mt-3">
                <span>Da co tai khoan?</span>
                <a id="link-login" href="${pageContext.request.contextPath}/login">Quay lai dang nhap</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
