package io.github.husseinbaashen94.testng.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.husseinbaashen94.testng.config.Config;
import io.github.husseinbaashen94.testng.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IConfigurationListener;
import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;
import java.util.Date;

/** Logs each result and writes target/extent-report/index.html, with a screenshot and URL for failures. */
public class ReportListener implements ITestListener, IConfigurationListener, IExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(ReportListener.class);

    private final ExtentReports report = new ExtentReports();

    @Override
    public void onExecutionStart() {
        ExtentSparkReporter html = new ExtentSparkReporter("target/extent-report/index.html");
        html.config().setDocumentTitle("TestNG Automation");
        html.config().setReportName("Sauce Demo UI tests");
        report.attachReporter(html);
        report.setSystemInfo("Base URL", Config.BASE_URL);
        report.setSystemInfo("Headless", String.valueOf(Config.HEADLESS));
        report.setSystemInfo("Retries", String.valueOf(Config.RETRIES));
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START {}", name(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        record(result, Status.PASS);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        record(result, Status.FAIL);
    }

    /** TestNG also reports a failed attempt that will be retried as "skipped"; show it as a warning. */
    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, result.wasRetried() ? Status.WARNING : Status.SKIP);
    }

    /** Without this, a browser that fails to start would only show up as skipped tests. */
    @Override
    public void onConfigurationFailure(ITestResult result) {
        record(result, Status.FAIL);
    }

    @Override
    public void onExecutionFinish() {
        report.flush();
    }

    private void record(ITestResult result, Status status) {
        LOG.info("{} {}", status.toString().toUpperCase(), name(result));
        ExtentTest entry = report.createTest(name(result));
        entry.assignCategory(result.getMethod().getGroups());
        entry.assignDevice(result.getTestContext().getName());
        entry.getModel().setStartTime(new Date(result.getStartMillis()));
        if (status == Status.WARNING) entry.warning("This attempt failed and the test was run again");
        if (result.getThrowable() == null) {
            entry.log(status, status.toString());
        } else {
            entry.log(status, result.getThrowable());
        }
        if (status == Status.FAIL || status == Status.WARNING) attachEvidence(entry, status);
        entry.getModel().setEndTime(new Date(Math.max(result.getEndMillis(), result.getStartMillis())));
    }

    private void attachEvidence(ExtentTest entry, Status status) {
        if (!DriverManager.isRunning()) return;
        try {
            WebDriver driver = DriverManager.get();
            String png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            entry.log(status, "URL: " + driver.getCurrentUrl(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(png).build());
        } catch (WebDriverException e) {
            LOG.warn("Could not capture failure evidence", e);
        }
    }

    private static String name(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        return result.getParameters().length == 0 || !result.getMethod().isTest()
                ? name
                : name + " " + Arrays.toString(result.getParameters());
    }
}
