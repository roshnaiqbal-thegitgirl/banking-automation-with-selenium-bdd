package stepDefinitions;

import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import pages.BillPayPage;
import pages.DashboardPage;
import utilities.ConfigReader;
import utilities.DriverManager;

public class BillPaySteps {

    private static final Logger log = LogManager.getLogger(BillPaySteps.class);

    @When("user navigates to bill pay")
    public void userNavigatesToBillPay() {
        DashboardPage dashboard = new DashboardPage(DriverManager.getDriver());
        dashboard.clickBillPay();
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        Assert.assertTrue(billPayPage.isPageLoaded(),
                "Bill Pay page did not load");
        log.info("Step: user navigates to bill pay — PASSED");
    }

    @When("user fills in payee details")
    public void userFillsInPayeeDetails() {
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        billPayPage.fillPayeeDetails(
                ConfigReader.getTestData("billpay.payee.name"),
                ConfigReader.getTestData("billpay.payee.address"),
                ConfigReader.getTestData("billpay.payee.city"),
                ConfigReader.getTestData("billpay.payee.state"),
                ConfigReader.getTestData("billpay.payee.zipCode"),
                ConfigReader.getTestData("billpay.payee.phone"),
                ConfigReader.getTestData("billpay.payee.accountNumber")
        );
        log.info("Step: user fills in payee details");
    }

    @When("user enters payment amount")
    public void userEntersPaymentAmount() {
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        billPayPage.enterAmount(ConfigReader.getTestData("billpay.amount"));
        billPayPage.selectFromAccount();
        log.info("Step: user enters payment amount");
    }

    @When("user submits payment")
    public void userSubmitsPayment() {
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        billPayPage.clickSendPayment();
        log.info("Step: user submits payment");
    }

    @Then("payment should be successful")
    public void paymentShouldBeSuccessful() {
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        Assert.assertTrue(billPayPage.isPaymentSuccessful(),
                "Expected 'Bill Payment Complete' confirmation after submitting payment");
        log.info("Step: payment should be successful — PASSED");
    }

    @Then("bill payment confirmation should display")
    public void billPaymentConfirmationShouldDisplay() {
        BillPayPage billPayPage = new BillPayPage(DriverManager.getDriver());
        String text = billPayPage.getConfirmationText();
        Assert.assertFalse(text.isEmpty(),
                "Expected bill payment confirmation text to be non-empty. URL: "
                        + DriverManager.getDriver().getCurrentUrl());
        log.info("Step: bill payment confirmation should display — PASSED | text: '{}'", text);
    }
}
