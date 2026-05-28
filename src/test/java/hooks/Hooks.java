package hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utilities.ConfigReader;
import utilities.DriverManager;
import utilities.TestContext;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {
        log.info("========== START: {} ==========", scenario.getName());
        DriverManager.initDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverManager.getDriver();

        if (scenario.isFailed() && driver != null) {
            log.warn("Scenario FAILED: {} — capturing screenshot", scenario.getName());
            captureScreenshot(driver, scenario);
        }

        log.info("========== END: {} | Status: {} ==========",
                scenario.getName(), scenario.getStatus());

        TestContext.clear();
        DriverManager.quitDriver();
    }

    private void captureScreenshot(WebDriver driver, Scenario scenario) {
        try {
            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Attach to Cucumber HTML report
            scenario.attach(bytes, "image/png", scenario.getName());

            // Also save to disk
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9]", "_");
            String dir = ConfigReader.get("screenshotPath");
            new File(dir).mkdirs();
            File file = new File(dir + safeName + "_" + timestamp + ".png");
            FileUtils.writeByteArrayToFile(file, bytes);
            log.info("Screenshot saved: {}", file.getAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to save screenshot", e);
        }
    }
}
