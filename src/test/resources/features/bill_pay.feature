Feature: Bill Payment
  As a logged-in user
  I want to pay bills online
  So that I can manage my expenses conveniently

  Scenario: Pay bill successfully
    Given user is logged in
    When user navigates to bill pay
    And user fills in payee details
    And user enters payment amount
    And user submits payment
    Then payment should be successful
    And bill payment confirmation should display
