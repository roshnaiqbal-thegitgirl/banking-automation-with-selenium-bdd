package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class DashboardPage extends BasePage {

    private static final Logger log = LogManager.getLogger(DashboardPage.class);

    @FindBy(linkText = "Accounts Overview")
    private WebElement accountsOverviewLink;

    @FindBy(linkText = "Transfer Funds")
    private WebElement transferFundsLink;

    @FindBy(linkText = "Bill Pay")
    private WebElement billPayLink;

    @FindBy(linkText = "Log Out")
    private WebElement logoutLink;

    // Account links - tries the known div wrapper first, falls back to any table
    private static final By ACCOUNT_TABLE_ROWS = By.xpath(
            "//div[@id='accountTable']//tbody//tr | //table//a[contains(@href,'activity')]/ancestor::tr");
    private static final By ACCOUNT_LINKS = By.xpath(
            "//div[@id='accountTable']//a[contains(@href,'activity')] | //table//a[contains(@href,'activity')]");
    // Only select td[3] from rows that actually contain an account link - skips Total row
    private static final By BALANCE_CELLS = By.xpath(
            "//div[@id='accountTable']//tbody//tr[td/a[contains(@href,'activity')]]/td[3] | " +
            "//table//tbody//tr[td/a[contains(@href,'activity')]]/td[3]");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPageLoaded() {
        try {
            wait.waitForUrlContains("overview");
            log.info("Dashboard page loaded");
            return true;
        } catch (Exception e) {
            log.warn("Dashboard page did not load in time");
            return false;
        }
    }

    public void clickAccountsOverview() {
        click(accountsOverviewLink);
        log.info("Clicked Accounts Overview");
    }

    public void clickTransferFunds() {
        click(transferFundsLink);
        log.info("Clicked Transfer Funds");
    }

    public void clickBillPay() {
        click(billPayLink);
        log.info("Clicked Bill Pay");
    }

    public void clickLogout() {
        click(logoutLink);
        log.info("Clicked Log Out");
    }

    public boolean areAccountsListed() {
        try {
            wait.waitForPresence(ACCOUNT_LINKS);
            List<WebElement> links = driver.findElements(ACCOUNT_LINKS);
            log.info("Found {} account(s) on dashboard", links.size());
            return !links.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean doAccountsShowBalance() {
        List<WebElement> cells = driver.findElements(BALANCE_CELLS);
        if (cells.isEmpty()) return false;
        // anyMatch - at least one account row shows a dollar balance
        return cells.stream().anyMatch(c -> {
            try { return c.getText().contains("$"); } catch (Exception e) { return false; }
        });
    }

    public void clickFirstAccount() {
        // Wait for account links to be present - the table renders via Angular after login
        wait.waitForPresence(ACCOUNT_LINKS);
        List<WebElement> links = driver.findElements(ACCOUNT_LINKS);
        if (links.isEmpty()) throw new RuntimeException("No account links found on dashboard");
        click(links.get(0));
        log.info("Clicked first account link");
    }

    public String getFirstAccountId() {
        List<WebElement> links = driver.findElements(ACCOUNT_LINKS);
        if (links.isEmpty()) throw new RuntimeException("No account links found");
        String href = links.get(0).getAttribute("href");
        return href.substring(href.lastIndexOf("=") + 1);
    }

    public String getSecondAccountId() {
        List<WebElement> links = driver.findElements(ACCOUNT_LINKS);
        if (links.size() < 2) throw new RuntimeException("Need at least 2 accounts for transfer");
        String href = links.get(1).getAttribute("href");
        return href.substring(href.lastIndexOf("=") + 1);
    }

    public int getAccountCount() {
        return driver.findElements(ACCOUNT_LINKS).size();
    }
}
