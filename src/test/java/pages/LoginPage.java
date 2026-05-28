package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utilities.ConfigReader;

public class LoginPage extends BasePage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    @FindBy(name = "username")
    private WebElement usernameField;

    @FindBy(name = "password")
    private WebElement passwordField;

    @FindBy(xpath = "//input[@value='Log In']")
    private WebElement loginButton;

    private static final By ERROR_MSG = By.xpath("//p[@class='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void navigateTo() {
        String url = ConfigReader.get("baseUrl");
        driver.get(url);
        log.info("Navigated to login page: {}", url);
    }

    public void enterUsername(String username) {
        type(usernameField, username);
        log.info("Entered username: {}", username);
    }

    public void enterPassword(String password) {
        type(passwordField, password);
        log.info("Entered password");
    }

    public void clickLogin() {
        click(loginButton);
        log.info("Clicked Log In button");
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isErrorDisplayed() {
        try {
            wait.waitForVisible(ERROR_MSG);
            return driver.findElement(ERROR_MSG).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        try {
            return driver.findElement(ERROR_MSG).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnLoginPage() {
        String url = getCurrentUrl();
        return url.contains("index") || url.contains("login");
    }
}
