package io.github.husseinbaashen94.testng.pages;

import io.github.husseinbaashen94.testng.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.util.List;

/** Shared, explicitly waited interactions. Constructing a page waits until that page is showing. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, By readyMarker) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.TIMEOUT);
        this.wait.ignoring(StaleElementReferenceException.class);
        visible(readyMarker);
    }

    protected static By testId(String id) {
        return By.cssSelector("[data-test='" + id + "']");
    }

    protected static BigDecimal price(String text) {
        return new BigDecimal(text.replaceAll("[^0-9.]", ""));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected String text(By locator) {
        return wait.until(d -> d.findElement(locator).getText());
    }

    /** Text of every match, possibly none. Re-reads if the page re-renders part-way through. */
    protected List<String> texts(By locator) {
        return wait.until(d -> d.findElements(locator).stream().map(WebElement::getText).toList());
    }
}
