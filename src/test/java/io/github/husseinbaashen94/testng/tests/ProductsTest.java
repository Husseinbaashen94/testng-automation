package io.github.husseinbaashen94.testng.tests;

import io.github.husseinbaashen94.testng.pages.ProductsPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductsTest extends BaseTest {

    @DataProvider
    public Object[][] nameSorts() {
        return new Object[][] {
                {"Name (A to Z)", true},
                {"Name (Z to A)", false},
        };
    }

    @DataProvider
    public Object[][] priceSorts() {
        return new Object[][] {
                {"Price (low to high)", true},
                {"Price (high to low)", false},
        };
    }

    @Test(groups = {"smoke", "products"}, description = "Every product is listed with a price")
    public void listsAllProducts() {
        ProductsPage products = login();

        assertThat(products.names()).hasSize(6).doesNotHaveDuplicates();
        assertThat(products.prices()).hasSize(6).allMatch(price -> price.signum() > 0);
    }

    @Test(groups = "products", dataProvider = "nameSorts", description = "Products sort by name")
    public void sortsByName(String option, boolean ascending) {
        ProductsPage products = login();
        List<String> before = products.names();

        assertThat(products.sortBy(option).names())
                .containsExactlyInAnyOrderElementsOf(before)
                .isSortedAccordingTo(ascending ? Comparator.naturalOrder() : Comparator.reverseOrder());
    }

    @Test(groups = "products", dataProvider = "priceSorts", description = "Products sort by price")
    public void sortsByPrice(String option, boolean ascending) {
        ProductsPage products = login();
        List<BigDecimal> before = products.prices();

        assertThat(products.sortBy(option).prices())
                .containsExactlyInAnyOrderElementsOf(before)
                .isSortedAccordingTo(ascending ? Comparator.naturalOrder() : Comparator.reverseOrder());
    }
}
