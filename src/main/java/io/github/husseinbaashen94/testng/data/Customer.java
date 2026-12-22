package io.github.husseinbaashen94.testng.data;

public record Customer(String firstName, String lastName, String postalCode) {

    public static final Customer VALID = new Customer("Test", "Shopper", "50450");
}
