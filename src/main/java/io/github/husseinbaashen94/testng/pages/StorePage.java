package io.github.husseinbaashen94.testng.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** Any page behind the login: they all share the header with the cart and the menu. */
public abstract class StorePage extends BasePage {

    private static final By CART_LINK = testId("shopping-cart-link");
    private static final By CART_BADGE = testId("shopping-cart-badge");
    private static final By MENU = By.id("react-burger-menu-btn");
    private static final By LOGOUT = testId("logout-sidebar-link");

    protected StorePage(WebDriver driver, By readyMarker) {
        super(driver, readyMarker);
    }

    public int cartCount() {
        List<String> badge = texts(CART_BADGE);
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.getFirst());
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(MENU);
        click(LOGOUT);
        return new LoginPage(driver);
    }
}
