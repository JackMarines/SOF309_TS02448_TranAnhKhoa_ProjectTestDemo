package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import com.demo.service.AuthService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private LoginServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getSession(true)).thenReturn(session);
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        servlet = new LoginServlet(new AuthService());
    }

    @Test(groups = {"smoke", "regression"})
    public void loginValidRedirectsToProducts() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");
        servlet.doPost(req, resp);
        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(resp).sendRedirect("/products");
    }

    @Test(groups = {"regression"})
    public void loginWrongPasswordForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("sai");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Mat khau khong chinh xac");
        verify(req).setAttribute("username", "admin");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"})
    public void loginLockedUserForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("lockeduser");
        when(req.getParameter("password")).thenReturn("Lock@123");
        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Tai khoan da bi khoa");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void loginEmptyFieldsForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("");
        when(req.getParameter("password")).thenReturn("");
        servlet.doPost(req, resp);
        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"})
    public void getWithRegisteredFlagShowsSuccessMessage() throws Exception {
        when(req.getParameter("registered")).thenReturn("true");
        servlet.doGet(req, resp);
        verify(req).setAttribute(eq("success"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
