<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quan ly san pham - Mini Shop</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand">Mini Shop - Quan ly san pham</span>
    <div class="d-flex align-items-center gap-3">
        <span id="welcome-user" class="text-light">Xin chao, ${sessionScope.currentUser.username}</span>
        <a id="btn-logout" href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Dang xuat</a>
    </div>
</nav>

<div class="container my-4">
    <c:if test="${not empty error}">
        <div id="error-msg" class="alert alert-danger">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert alert-success">${success}</div>
    </c:if>

    <div class="row g-4">
        <!-- Form Them / Sua san pham -->
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-header fw-bold">
                    <c:choose>
                        <c:when test="${not empty editingProduct}">Cap nhat san pham</c:when>
                        <c:otherwise>Them san pham moi</c:otherwise>
                    </c:choose>
                </div>
                <div class="card-body">
                    <form id="product-form" action="${pageContext.request.contextPath}/products" method="post">
                        <input type="hidden" id="product-id" name="productId" value="${editingProduct.id}">

                        <div class="mb-2">
                            <label for="product-code" class="form-label">Ma san pham</label>
                            <input type="text" id="product-code" name="code" class="form-control"
                                   value="${editingProduct.code}" placeholder="VD: SP005">
                        </div>
                        <div class="mb-2">
                            <label for="product-name" class="form-label">Ten san pham</label>
                            <input type="text" id="product-name" name="name" class="form-control"
                                   value="${editingProduct.name}" placeholder="Ten tu 3-100 ky tu">
                        </div>
                        <div class="mb-2">
                            <label for="product-price" class="form-label">Gia (VND)</label>
                            <input type="number" step="1000" id="product-price" name="price" class="form-control"
                                   value="${editingProduct.price}" placeholder="> 0">
                        </div>
                        <div class="mb-2">
                            <label for="product-quantity" class="form-label">So luong</label>
                            <input type="number" id="product-quantity" name="quantity" class="form-control"
                                   value="${editingProduct.quantity}" placeholder=">= 0">
                        </div>
                        <div class="mb-3">
                            <label for="product-category" class="form-label">Danh muc</label>
                            <input type="text" id="product-category" name="category" class="form-control"
                                   value="${editingProduct.category}" placeholder="VD: Phu kien">
                        </div>
                        <div class="d-flex gap-2">
                            <button type="submit" id="btn-save" class="btn btn-primary flex-grow-1">Luu san pham</button>
                            <a id="btn-reset" href="${pageContext.request.contextPath}/products" class="btn btn-secondary">Lam moi</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- Danh sach & Tim kiem -->
        <div class="col-md-8">
            <div class="card shadow-sm">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <span class="fw-bold">Danh sach san pham</span>
                    <form id="search-form" action="${pageContext.request.contextPath}/products" method="get" class="d-flex gap-2">
                        <input type="text" id="search-input" name="keyword" class="form-control form-control-sm"
                               value="${keyword}" placeholder="Tim theo ma, ten, danh muc...">
                        <button type="submit" id="btn-search" class="btn btn-outline-primary btn-sm">Tim</button>
                    </form>
                </div>
                <div class="card-body p-0">
                    <table id="product-table" class="table table-striped table-hover mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>ID</th>
                            <th>Ma</th>
                            <th>Ten san pham</th>
                            <th>Gia</th>
                            <th>SL</th>
                            <th>Danh muc</th>
                            <th>Thao tac</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${products}">
                            <tr data-product-code="${p.code}">
                                <td>${p.id}</td>
                                <td>${p.code}</td>
                                <td>${p.name}</td>
                                <td><fmt:formatNumber value="${p.price}" type="number" maxFractionDigits="0"/></td>
                                <td>${p.quantity}</td>
                                <td>${p.category}</td>
                                <td>
                                    <a id="btn-edit-${p.id}"
                                       href="${pageContext.request.contextPath}/products?action=edit&id=${p.id}"
                                       class="btn btn-warning btn-sm btn-edit">Sua</a>
                                    <a id="btn-delete-${p.id}"
                                       href="${pageContext.request.contextPath}/products?action=delete&id=${p.id}"
                                       class="btn btn-danger btn-sm btn-delete">Xoa</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
