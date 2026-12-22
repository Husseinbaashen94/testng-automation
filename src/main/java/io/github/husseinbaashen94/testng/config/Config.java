package io.github.husseinbaashen94.testng.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/**
 * Framework settings. Each is read from, in order: a -D system property, an environment variable,
 * the .env file, then the default. Blank values count as "not set".
 */
public final class Config {

    private static final Properties DOT_ENV = loadDotEnv(Path.of(".env"));

    public static final String BASE_URL = get("baseUrl", "BASE_URL", "https://www.saucedemo.com").replaceAll("/+$", "");
    public static final String BROWSER = get("browser", "BROWSER", "chrome");
    public static final boolean HEADLESS = Boolean.parseBoolean(get("headless", "HEADLESS", "true"));
    public static final Duration TIMEOUT = Duration.ofSeconds(Long.parseLong(get("timeoutSeconds", "TIMEOUT_SECONDS", "10")));
    public static final int RETRIES = Integer.parseInt(get("retries", "RETRIES", "0"));

    private Config() {
    }

    private static String get(String property, String envVar, String fallback) {
        String[] candidates = {System.getProperty(property), System.getenv(envVar), DOT_ENV.getProperty(envVar)};
        for (String value : candidates) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return fallback;
    }

    private static Properties loadDotEnv(Path file) {
        Properties values = new Properties();
        if (!Files.isRegularFile(file)) return values;
        try (Reader reader = Files.newBufferedReader(file)) {
            values.load(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + file.toAbsolutePath(), e);
        }
        return values;
    }
}
