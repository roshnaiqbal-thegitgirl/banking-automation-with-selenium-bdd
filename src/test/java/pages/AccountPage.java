package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class AccountPage extends BasePage {

    private static final Logger log = LogManager.getLogger(AccountPage.class);

    private static final By TRANSACTION_ROWS   = By.xpath("//table[@id='transactionTable']/tbody/tr");
    private static final By ACTIVITY_PERIOD    = By.id("month");
    private static final By TRANSACTION_TYPE   = By.id("transactionType");
    private static final By FIND_BUTTON        = By.xpath("//input[@value='Go']");
    private static final By PAGE_TITLE         = By.cssSelector("h1.title");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPageLoaded() {
        try {
            wait.waitForUrlContains("activity");
            log.info("Account activity page loaded");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clickGoToLoadTransactions() {
        try {
            WebElement goBtn = wait.waitForClickable(FIND_BUTTON);
            goBtn.click();
            log.info("Clicked Go button to load transactions");
        } catch (Exception e) {
            log.warn("Go button not found; transactions may already be visible");
        }
    }

    public boolean areTransactionsDisplayed() {
        try {
            // Give the table a moment to render
            wait.waitForPresence(TRANSACTION_ROWS);
            List<WebElement> rows = driver.findElements(TRANSACTION_ROWS);
            log.info("Found {} transaction row(s)", rows.size());
            return !rows.isEmpty();
        } catch (Exception e) {
            log.warn("No transaction rows found");
            return false;
        }
    }

    public List<WebElement> getTransactionRows() {
        return driver.findElements(TRANSACTION_ROWS);
    }

    public String getPageTitle() {
        try {
            return driver.findElement(PAGE_TITLE).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}
