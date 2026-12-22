package io.github.husseinbaashen94.testng.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.Locale;

public class CartPage extends StorePage {

    private static final By CHECKOUT = testId("checkout");
    private static final By CONTINUE_SHOPPING = testId("continue-shopping");
    private static final By NAME = testId("inventory-item-name");

    public CartPage(WebDriver driver) {
        super(driver, CHECKOUT);
    }

    public List<String> names() {
        return texts(NAME);
    }

    public CartPage remove(String product) {
        By button = testId("remove-" + product.toLowerCase(Locale.ROOT).replace(' ', '-'));
        click(button);
        wait.until(d -> d.findElements(button).isEmpty());
        return this;
    }

    public ProductsPage continueShopping() {
        click(CONTINUE_SHOPPING);
        return new ProductsPage(driver);
    }

    public CheckoutInfoPage checkout() {
        click(CHECKOUT);
        return new CheckoutInfoPage(driver);
    }
}
