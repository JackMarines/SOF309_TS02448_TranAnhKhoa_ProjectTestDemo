package com.demo.selenium.tests;

import com.demo.repository.DataStore;
import com.demo.selenium.pages.LoginPage;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.core.StandardContext;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.nio.file.Files;

/**
 * Khoi dong Embedded Tomcat (cung JVM voi test) + Chrome headless.
 * Dung chung DataStore singleton nen co the reset() du lieu truoc moi test.
 */
@ExtendWith(ReportExtension.class)
public abstract class BaseSeleniumTest {
    protected static final int PORT = Integer.getInteger("app.port", 8089);
    protected static final String BASE_URL = "http://localhost:" + PORT;

    private static Tomcat tomcat;
    protected WebDriver driver;

    @BeforeAll
    static void startServer() throws Exception {
        if (tomcat != null) {
            return;
        }
        File baseDir = new File("target/tomcat-selenium").getAbsoluteFile();
        Files.createDirectories(baseDir.toPath());
        tomcat = new Tomcat();
        tomcat.setBaseDir(baseDir.getPath());
        tomcat.setPort(PORT);
        tomcat.getConnector();

        String webappDir = new File("src/main/webapp").getAbsolutePath();
        String classesDir = new File("target/classes").getAbsolutePath();
        StandardContext ctx = (StandardContext) tomcat.addWebapp("", webappDir);
        ctx.setParentClassLoader(BaseSeleniumTest.class.getClassLoader());
        ctx.setDelegate(true); // parent-first => DataStore singleton dung chung voi test
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir, "/"));
        ctx.setResources(resources);
        tomcat.start();
    }

    @AfterAll
    static void stopServer() {
        // De server chay xuyen suot cac class test; dong lai khi JVM tat.
        if (tomcat != null) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    tomcat.stop();
                    tomcat.destroy();
                } catch (Exception ignored) {
                    // ignore
                }
            }));
        }
    }

    @BeforeEach
    void startBrowser() {
        DataStore.getInstance().reset();
        ChromeOptions options = new ChromeOptions();
        if (!Boolean.getBoolean("headed")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900", "--no-sandbox", "--disable-gpu",
                "--disable-dev-shm-usage", "--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        ReportExtension.setDriver(driver);
    }

    @AfterEach
    void quitBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver, BASE_URL);
    }
}
