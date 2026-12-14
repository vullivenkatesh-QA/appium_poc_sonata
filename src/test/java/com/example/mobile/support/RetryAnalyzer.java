package com.example.mobile.support;

import io.cucumber.testng.PickleWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Allows a failed Cucumber scenario to be rerun a configured number of times.
 */
public final class RetryAnalyzer implements IRetryAnalyzer {
    private static final Logger LOGGER = LoggerFactory.getLogger(RetryAnalyzer.class);
    private static final ConcurrentHashMap<String, AtomicInteger> ATTEMPTS = new ConcurrentHashMap<>();
    private static final int MAX_RETRIES = Math.max(0, Integer.getInteger("test.retry.count", 1));

    @Override
    public boolean retry(ITestResult result) {
        String scenarioName = scenarioName(result);
        int attempt = ATTEMPTS.computeIfAbsent(scenarioName, ignored -> new AtomicInteger())
                .incrementAndGet();
        if (attempt <= MAX_RETRIES) {
            LOGGER.warn("Retrying failed scenario '{}' (retry {}/{})",
                    scenarioName, attempt, MAX_RETRIES);
            return true;
        }
        ATTEMPTS.remove(scenarioName);
        return false;
    }

    public static void clear(String scenarioName) {
        ATTEMPTS.remove(scenarioName);
    }

    private static String scenarioName(ITestResult result) {
        Object[] parameters = result.getParameters();
        if (parameters.length > 0 && parameters[0] instanceof PickleWrapper pickleWrapper) {
            return pickleWrapper.getPickle().getName();
        }
        return result.getName();
    }
}
