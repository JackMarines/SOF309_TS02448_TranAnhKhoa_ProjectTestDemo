package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl;

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Click roi cho trang reload (phan tu cu bi detach) de tranh doc ket qua cua trang truoc. */
    protected void clickAndWaitReload(By locator) {
        WebElement old = wait.until(ExpectedConditions.elementToBeClickable(locator));
        old.click();
        wait.until(d -> {
            try {
                old.isEnabled();
                return false;
            } catch (WebDriverException e) {
                return true;
            }
        });
    }

    protected String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText().trim();
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public String errorMessage() {
        return textOf(By.id("error-msg"));
    }

    public String successMessage() {
        return textOf(By.id("success-msg"));
    }

    public boolean hasErrorMessage() {
        return isPresent(By.id("error-msg"));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    protected WebElement find(By locator) {
        try {
            return driver.findElement(locator);
        } catch (NoSuchElementException e) {
            return null;
        }
    }
}
