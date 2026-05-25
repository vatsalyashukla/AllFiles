package com.epam.codevalservices.reporting;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * TestNG Suite listener that flushes the Extent Report after all tests complete.
 * This ensures the HTML report is written to disk at:
 *   test-output/extent-reports/extent-report.html
 */
public class ExtentReportListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        // Initialize report eagerly so it captures from the very first scenario
        ReportManager.getExtentReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ReportManager.flushReports();
        System.out.println("[ExtentReport] Report generated at: test-output/extent-reports/extent-report.html");
    }
}

