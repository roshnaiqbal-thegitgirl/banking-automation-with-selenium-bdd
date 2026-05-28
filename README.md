# Banking Automation with Selenium BDD

**Author: Roshna Iqbal**

A professional-grade test automation framework for the Parabank banking portal using Selenium WebDriver, TestNG, Cucumber BDD, and the Page Object Model design pattern.

---

## Tech Stack

- Java 11
- Selenium WebDriver 4.18
- TestNG 7.9
- Cucumber 7.15 (BDD / Gherkin)
- Maven (build tool)
- WebDriverManager 5.7 (auto ChromeDriver setup)
- Log4j2 (logging)
- Extent Reports 5.1 (HTML reporting)

---

## Project Structure

```
banking-automation-with-selenium-bdd/
├── src/
│   └── test/
│       ├── java/
│       │   ├── hooks/
│       │   │   └── Hooks.java
│       │   ├── pages/
│       │   │   ├── BasePage.java
│       │   │   ├── LoginPage.java
│       │   │   ├── DashboardPage.java
│       │   │   ├── AccountPage.java
│       │   │   ├── TransferFundsPage.java
│       │   │   └── BillPayPage.java
│       │   ├── runners/
│       │   │   └── TestRunner.java
│       │   ├── stepDefinitions/
│       │   │   ├── LoginSteps.java
│       │   │   ├── AccountManagementSteps.java
│       │   │   ├── FundTransferSteps.java
│       │   │   └── BillPaySteps.java
│       │   └── utilities/
│       │       ├── ConfigReader.java
│       │       ├── DriverManager.java
│       │       ├── TestContext.java
│       │       └── WaitHelper.java
│       └── resources/
│           ├── features/
│           │   ├── login.feature
│           │   ├── account_management.feature
│           │   ├── fund_transfer.feature
│           │   └── bill_pay.feature
│           ├── config.properties
│           ├── testdata.properties
│           └── log4j2.xml
├── pom.xml
├── testng.xml
├── setup.sh
└── README.md
```

---

## Test Scenarios

### login.feature
- Valid user login - logs in with correct credentials and lands on account overview
- Invalid login credentials - verifies error message is shown and user stays on login page

### account_management.feature
- View account details - verifies accounts are listed with balances
- View transaction history - verifies transactions are displayed in the activity table

### fund_transfer.feature
- Successful fund transfer - transfers funds between two accounts and checks confirmation
- Transfer with invalid amount - submits an empty amount and verifies error / no completion

### bill_pay.feature
- Pay bill successfully - fills payee details, submits payment, verifies confirmation

---

## Configuration

### config.properties
```
browser=chrome
baseUrl=https://parabank.parasoft.com/parabank/index.htm
explicitWait=20
pageLoadTimeout=30
screenshotPath=target/screenshots/
reportsPath=target/cucumber-reports/
```

### testdata.properties
```
valid.username=john
valid.password=demo
invalid.username=wronguser
invalid.password=wrongpass
transfer.amount=100
billpay.amount=50
```

---

## Setup

Run the setup script once before executing tests for the first time. It handles all prerequisite checks and project preparation automatically.

```bash
chmod +x setup.sh && ./setup.sh
```

What the script does:

| Step | Action |
|------|--------|
| 1 | Checks for Homebrew - installs it if missing |
| 2 | Checks Java version (11+) - installs Java 17 via Homebrew if needed |
| 3 | Checks Maven - installs via Homebrew if missing |
| 4 | Checks Google Chrome - installs via Homebrew if missing |
| 5 | Creates output directories for reports, logs, and screenshots |
| 6 | Downloads all Maven dependencies (`mvn clean install -DskipTests`) |
| 7 | Compiles test sources to verify the project builds cleanly |

---

## How to Run

### Option 1 - IntelliJ (Recommended)
1. Open the project in IntelliJ IDEA
2. Let Maven download all dependencies
3. Right-click `testng.xml` in the project root
4. Select **Run as TestNG Suite**

### Option 2 - Maven CLI
```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

---

## Reports

After execution, reports are generated at:

- HTML report: `target/cucumber-reports/report.html`
- JSON report: `target/cucumber-reports/report.json`
- JUnit XML: `target/cucumber-reports/report.xml`
- Logs: `target/logs/test-execution.log`
- Screenshots (on failure): `target/screenshots/`

---

## Design Principles

- Page Object Model - each page has its own class with locators and interaction methods
- Explicit waits only - no Thread.sleep() anywhere in the framework
- No hardcoded values - all test data and config read from properties files
- ThreadLocal WebDriver - safe for parallel execution
- Screenshot on failure - automatically captured and attached to the Cucumber HTML report
- Log4j2 logging - every step logged for traceability

---

## Application Under Test

- URL: https://parabank.parasoft.com/
- Demo credentials: username `john` / password `demo`
- Features tested: login, account overview, fund transfer, bill payment