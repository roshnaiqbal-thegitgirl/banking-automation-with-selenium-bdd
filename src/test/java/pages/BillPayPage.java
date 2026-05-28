package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class BillPayPage extends BasePage {

    private static final Logger log = LogManager.getLogger(BillPayPage.class);

    @FindBy(name = "payee.name")
    private WebElement payeeName;

    @FindBy(name = "payee.address.street")
    private WebElement payeeAddress;

    @FindBy(name = "payee.address.city")
    private WebElement payeeCity;

    @FindBy(name = "payee.address.state")
    private WebElement payeeState;

    @FindBy(name = "payee.address.zipCode")
    private WebElement payeeZip;

    @FindBy(name = "payee.phoneNumber")
    private WebElement payeePhone;

    @FindBy(name = "payee.accountNumber")
    private WebElement payeeAccount;

    @FindBy(name = "verifyAccount")
    private WebElement verifyAccount;

    @FindBy(name = "amount")
    private WebElement amountField;

    @FindBy(name = "fromAccountId")
    private WebElement fromAccountDropdown;

    @FindBy(xpath = "//input[@value='Send Payment']")
    private WebElement sendPaymentButton;

    private static final By RESULT_TITLE = By.xpath("//div[@ng-show='showResult']//h1 | //h1[contains(text(),'Bill Payment Complete')]");
    private static final By RESULT_DIV   = By.xpath("//*[@id='billpayResult'] | //*[contains(@ng-show,'showResult')]");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPageLoaded() {
        try {
            wait.waitForVisible(payeeName);
            log.info("Bill Pay page loaded");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void fillPayeeDetails(String name, String address, String city,
                                  String state, String zip, String phone,
                                  String accountNumber) {
        type(payeeName, name);
        type(payeeAddress, address);
        type(payeeCity, city);
        type(payeeState, state);
        type(payeeZip, zip);
        type(payeePhone, phone);
        type(payeeAccount, accountNumber);
        type(verifyAccount, accountNumber);
        log.info("Filled payee details for: {}", name);
    }

    public void enterAmount(String amount) {
        type(amountField, amount);
        log.info("Entered payment amount: {}", amount);
    }

    public void selectFromAccount() {
        String val = getFirstOptionValue(fromAccountDropdown);
        selectByValue(fromAccountDropdown, val);
        log.info("Selected from-account: {}", val);
    }

    public void clickSendPayment() {
        click(sendPaymentButton);
        log.info("Clicked Send Payment button");
    }

    // waitForVisible is required — Parabank uses Angular ng-show so the element
    // is in the DOM immediately (ng-hide class = display:none). waitForPresence
    // returns at once even when hidden, and getText() on a hidden element returns "".
    //
    // Do NOT use a fallback matching "//h1[@class='title'][contains(.,'Payment')]"
    // because "Bill Payment Service" (the page title) is always visible and would
    // match instantly, giving the wrong text.
    private static final By SUCCESS_HEADER = By.xpath(
            "//h1[normalize-space()='Bill Payment Complete'] | " +
            "//p[@class='description'][contains(.,'submitted')]");

    public boolean isPaymentSuccessful() {
        try {
            wait.waitForVisible(SUCCESS_HEADER);
            log.info("Bill payment success element is visible");
            return true;
        } catch (Exception e) {
            log.warn("Bill payment confirmation not visible: {}", e.getMessage());
            return false;
        }
    }

    public String getConfirmationText() {
        try {
            return wait.waitForVisible(SUCCESS_HEADER).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }
}
