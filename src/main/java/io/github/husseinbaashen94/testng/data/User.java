package io.github.husseinbaashen94.testng.data;

/** Accounts published on the Sauce Demo login page: demo values, not secrets. */
public record User(String username, String password) {

    public static final User STANDARD = new User("standard_user", "secret_sauce");
}
