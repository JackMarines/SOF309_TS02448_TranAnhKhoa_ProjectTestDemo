package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    private final By username = By.id("username");
    private final By email = By.id("email");
    private final By password = By.id("password");
    private final By confirmPassword = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        return this;
    }

    public void register(String user, String mail, String pass, String confirm) {
        type(username, user);
        type(email, mail);
        type(password, pass);
        type(confirmPassword, confirm);
        clickAndWaitReload(registerButton);
    }
}
