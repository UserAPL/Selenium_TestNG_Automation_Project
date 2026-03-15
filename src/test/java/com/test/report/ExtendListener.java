package com.test.report;
 
 
import com.aventstack.extentreports.*;
 
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
 
import org.openqa.selenium.*;
 
import org.testng.*;

import java.io.File;
 
import java.nio.file.Files;
 
import java.text.SimpleDateFormat;
 
import java.util.Date;

public class ExtendListener implements ITestListener {

    private static ExtentReports extent;
 
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
 
    public void onStart(ITestContext context) {
 
        String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
 
        String reportPath = System.getProperty("user.dir") + "/reports/Report_" + time + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);

        spark.config().setOfflineMode(true);

        spark.config().setTimelineEnabled(true);

 
        extent = new ExtentReports();
 
        extent.attachReporter(spark);

        extent.setSystemInfo("Project", "HCLTech Website");
 
        extent.setSystemInfo("Suite", "UseCase");
 
        extent.setSystemInfo("Executor", "ARNA PAL");

    }

    @Override
 
    public void onTestStart(ITestResult result) {
 
        test.set(extent.createTest(result.getMethod().getMethodName()));
 
    }

    @Override
 
    public void onTestSuccess(ITestResult result) {
 
        test.get().pass("Test Passed");
 
    }

    @Override
 
    public void onTestFailure(ITestResult result) {
 
        test.get().fail(result.getThrowable());

        // Capture screenshot on failure
 
        WebDriver driver = getDriver(result);
 
        if (driver != null) {
 
            try {
 
                File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
 
                String path = System.getProperty("user.dir") + "/reports/" + result.getMethod().getMethodName() + ".png";
 
                Files.copy(src.toPath(), new File(path).toPath());
 
                test.get().addScreenCaptureFromPath(path);
 
            } catch (Exception ignored) {}
 
        }
 
    }

    @Override
 
    public void onFinish(ITestContext context) {
 
        extent.flush();
 
    }

    private WebDriver getDriver(ITestResult result) {
 
        try {
 
            return (WebDriver) result.getTestClass()
 
                .getRealClass()
 
                .getSuperclass()
 
                .getDeclaredField("driver")
 
                .get(result.getInstance());
 
        } catch (Exception e) {
 
            return null;
 
        }
 
    }

    // Simple helper to log messages
 
    public static ExtentTest logger() {
 
        return test.get();
 
    }
 
}

 