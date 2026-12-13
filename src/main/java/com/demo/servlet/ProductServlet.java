package com.demo.servlet;

import com.demo.model.Product;
import com.demo.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    private final ProductService productService;

    public ProductServlet() {
        this(new ProductService());
    }

    public ProductServlet(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            handleDelete(req);
        } else if ("edit".equals(action)) {
            handleEditForm(req);
        }

        String keyword = req.getParameter("keyword");
        List<Product> products = productService.search(keyword);
        req.setAttribute("products", products);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idParam = req.getParameter("id");
        String code = req.getParameter("code");
        String name = req.getParameter("name");
        String priceParam = req.getParameter("price");
        String quantityParam = req.getParameter("quantity");
        String category = req.getParameter("category");

        try {
            double price = Double.parseDouble(priceParam);
            int quantity = Integer.parseInt(quantityParam);

            if (idParam == null || idParam.trim().isEmpty()) {
                productService.create(code, name, price, quantity, category);
                req.setAttribute("success", "Them san pham thanh cong!");
            } else {
                int id = Integer.parseInt(idParam.trim());
                productService.update(id, code, name, price, quantity, category);
                req.setAttribute("success", "Cap nhat san pham thanh cong!");
            }
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Gia hoac so luong phai la so hop le");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("products", productService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(req, resp);
    }

    private void handleDelete(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            if (productService.delete(id)) {
                req.setAttribute("success", "Xoa san pham thanh cong!");
            } else {
                req.setAttribute("error", "Khong tim thay san pham de xoa");
            }
        } catch (NumberFormatException e) {
            req.setAttribute("error", "ID san pham khong hop le");
        }
    }

    private void handleEditForm(HttpServletRequest req) {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            productService.findById(id).ifPresent(p -> req.setAttribute("editingProduct", p));
        } catch (NumberFormatException e) {
            req.setAttribute("error", "ID san pham khong hop le");
        }
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }
}
