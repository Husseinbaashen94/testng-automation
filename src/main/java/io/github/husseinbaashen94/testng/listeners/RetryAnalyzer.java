package io.github.husseinbaashen94.testng.listeners;

import io.github.husseinbaashen94.testng.config.Config;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Runs a failed test again, up to RETRIES times. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        return attempts++ < Config.RETRIES;
    }
}
