<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Dang nhap - Mini Shop</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container mt-5" style="max-width: 440px;">
    <div class="card shadow-sm">
        <div class="card-body p-4">
            <h3 class="card-title text-center mb-4">Dang nhap Mini Shop</h3>

            <c:if test="${not empty error}">
                <div id="error-msg" class="alert alert-danger">${error}</div>
            </c:if>
            <c:if test="${not empty success}">
                <div id="success-msg" class="alert alert-success">${success}</div>
            </c:if>

            <form id="login-form" action="${pageContext.request.contextPath}/login" method="post">
                <div class="mb-3">
                    <label for="username" class="form-label">Ten dang nhap</label>
                    <input type="text" id="username" name="username" class="form-control"
                           value="${username}" placeholder="Nhap username">
                </div>
                <div class="mb-3">
                    <label for="password" class="form-label">Mat khau</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Nhap mat khau">
                </div>
                <button type="submit" id="btn-login" class="btn btn-primary w-100">Dang nhap</button>
            </form>

            <div class="text-center mt-3">
                <span>Chua co tai khoan?</span>
                <a id="link-register" href="${pageContext.request.contextPath}/register">Dang ky ngay</a>
            </div>
        </div>
    </div>
</div>
</body>
</html>
