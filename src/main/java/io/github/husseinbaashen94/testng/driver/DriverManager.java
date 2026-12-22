package io.github.husseinbaashen94.testng.driver;

import org.openqa.selenium.WebDriver;

/** Holds one browser per thread, so tests can run in parallel without sharing state. */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start(String browser) {
        if (DRIVER.get() != null) throw new IllegalStateException("A browser is already running on this thread");
        DRIVER.set(DriverFactory.create(browser));
    }

    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) throw new IllegalStateException("No browser on this thread: does the test extend BaseTest?");
        return driver;
    }

    public static boolean isRunning() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) return;
        try {
            driver.quit();
        } finally {
            DRIVER.remove();
        }
    }
}
