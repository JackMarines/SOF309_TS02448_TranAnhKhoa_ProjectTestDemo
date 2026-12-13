package com.demo.testng;

import com.demo.model.Product;
import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class ProductServletTestNG {
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private ProductService service;
    private ProductServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getSession(false)).thenReturn(session);
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        service = new ProductService();
        servlet = new ProductServlet(service);
    }

    private void login() {
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "x", "a@b.vn", "ADMIN", true));
    }

    private void productParams(String id, String code, String name, String price, String qty, String cat) {
        when(req.getParameter("id")).thenReturn(id);
        when(req.getParameter("code")).thenReturn(code);
        when(req.getParameter("name")).thenReturn(name);
        when(req.getParameter("price")).thenReturn(price);
        when(req.getParameter("quantity")).thenReturn(qty);
        when(req.getParameter("category")).thenReturn(cat);
    }

    @Test(groups = {"smoke", "regression"})
    public void getWithoutLoginRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        servlet.doGet(req, resp);
        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(any(), any());
    }

    @Test(groups = {"smoke", "regression"})
    public void getWithLoginForwardsProductList() throws Exception {
        login();
        servlet.doGet(req, resp);
        verify(req).setAttribute(eq0("products"), any());
        verify(req).getRequestDispatcher("/WEB-INF/views/products.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void getSearchFiltersByKeyword() throws Exception {
        login();
        when(req.getParameter("keyword")).thenReturn("keychron");
        servlet.doGet(req, resp);
        verify(req).setAttribute(eq0("products"), argThat0(1));
    }

    @Test(groups = {"regression"})
    public void getDeleteExistingProduct() throws Exception {
        login();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        servlet.doGet(req, resp);
        verify(req).setAttribute("success", "Xoa san pham thanh cong!");
        assertTrue(service.findById(1).isEmpty());
    }

    @Test(groups = {"regression"})
    public void getDeleteMissingProductShowsError() throws Exception {
        login();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("999");
        servlet.doGet(req, resp);
        verify(req).setAttribute("error", "Khong tim thay san pham de xoa");
    }

    @Test(groups = {"regression"})
    public void getEditSetsEditingProduct() throws Exception {
        login();
        when(req.getParameter("action")).thenReturn("edit");
        when(req.getParameter("id")).thenReturn("2");
        servlet.doGet(req, resp);
        verify(req).setAttribute(eq0("editingProduct"), any(Product.class));
    }

    @Test(groups = {"regression"})
    public void postCreateValidProduct() throws Exception {
        login();
        productParams("", "sp005", "Webcam Logitech", "1200000", "10", "Phu kien");
        servlet.doPost(req, resp);
        verify(req).setAttribute("success", "Them san pham thanh cong!");
        assertTrue(service.findById(5).isPresent());
    }

    @Test(groups = {"regression"})
    public void postUpdateExistingProduct() throws Exception {
        login();
        productParams("1", "SP001", "Ban phim moi", "999000", "3", "Phu kien");
        servlet.doPost(req, resp);
        verify(req).setAttribute("success", "Cap nhat san pham thanh cong!");
        assertEquals(service.findById(1).get().getName(), "Ban phim moi");
    }

    @Test(groups = {"regression"})
    public void postInvalidPriceNumberShowsError() throws Exception {
        login();
        productParams("", "SP005", "Webcam Logitech", "abc", "10", "Phu kien");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Gia hoac so luong phai la so hop le");
    }

    @Test(groups = {"regression"})
    public void postBusinessRuleViolationShowsError() throws Exception {
        login();
        productParams("", "SP005", "ab", "1000", "1", "Phu kien");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Ten san pham phai tu 3-100 ky tu");
    }

    /** BR-PROD-01: POST cung phai yeu cau dang nhap -> DEV chua kiem tra, test nay se Fail. */
    @Test(groups = {"smoke", "regression"})
    public void postWithoutLoginRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        productParams("", "SP005", "Webcam Logitech", "1200000", "10", "Phu kien");
        servlet.doPost(req, resp);
        verify(resp).sendRedirect("/login");
        assertTrue(service.findById(5).isEmpty(), "Khong duoc them san pham khi chua dang nhap");
    }

    // ---- helpers (tranh nham voi org.testng) ----
    private static String eq0(String s) {
        return org.mockito.ArgumentMatchers.eq(s);
    }

    private static java.util.List<Product> argThat0(int size) {
        return org.mockito.ArgumentMatchers.argThat(l -> l != null && l.size() == size);
    }
}
