Feature: User Login to Parabank Portal
  As a banking customer
  I want to login to my account
  So that I can access my banking services

  Background:
    Given user navigates to Parabank login page

  Scenario: Valid user login
    When user enters valid username and password
    Then user should see account overview page
    And user should be logged in successfully

  Scenario: Invalid login credentials
    When user enters invalid username and password
    Then error message should display
    And user should remain on login page
