package io.github.husseinbaashen94.testng.tests;

import io.github.husseinbaashen94.testng.data.TestData;
import io.github.husseinbaashen94.testng.pages.LoginPage;
import io.github.husseinbaashen94.testng.pages.ProductsPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginTest extends BaseTest {

    public record RejectedLogin(String username, String password, String error) {
    }

    @DataProvider
    public Object[][] rejectedLogins() {
        return TestData.rows("rejected-logins.json", RejectedLogin.class);
    }

    @Test(groups = {"smoke", "login"}, description = "A valid user reaches the products page")
    public void validLogin() {
        login();

        assertThat(driver().getCurrentUrl()).endsWith(ProductsPage.PATH);
    }

    @Test(groups = "login", dataProvider = "rejectedLogins", description = "Bad logins explain what is wrong")
    public void rejectedLogin(RejectedLogin login) {
        LoginPage page = openLogin().loginExpectingError(login.username(), login.password());

        assertThat(page.errorMessage()).isEqualTo(login.error());
    }

    @Test(groups = "login", description = "Products cannot be opened without logging in")
    public void protectedPageNeedsLogin() {
        ProductsPage.visit(driver());

        assertThat(new LoginPage(driver()).errorMessage())
                .isEqualTo("Epic sadface: You can only access '/inventory.html' when you are logged in.");
    }

    @Test(groups = {"smoke", "login"}, description = "Logging out ends the session")
    public void logoutEndsSession() {
        login().logout();
        assertThat(driver().manage().getCookieNamed("session-username")).isNull();

        ProductsPage.visit(driver());
        assertThat(new LoginPage(driver()).errorMessage()).contains("when you are logged in");
    }
}
