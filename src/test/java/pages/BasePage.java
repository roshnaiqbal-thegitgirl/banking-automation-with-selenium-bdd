package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.ConfigReader;
import utilities.WaitHelper;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitHelper wait;
    private static final Logger log = LogManager.getLogger(BasePage.class);

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitHelper(driver);
        PageFactory.initElements(driver, this);
    }

    protected void click(WebElement element) {
        wait.waitForClickable(element).click();
        log.debug("Clicked: {}", element);
    }

    protected void type(WebElement element, String text) {
        wait.waitForVisible(element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into field", text);
    }

    protected String getText(WebElement element) {
        return wait.waitForVisible(element).getText().trim();
    }

    protected void selectByVisibleText(WebElement dropdown, String text) {
        wait.waitForVisible(dropdown);
        new Select(dropdown).selectByVisibleText(text);
        log.debug("Selected '{}' from dropdown", text);
    }

    protected void selectByValue(WebElement dropdown, String value) {
        wait.waitForVisible(dropdown);
        new Select(dropdown).selectByValue(value);
        log.debug("Selected value '{}' from dropdown", value);
    }

    protected String getFirstOptionValue(WebElement dropdown) {
        wait.waitForVisible(dropdown);
        waitForOptionsToLoad(dropdown);
        return new Select(dropdown).getOptions().get(0).getAttribute("value");
    }

    protected String getLastOptionValue(WebElement dropdown) {
        wait.waitForVisible(dropdown);
        waitForOptionsToLoad(dropdown);
        List<WebElement> options = new Select(dropdown).getOptions();
        return options.get(options.size() - 1).getAttribute("value");
    }

    // Waits until the select element has at least one option with a non-empty value.
    // Needed for Angular/AJAX-populated dropdowns (e.g. transfer page account selects).
    private void waitForOptionsToLoad(WebElement dropdown) {
        int timeout = Integer.parseInt(ConfigReader.get("explicitWait"));
        new WebDriverWait(driver, Duration.ofSeconds(timeout)).until(d -> {
            try {
                List<WebElement> opts = new Select(dropdown).getOptions();
                return !opts.isEmpty()
                        && opts.get(0).getAttribute("value") != null
                        && !opts.get(0).getAttribute("value").trim().isEmpty();
            } catch (Exception e) {
                return false;
            }
        });
    }

    protected boolean isElementPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
