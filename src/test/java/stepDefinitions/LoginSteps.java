package stepDefinitions;

import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import pages.DashboardPage;
import pages.LoginPage;
import utilities.ConfigReader;
import utilities.DriverManager;
import utilities.WaitHelper;

import java.util.List;

public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);
    private LoginPage loginPage;

    // ------------------------------------------------------------------ Background

    @Given("user navigates to Parabank login page")
    public void userNavigatesToParabankLoginPage() {
        loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.navigateTo();
        log.info("Step: user navigates to Parabank login page");
    }

    // ------------------------------------------------------------------ Valid login

    @When("user enters valid username and password")
    public void userEntersValidCredentials() {
        loginPage.login(
                ConfigReader.getTestData("valid.username"),
                ConfigReader.getTestData("valid.password")
        );
        log.info("Step: user enters valid username and password");
    }

    @Then("user should see account overview page")
    public void userShouldSeeAccountOverviewPage() {
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        Assert.assertTrue(dashboard.isPageLoaded(),
                "Expected to land on account overview page after valid login");
        log.info("Step: user should see account overview page — PASSED");
    }

    @Then("user should be logged in successfully")
    public void userShouldBeLoggedInSuccessfully() {
        String url = DriverManager.getDriver().getCurrentUrl();
        Assert.assertTrue(url.contains("overview"),
                "URL should contain 'overview' after successful login. Actual: " + url);
        log.info("Step: user should be logged in successfully — PASSED");
    }

    // ------------------------------------------------------------------ Invalid login

    @When("user enters invalid username and password")
    public void userEntersInvalidCredentials() {
        loginPage.login(
                ConfigReader.getTestData("invalid.username"),
                ConfigReader.getTestData("invalid.password")
        );
        log.info("Step: user enters invalid username and password");
    }

    @Then("error message should display")
    public void errorMessageShouldDisplay() {
        WebDriver driver = DriverManager.getDriver();
        WaitHelper waitHelper = new WaitHelper(driver);
        // Explicitly wait for the .error element to become visible before asserting.
        // Without this wait, the page redirect after a failed login hasn't finished
        // rendering the error message yet.
        try {
            waitHelper.waitForVisible(By.cssSelector(".error"));
        } catch (Exception e) {
            // element did not appear - assertion below will fail with a clear message
        }
        List<WebElement> errors = driver.findElements(By.cssSelector(".error"));
        boolean visible = errors.stream().anyMatch(e -> {
            try { return e.isDisplayed(); } catch (Exception ex) { return false; }
        });
        Assert.assertTrue(visible,
                "Expected a visible .error element on the page. URL: " + driver.getCurrentUrl());
        log.info("Step: error message should display — PASSED");
    }

    @Then("user should remain on login page")
    public void userShouldRemainOnLoginPage() {
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Expected user to remain on login page after failed login");
        log.info("Step: user should remain on login page — PASSED");
    }

    // ------------------------------------------------------------------ Shared reusable step

    @Given("user is logged in")
    public void userIsLoggedIn() {
        loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.navigateTo();
        loginPage.login(
                ConfigReader.getTestData("valid.username"),
                ConfigReader.getTestData("valid.password")
        );
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        Assert.assertTrue(dashboard.isPageLoaded(),
                "User should be logged in and on account overview page");
        log.info("Step: user is logged in — PASSED");
    }
}
