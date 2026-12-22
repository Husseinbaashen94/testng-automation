package io.github.husseinbaashen94.testng.pages;

import io.github.husseinbaashen94.testng.config.Config;
import io.github.husseinbaashen94.testng.data.User;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = testId("username");
    private static final By PASSWORD = testId("password");
    private static final By LOGIN = testId("login-button");
    private static final By ERROR = testId("error");

    public LoginPage(WebDriver driver) {
        super(driver, LOGIN);
    }

    public static LoginPage open(WebDriver driver) {
        driver.get(Config.BASE_URL);
        return new LoginPage(driver);
    }

    public ProductsPage loginAs(User user) {
        submit(user.username(), user.password());
        return new ProductsPage(driver);
    }

    /** For logins that should be rejected: stays on this page. */
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return visible(ERROR).getText();
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN);
    }
}
