package io.github.husseinbaashen94.testng.pages;

import io.github.husseinbaashen94.testng.data.Customer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutInfoPage extends StorePage {

    private static final By FIRST_NAME = testId("firstName");
    private static final By LAST_NAME = testId("lastName");
    private static final By POSTAL_CODE = testId("postalCode");
    private static final By CONTINUE = testId("continue");
    private static final By ERROR = testId("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver, CONTINUE);
    }

    public CheckoutOverviewPage continueAs(Customer customer) {
        submit(customer);
        return new CheckoutOverviewPage(driver);
    }

    /** For details that should be rejected: stays on this page. */
    public CheckoutInfoPage continueExpectingError(Customer customer) {
        submit(customer);
        visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return visible(ERROR).getText();
    }

    private void submit(Customer customer) {
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        type(POSTAL_CODE, customer.postalCode());
        click(CONTINUE);
    }
}
