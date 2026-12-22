package io.github.husseinbaashen94.testng.tests;

import io.github.husseinbaashen94.testng.config.Config;
import io.github.husseinbaashen94.testng.data.User;
import io.github.husseinbaashen94.testng.driver.DriverManager;
import io.github.husseinbaashen94.testng.pages.LoginPage;
import io.github.husseinbaashen94.testng.pages.ProductsPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Gives every test its own browser. TestNG shares one instance of a test class between threads,
 * so tests must keep pages in local variables, never in fields.
 */
public abstract class BaseTest {

    /** A suite file can set the browser with a parameter; otherwise it comes from Config. */
    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void startBrowser(@Optional("") String browser) {
        DriverManager.start(browser.isBlank() ? Config.BROWSER : browser);
    }

    @AfterMethod(alwaysRun = true)
    public void quitBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }

    protected LoginPage openLogin() {
        return LoginPage.open(driver());
    }

    protected ProductsPage login() {
        return openLogin().loginAs(User.STANDARD);
    }
}
