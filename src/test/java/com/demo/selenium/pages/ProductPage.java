package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ProductPage extends BasePage {
    private final By welcome = By.id("welcome-user");
    private final By code = By.id("product-code");
    private final By name = By.id("product-name");
    private final By price = By.id("product-price");
    private final By quantity = By.id("product-quantity");
    private final By category = By.id("product-category");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By rows = By.cssSelector("#product-table tbody tr");

    public ProductPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public ProductPage open() {
        driver.get(baseUrl + "/products");
        return this;
    }

    public String welcomeText() {
        return textOf(welcome);
    }

    public void fillForm(String c, String n, String p, String q, String cat) {
        type(code, c);
        type(name, n);
        type(price, p);
        type(quantity, q);
        type(category, cat);
    }

    public void save() {
        clickAndWaitReload(saveButton);
    }

    public void add(String c, String n, String p, String q, String cat) {
        fillForm(c, n, p, q, cat);
        save();
    }

    public void search(String keyword) {
        type(searchInput, keyword);
        clickAndWaitReload(searchButton);
    }

    public void clickEdit(int id) {
        click(By.id("btn-edit-" + id));
    }

    public void clickDelete(int id) {
        click(By.id("btn-delete-" + id));
    }

    public String codeFieldValue() {
        return wait.until(d -> d.findElement(code)).getAttribute("value");
    }

    public int rowCount() {
        return driver.findElements(rows).size();
    }

    public boolean hasProductCode(String productCode) {
        return !driver.findElements(By.cssSelector("tr[data-product-code='" + productCode + "']")).isEmpty();
    }

    public String rowText(String productCode) {
        List<WebElement> found = driver.findElements(By.cssSelector("tr[data-product-code='" + productCode + "']"));
        return found.isEmpty() ? "" : found.get(0).getText();
    }
}
