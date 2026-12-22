package io.github.husseinbaashen94.testng.tests;

import io.github.husseinbaashen94.testng.data.Customer;
import io.github.husseinbaashen94.testng.data.TestData;
import io.github.husseinbaashen94.testng.pages.CheckoutCompletePage;
import io.github.husseinbaashen94.testng.pages.CheckoutInfoPage;
import io.github.husseinbaashen94.testng.pages.CheckoutOverviewPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutTest extends BaseTest {

    private static final String[] PRODUCTS = {"Sauce Labs Backpack", "Sauce Labs Bolt T-Shirt"};

    public record RejectedCustomer(Customer customer, String error) {
    }

    @DataProvider
    public Object[][] rejectedCustomers() {
        return TestData.rows("rejected-customers.json", RejectedCustomer.class);
    }

    @Test(groups = {"smoke", "checkout"}, description = "An order can be placed end to end")
    public void placeOrder() {
        CheckoutOverviewPage overview = startCheckout().continueAs(Customer.VALID);
        assertThat(overview.names()).containsExactlyInAnyOrder(PRODUCTS);

        CheckoutCompletePage complete = overview.finish();
        assertThat(complete.confirmation()).isEqualTo("Thank you for your order!");
        assertThat(complete.cartCount()).isZero();
    }

    @Test(groups = "checkout", description = "Subtotal, tax and total add up")
    public void totalsAddUp() {
        CheckoutOverviewPage overview = startCheckout().continueAs(Customer.VALID);
        BigDecimal sum = overview.prices().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(overview.prices()).hasSize(PRODUCTS.length);
        assertThat(overview.tax()).isPositive();
        assertThat(overview.subtotal()).isEqualByComparingTo(sum);
        assertThat(overview.total()).isEqualByComparingTo(overview.subtotal().add(overview.tax()));
    }

    @Test(groups = "checkout", dataProvider = "rejectedCustomers", description = "Customer details are required")
    public void customerDetailsRequired(RejectedCustomer rejected) {
        CheckoutInfoPage page = startCheckout().continueExpectingError(rejected.customer());

        assertThat(page.errorMessage()).isEqualTo(rejected.error());
    }

    private CheckoutInfoPage startCheckout() {
        return login().add(PRODUCTS).openCart().checkout();
    }
}
