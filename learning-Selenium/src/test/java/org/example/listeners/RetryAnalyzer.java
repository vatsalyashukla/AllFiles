package org.example.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * ============================================================
 *  LESSON 16 (Part 2) — Retry Analyzer
 * ============================================================
 *  WHAT IS A RETRY ANALYZER?
 *   Sometimes tests are "flaky" — they fail occasionally due to:
 *    - Network delays
 *    - Animations not finishing in time
 *    - Third-party service hiccups
 *
 *   A RetryAnalyzer automatically RERUNS a failed test
 *   up to a set number of times before marking it as FAILED.
 *
 *  HOW TO USE:
 *   @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 *  HOW IT WORKS:
 *   TestNG calls retry() after every failure.
 *   If retry() returns true  → rerun the test
 *   If retry() returns false → mark it as FAILED
 * ============================================================
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int currentAttempt = 0;
    private static final int MAX_RETRIES = 2; // retry up to 2 times (3 total runs)

    @Override
    public boolean retry(ITestResult result) {
        if (currentAttempt < MAX_RETRIES) {
            currentAttempt++;
            System.out.println("⟳  Retrying test: [" + result.getName() + "] "
                               + "— attempt " + (currentAttempt + 1) + " of " + (MAX_RETRIES + 1));
            return true;  // rerun
        }
        return false; // give up, mark as FAILED
    }
}

