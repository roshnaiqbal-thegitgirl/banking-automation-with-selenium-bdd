package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class TransferFundsPage extends BasePage {

    private static final Logger log = LogManager.getLogger(TransferFundsPage.class);

    @FindBy(id = "amount")
    private WebElement amountField;

    @FindBy(id = "fromAccountId")
    private WebElement fromAccountDropdown;

    @FindBy(id = "toAccountId")
    private WebElement toAccountDropdown;

    @FindBy(xpath = "//input[@value='Transfer']")
    private WebElement transferButton;

    // Result shown after successful transfer (AngularJS ng-show div)
    private static final By TRANSFER_RESULT  = By.id("showResult");
    private static final By RESULT_TITLE     = By.xpath("//div[@id='showResult']//h1");
    private static final By ERROR_MSG        = By.xpath("//*[contains(@class,'error') and not(contains(@class,'ng-hide'))]");

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPageLoaded() {
        try {
            wait.waitForVisible(amountField);
            wait.waitForVisible(fromAccountDropdown);
            log.info("Transfer Funds page loaded");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void selectFromAccount(String accountId) {
        selectByValue(fromAccountDropdown, accountId);
        log.info("Selected from-account: {}", accountId);
    }

    public void selectToAccount(String accountId) {
        selectByValue(toAccountDropdown, accountId);
        log.info("Selected to-account: {}", accountId);
    }

    public void selectFirstFromAccount() {
        String val = getFirstOptionValue(fromAccountDropdown);
        selectByValue(fromAccountDropdown, val);
        log.info("Selected first from-account: {}", val);
    }

    public void selectLastToAccount() {
        String val = getLastOptionValue(toAccountDropdown);
        selectByValue(toAccountDropdown, val);
        log.info("Selected last to-account: {}", val);
    }

    public void enterAmount(String amount) {
        type(amountField, amount);
        log.info("Entered transfer amount: {}", amount);
    }

    public void clearAmount() {
        wait.waitForVisible(amountField);
        amountField.clear();
        log.info("Cleared amount field");
    }

    public void clickTransfer() {
        click(transferButton);
        log.info("Clicked Transfer button");
    }

    public boolean isTransferSuccessful() {
        try {
            wait.waitForVisible(TRANSFER_RESULT);
            String title = driver.findElement(RESULT_TITLE).getText();
            log.info("Transfer result title: {}", title);
            return title.contains("Transfer Complete");
        } catch (Exception e) {
            log.warn("Transfer result not visible: {}", e.getMessage());
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            return !driver.findElements(ERROR_MSG).isEmpty() &&
                    driver.findElements(ERROR_MSG).get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTransferResultHidden() {
        // The #showResult wrapper div starts with class='' (Angular never adds ng-hide),
        // so class-based detection is unreliable. Instead, wait up to 3 seconds for the
        // result <h1> title to contain non-empty text. If none appears the transfer did
        // not complete and the result is effectively hidden.
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(d -> {
                List<WebElement> titles = d.findElements(RESULT_TITLE);
                return !titles.isEmpty() && !titles.get(0).getText().trim().isEmpty();
            });
            String title = driver.findElement(RESULT_TITLE).getText().trim();
            log.info("Transfer result appeared: '{}'", title);
            return false;
        } catch (Exception e) {
            log.info("No transfer result within 3 s — transfer did not complete");
            return true;
        }
    }
}
