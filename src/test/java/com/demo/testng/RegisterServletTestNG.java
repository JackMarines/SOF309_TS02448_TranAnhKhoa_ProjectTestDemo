package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;
    private RegisterServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        servlet = new RegisterServlet(new AuthService());
    }

    private void params(String u, String e, String p, String c) {
        when(req.getParameter("username")).thenReturn(u);
        when(req.getParameter("email")).thenReturn(e);
        when(req.getParameter("password")).thenReturn(p);
        when(req.getParameter("confirmPassword")).thenReturn(c);
    }

    @Test(groups = {"smoke", "regression"})
    public void registerValidRedirectsToLogin() throws Exception {
        params("newuser", "new@fpt.edu.vn", "Abc123", "Abc123");
        servlet.doPost(req, resp);
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"})
    public void registerDuplicateUsernameForwardsWithError() throws Exception {
        params("admin", "x@fpt.edu.vn", "Abc123", "Abc123");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Username da ton tai");
        verify(req).setAttribute("username", "admin");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"})
    public void registerPasswordMismatchForwardsWithError() throws Exception {
        params("newuser", "new@fpt.edu.vn", "Abc123", "Abc999");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Xac nhan mat khau khong khop");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void registerInvalidEmailKeepsFormValues() throws Exception {
        params("newuser", "khong-phai-email", "Abc123", "Abc123");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Email khong dung dinh dang");
        verify(req).setAttribute("email", "khong-phai-email");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void getForwardsToRegisterPage() throws Exception {
        servlet.doGet(req, resp);
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
