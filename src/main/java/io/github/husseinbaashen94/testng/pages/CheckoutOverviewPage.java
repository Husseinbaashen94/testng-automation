package io.github.husseinbaashen94.testng.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutOverviewPage extends StorePage {

    private static final By FINISH = testId("finish");
    private static final By NAME = testId("inventory-item-name");
    private static final By PRICE = testId("inventory-item-price");
    private static final By SUBTOTAL = testId("subtotal-label");
    private static final By TAX = testId("tax-label");
    private static final By TOTAL = testId("total-label");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver, FINISH);
    }

    public List<String> names() {
        return texts(NAME);
    }

    public List<BigDecimal> prices() {
        return texts(PRICE).stream().map(BasePage::price).toList();
    }

    public BigDecimal subtotal() {
        return price(text(SUBTOTAL));
    }

    public BigDecimal tax() {
        return price(text(TAX));
    }

    public BigDecimal total() {
        return price(text(TOTAL));
    }

    public CheckoutCompletePage finish() {
        click(FINISH);
        return new CheckoutCompletePage(driver);
    }
}
