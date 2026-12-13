package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Chup screenshot sau moi test (Pass lan Fail) va ghi Extent Report
 * -> target/extent-report/selenium-report.html, anh -> target/extent-report/screenshots/.
 */
public class ReportExtension implements AfterTestExecutionCallback {
    private static final Path REPORT_DIR = Paths.get("target", "extent-report");
    private static final ExtentReports EXTENT = new ExtentReports();
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    static {
        EXTENT.attachReporter(new ExtentSparkReporter(REPORT_DIR.resolve("selenium-report.html").toString()));
        Runtime.getRuntime().addShutdownHook(new Thread(EXTENT::flush));
    }

    static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        String name = context.getDisplayName();
        ExtentTest test = EXTENT.createTest(context.getRequiredTestClass().getSimpleName() + " - " + name);
        boolean failed = context.getExecutionException().isPresent();
        String shot = screenshot(context.getRequiredTestMethod().getName());

        if (failed) {
            Throwable t = context.getExecutionException().get();
            if (shot != null) {
                test.fail(t, MediaEntityBuilder.createScreenCaptureFromPath(shot).build());
            } else {
                test.fail(t);
            }
        } else if (shot != null) {
            test.pass("Pass", MediaEntityBuilder.createScreenCaptureFromPath(shot).build());
        } else {
            test.pass("Pass");
        }
    }

    private String screenshot(String methodName) {
        WebDriver driver = DRIVER.get();
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Path dir = REPORT_DIR.resolve("screenshots");
            Files.createDirectories(dir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = dir.resolve(methodName + ".png");
            Files.copy(src.toPath(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + methodName + ".png";
        } catch (Exception e) {
            return null;
        }
    }
}
