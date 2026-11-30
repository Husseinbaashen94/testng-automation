package io.github.husseinbaashen94.testng.pages;

import io.github.husseinbaashen94.testng.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class ProductsPage extends StorePage {

    public static final String PATH = "/inventory.html";

    private static final By LIST = testId("inventory-list");
    private static final By NAME = testId("inventory-item-name");
    private static final By PRICE = testId("inventory-item-price");
    private static final By SORT = testId("product-sort-container");

    public ProductsPage(WebDriver driver) {
        super(driver, LIST);
    }

    /** Opens the URL without logging in, so it doesn't promise that the products page appears. */
    public static void visit(WebDriver driver) {
        driver.get(Config.BASE_URL + PATH);
    }

    public List<String> names() {
        return texts(NAME);
    }

    public List<BigDecimal> prices() {
        return texts(PRICE).stream().map(BasePage::price).toList();
    }

    public ProductsPage sortBy(String option) {
        new Select(visible(SORT)).selectByVisibleText(option);
        return this;
    }

    public ProductsPage add(String... products) {
        for (String product : products) {
            click(testId("add-to-cart-" + slug(product)));
            visible(testId("remove-" + slug(product)));
        }
        return this;
    }

    public ProductsPage remove(String product) {
        click(testId("remove-" + slug(product)));
        visible(testId("add-to-cart-" + slug(product)));
        return this;
    }

    public ProductsPage refresh() {
        driver.navigate().refresh();
        return new ProductsPage(driver);
    }

    /** "Sauce Labs Backpack" becomes "sauce-labs-backpack", as in the app's button ids. */
    private static String slug(String product) {
        return product.toLowerCase(Locale.ROOT).replace(' ', '-');
    }
}
