package com.epam.codevalservices.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.epam.codevalservices.exceptions.ReportInitializationException;

public final class ReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ReportManager() {
    }

    public static synchronized ExtentReports getExtentReports() {
        if (extent == null) {
            try {
                String reportPath = System.getProperty("user.dir")
                        + "/test-output/extent-reports/extent-report.html";
                ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
                sparkReporter.config().setDocumentTitle("CodeVal Service QA — Automation Report");
                sparkReporter.config().setReportName("BDD Test Execution Report");
                sparkReporter.config().setTheme(Theme.STANDARD);
                sparkReporter.config().setEncoding("UTF-8");

                extent = new ExtentReports();
                extent.attachReporter(sparkReporter);
                extent.setSystemInfo("Project", "CodeVal Service");
                extent.setSystemInfo("Framework", "Cucumber + TestNG + Rest Assured");
                extent.setSystemInfo("Java", System.getProperty("java.version"));
            } catch (Exception e) {
                throw new ReportInitializationException(
                        "Failed to initialize ExtentSparkReporter", e);
            }
        }
        return extent;
    }

    public static void setExtentTest(ExtentTest test) {
        extentTest.set(test);
    }

    public static ExtentTest getExtentTest() {
        return extentTest.get();
    }

    public static void removeExtentTest() {
        extentTest.remove();
    }

    public static synchronized void flushReports() {
        if (extent != null) {
            extent.flush();
        }
    }
}

