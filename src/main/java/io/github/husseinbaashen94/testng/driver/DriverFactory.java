package io.github.husseinbaashen94.testng.driver;

import io.github.husseinbaashen94.testng.config.Config;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Locale;
import java.util.Map;

/** Starts browsers. Selenium Manager finds or downloads the matching driver. */
final class DriverFactory {

    private DriverFactory() {
    }

    static WebDriver create(String browser) {
        WebDriver driver = switch (browser.toLowerCase(Locale.ROOT)) {
            case "chrome" -> new ChromeDriver(configure(new ChromeOptions()));
            case "edge" -> new EdgeDriver(configure(new EdgeOptions()));
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (Config.HEADLESS) options.addArguments("-headless");
                yield new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Use chrome, firefox or edge.");
        };
        try {
            driver.manage().window().setSize(new Dimension(1280, 900));
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }

    private static <T extends ChromiumOptions<T>> T configure(T options) {
        if (Config.HEADLESS) options.addArguments("--headless=new");
        // Needed on CI runners and in containers.
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        // The demo password is in breach lists; without these, Chrome covers the page with a warning.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }
}
