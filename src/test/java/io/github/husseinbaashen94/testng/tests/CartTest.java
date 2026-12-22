package io.github.husseinbaashen94.testng.tests;

import io.github.husseinbaashen94.testng.pages.CartPage;
import io.github.husseinbaashen94.testng.pages.ProductsPage;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CartTest extends BaseTest {

    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @Test(groups = {"smoke", "cart"}, description = "Added products appear in the cart")
    public void addProducts() {
        ProductsPage products = login().add(BACKPACK, BIKE_LIGHT);

        assertThat(products.cartCount()).isEqualTo(2);
        assertThat(products.openCart().names()).containsExactlyInAnyOrder(BACKPACK, BIKE_LIGHT);
    }

    @Test(groups = "cart", description = "A product can be removed from the products page")
    public void removeFromProducts() {
        ProductsPage products = login().add(BACKPACK, BIKE_LIGHT).remove(BACKPACK);

        assertThat(products.cartCount()).isEqualTo(1);
        assertThat(products.openCart().names()).containsExactly(BIKE_LIGHT);
    }

    @Test(groups = "cart", description = "A product can be removed from the cart page")
    public void removeFromCart() {
        CartPage cart = login().add(BACKPACK).openCart().remove(BACKPACK);

        assertThat(cart.names()).isEmpty();
        assertThat(cart.cartCount()).isZero();
    }

    @Test(groups = "cart", description = "The cart survives a page refresh")
    public void survivesRefresh() {
        ProductsPage products = login().add(BACKPACK).refresh();

        assertThat(products.cartCount()).isEqualTo(1);
        assertThat(products.openCart().names()).containsExactly(BACKPACK);
    }

    @Test(groups = "cart", description = "Continue shopping keeps the cart")
    public void continueShoppingKeepsCart() {
        ProductsPage products = login().add(BACKPACK).openCart().continueShopping();

        assertThat(products.cartCount()).isEqualTo(1);
    }
}
