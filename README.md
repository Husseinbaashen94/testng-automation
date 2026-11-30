# TestNG Automation

UI automation framework for [Sauce Demo](https://www.saucedemo.com), built with **Java 21, TestNG 7 and Selenium 4**. Tests run in parallel, one browser per test.

## Run the tests

You need JDK 21+, Maven 3.9+ and Chrome. Selenium Manager gets the browser driver.

```bash
mvn test                                  # regression: everything
mvn test -Dsuite=smoke                    # critical path only
mvn test -Dsuite=cross-browser            # smoke tests on Chrome and Firefox
mvn test -Dtest=CartTest                  # one class
mvn test -Dtest=CartTest#addProducts      # one test
mvn test -Dheadless=false                 # watch the browser
```

The report is `target/extent-report/index.html`. Failures include the error, a screenshot and the URL. The page loads its styling from a CDN, so view it online.

## Settings

Pass a `-D` flag, set an environment variable, or copy `.env.example` to `.env`. They are read in that order.

| Flag | Variable | Default | Purpose |
|------|----------|---------|---------|
| `baseUrl` | `BASE_URL` | `https://www.saucedemo.com` | Site under test |
| `browser` | `BROWSER` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `HEADLESS` | `true` | `false` shows the browser |
| `timeoutSeconds` | `TIMEOUT_SECONDS` | `10` | Longest wait for an element |
| `retries` | `RETRIES` | `0` | Times a failed test is run again (CI uses 1) |

Parallel threads are set by `thread-count` in the suite file.

## Structure

```
src/main/java/.../testng/
├── config/      Config: settings
├── driver/      DriverFactory, DriverManager: one browser per thread
├── pages/       page objects; BasePage has the waits, StorePage the shared header
├── data/        User, Customer, TestData (JSON to data provider)
└── listeners/   report and screenshots, retries
src/test/java/.../testng/tests/   BaseTest and the tests
src/test/resources/
├── suites/      regression, smoke, cross-browser
└── testdata/    JSON for data providers
```

## Add a test

1. Extend `BaseTest`. It starts and closes the browser, and gives you `login()` and `openLogin()`.
2. Keep pages in local variables, never in fields: TestNG shares a test class instance between threads.
3. Put it in a group. Add `smoke` if it is on the critical path.

```java
public class WishlistTest extends BaseTest {

    @Test(groups = "cart", description = "Added products are counted")
    public void countsProducts() {
        assertThat(login().add("Sauce Labs Onesie").cartCount()).isEqualTo(1);
    }
}
```

For data-driven tests, add a JSON array to `testdata/` and load it with `TestData.rows("file.json", MyRecord.class)`.

## Good to know

- **Surefire stays on 3.5.x.** Version 3.6 cannot read TestNG suite XML files.
- **Retries can hide flaky tests.** A failed attempt that was retried shows as a warning in the report; check those.
- **Firefox may not launch on macOS betas.** Use Chrome locally; CI runs Firefox on Linux.

## CI

GitHub Actions runs the regression suite on Chrome and Firefox for pull requests, pushes to `main`, and weekly, and uploads the reports.
