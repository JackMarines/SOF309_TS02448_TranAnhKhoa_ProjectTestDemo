package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.id("btn-login");
    private final By registerLink = By.id("link-register");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        return this;
    }

    public void login(String user, String pass) {
        type(username, user);
        type(password, pass);
        clickAndWaitReload(loginButton);
    }

    public void goToRegister() {
        click(registerLink);
    }
}
