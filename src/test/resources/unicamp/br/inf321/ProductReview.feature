Feature: Product Review
  As a multibags customer user
  I want to manage product reviews
  So I can share my opinion about products

  Scenario: Create a new product review
    Given Maria is logged on the multibags application
      | email    | o181804@g.unicamp.br |
      | password | aA#123456789         |
    When she creates a review for product 1
      | language    | pt             |
      | description | Excelente produto! |
      | rating      | 5.0            |
    Then the review should be created with success

  Scenario: View all reviews for a product
    Given Pedro opens the multibags application
    When he views all reviews for product 1
    Then he should see the list of reviews with success

  Scenario: Update an existing product review
    Given Carlos is logged on the multibags application
      | email    | o181804@g.unicamp.br |
      | password | aA#123456789         |
    And he has created a review for product 2
      | language    | pt                  |
      | description | Produto muito bom   |
      | rating      | 4.0                 |
    When he updates his review for product 2
      | language    | pt                    |
      | description | Produto excelente!    |
      | rating      | 5.0                   |
    Then the review should be updated with success

  Scenario: Delete an existing product review
    Given Ana is logged on the multibags application
      | email    | o181804@g.unicamp.br |
      | password | aA#123456789         |
    And she has created a review for product 3
      | language    | en                        |
      | description | Great product             |
      | rating      | 4.5                       |
    When she deletes her review for product 3
    Then the review should be deleted with success

  Scenario: Prevent duplicate review for the same product
    Given Joao is logged on the multibags application
      | email    | o181804@g.unicamp.br |
      | password | aA#123456789         |
    And he has created a review for product 4
      | language    | pt                   |
      | description | Bom produto          |
      | rating      | 4.0                  |
    When he tries to create another review for product 4
      | language    | pt                         |
      | description | Tentando novamente         |
      | rating      | 5.0                        |
    Then he should receive an error message saying he already evaluated the product

