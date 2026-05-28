package stepDefinitions;

import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import pages.AccountPage;
import pages.DashboardPage;
import pages.LoginPage;
import utilities.ConfigReader;
import utilities.DriverManager;

public class AccountManagementSteps {

    private static final Logger log = LogManager.getLogger(AccountManagementSteps.class);

    // ------------------------------------------------------------------ View accounts

    @When("user clicks on accounts overview")
    public void userClicksOnAccountsOverview() {
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        dashboard.clickAccountsOverview();
        log.info("Step: user clicks on accounts overview");
    }

    @Then("user should see list of accounts")
    public void userShouldSeeListOfAccounts() {
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        Assert.assertTrue(dashboard.areAccountsListed(),
                "Expected at least one account to be listed on accounts overview");
        log.info("Step: user should see list of accounts — PASSED");
    }

    @Then("each account should display balance")
    public void eachAccountShouldDisplayBalance() {
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        Assert.assertTrue(dashboard.doAccountsShowBalance(),
                "Expected each account row to display a balance value with '$'");
        log.info("Step: each account should display balance — PASSED");
    }

    // ------------------------------------------------------------------ Transaction history

    @Given("user is logged in and viewing an account")
    public void userIsLoggedInAndViewingAnAccount() {
        LoginPage loginPage = new LoginPage(DriverManager.getDriver());
        loginPage.navigateTo();
        loginPage.login(
                ConfigReader.getTestData("valid.username"),
                ConfigReader.getTestData("valid.password")
        );
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        Assert.assertTrue(dashboard.isPageLoaded(), "Login failed — cannot proceed to account");
        dashboard.clickFirstAccount();
        AccountPage accountPage = new AccountPage(DriverManager.getDriver());
        Assert.assertTrue(accountPage.isPageLoaded(), "Account activity page did not load");
        log.info("Step: user is logged in and viewing an account — PASSED");
    }

    @When("user views transaction history")
    public void userViewsTransactionHistory() {
        AccountPage accountPage = new AccountPage(DriverManager.getDriver());
        accountPage.clickGoToLoadTransactions();
        log.info("Step: user views transaction history");
    }

    @Then("user should see list of transactions")
    public void userShouldSeeListOfTransactions() {
        AccountPage accountPage = new AccountPage(DriverManager.getDriver());
        Assert.assertTrue(accountPage.areTransactionsDisplayed(),
                "Expected transaction rows to be visible on account activity page");
        log.info("Step: user should see list of transactions — PASSED");
    }

    @Then("transactions should be displayed in the table")
    public void transactionsShouldBeDisplayedInTheTable() {
        AccountPage accountPage = new AccountPage(DriverManager.getDriver());
        int count = accountPage.getTransactionRows().size();
        Assert.assertTrue(count > 0,
                "Expected at least one transaction row in the transactions table");
        log.info("Step: transactions should be displayed in the table — PASSED | count: {}", count);
    }
}
