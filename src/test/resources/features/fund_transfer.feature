Feature: Fund Transfer Between Accounts
  As a logged-in user
  I want to transfer funds between my accounts
  So that I can manage my money effectively

  Scenario: Successful fund transfer
    Given user is logged in
    And user navigates to transfer funds page
    When user selects source and destination accounts
    And user enters transfer amount
    And user confirms transfer
    Then transfer should be successful
    And transfer confirmation message should display

  Scenario: Transfer with invalid amount
    Given user is logged in
    And user navigates to transfer funds page
    When user submits transfer with excessive amount
    Then transfer should not be completed
