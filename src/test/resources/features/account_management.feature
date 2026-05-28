Feature: Account Management
  As a logged-in user
  I want to view and manage my accounts
  So that I can monitor my financial status

  Scenario: View account details
    Given user is logged in
    When user clicks on accounts overview
    Then user should see list of accounts
    And each account should display balance

  Scenario: View transaction history
    Given user is logged in and viewing an account
    When user views transaction history
    Then user should see list of transactions
    And transactions should be displayed in the table
