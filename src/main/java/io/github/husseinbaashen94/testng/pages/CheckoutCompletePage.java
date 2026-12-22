package io.github.husseinbaashen94.testng.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends StorePage {

    private static final By HEADER = testId("complete-header");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver, HEADER);
    }

    public String confirmation() {
        return text(HEADER);
    }
}
