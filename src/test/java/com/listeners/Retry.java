package com.listeners;

import com.mahendra.constants.FrameworkConstants;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer used by {@link AnnotationTransformer}.
 *
 * <p>The number of retries is driven by the {@code RETRY_TEST_FAIL} configuration key and falls
 * back to a single retry when the key is missing or not a number.
 */
public class Retry implements IRetryAnalyzer {

    /** Fallback used when {@code RETRY_TEST_FAIL} is absent or invalid. */
    private static final int DEFAULT_MAX_RETRY = 1;

    private int count = 0;

    @Override
    public boolean retry(ITestResult iTestResult) {
        if (iTestResult.isSuccess()) {
            return false;
        }
        if (count < maxRetry()) {
            count++;
            iTestResult.setStatus(ITestResult.FAILURE);
            return true;
        }
        iTestResult.setStatus(ITestResult.FAILURE);
        return false;
    }

    /**
     * @return how many retries are allowed for a single test method.
     */
    private int maxRetry() {
        String configured = FrameworkConstants.RETRY_TEST_FAIL;
        if (configured == null || configured.isBlank()) {
            return DEFAULT_MAX_RETRY;
        }
        try {
            return Math.max(Integer.parseInt(configured.trim()), 0);
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_RETRY;
        }
    }
}
