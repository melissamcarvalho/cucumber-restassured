package unicamp.br.inf321;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.json.JSONObject;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class ProductReviewStepDefinitions {

    private final CucumberWorld cucumberWorld;

    public ProductReviewStepDefinitions(CucumberWorld cucumberWorld) {
        this.cucumberWorld = cucumberWorld;
    }

    @When("she creates a review for product {int}")
    public void sheCreatesAReviewForProduct(Integer productId, Map<String, String> reviewData) {
        String token = cucumberWorld.getFromNotes("token");
        
        JSONObject requestBody = new JSONObject();
        requestBody.put("language", reviewData.get("language"));
        requestBody.put("description", reviewData.get("description"));
        requestBody.put("rating", Double.parseDouble(reviewData.get("rating")));
        
        // Store review data for later validation
        cucumberWorld.addToNotes("reviewLanguage", reviewData.get("language"));
        cucumberWorld.addToNotes("reviewDescription", reviewData.get("description"));
        cucumberWorld.addToNotes("reviewRating", Double.parseDouble(reviewData.get("rating")));
        cucumberWorld.addToNotes("productId", productId);
        
        cucumberWorld.setResponse(cucumberWorld.getRequest()
                .header("Authorization", "Bearer " + token)
                .body(requestBody.toString())
                .when().post("/api/v1/auth/products/" + productId + "/reviews"));
    }

    @Then("the review should be created with success")
    public void theReviewShouldBeCreatedWithSuccess() {
        String language = cucumberWorld.getFromNotes("reviewLanguage");
        String description = cucumberWorld.getFromNotes("reviewDescription");
        Double rating = cucumberWorld.getFromNotes("reviewRating");
        Integer productId = cucumberWorld.getFromNotes("productId");
        
        String reviewId = cucumberWorld.getResponse().then().log().all().assertThat()
                // validates status code
                .statusCode(HttpStatus.SC_OK)
                // validates JSON schema
                .body(matchesJsonSchemaInClasspath("unicamp/br/inf321/ProductReviewJsonSchema.json"))
                // assert response body contents
                .body("id", is(greaterThan(0)))
                .body("language", is(equalTo(language)))
                .body("description", is(equalTo(description)))
                .body("rating", is(equalTo(rating.floatValue())))
                .body("productId", is(equalTo(productId)))
                .body("customerId", is(greaterThan(0)))
                .extract().jsonPath().getString("id");
        
        cucumberWorld.addToNotes("reviewId", reviewId);
    }

    @When("he views all reviews for product {int}")
    public void heViewsAllReviewsForProduct(Integer productId) {
        cucumberWorld.setResponse(cucumberWorld.getRequest()
                .when().get("/api/v1/products/" + productId + "/reviews"));
    }

    @Then("he should see the list of reviews with success")
    public void heShouldSeeTheListOfReviewsWithSuccess() {
        cucumberWorld.getResponse().then().log().all().assertThat()
                // validates status code
                .statusCode(HttpStatus.SC_OK)
                // validates JSON schema
                .body(matchesJsonSchemaInClasspath("unicamp/br/inf321/ListProdutReviewsJsonSchema.json"))
                // assert response is an array
                .body("$", instanceOf(java.util.List.class));
    }

    @And("he has created a review for product {int}")
    public void heHasCreatedAReviewForProduct(Integer productId, Map<String, String> reviewData) {
        // First delete any existing review for this product
        String token = cucumberWorld.getFromNotes("token");
        String reviewId = cucumberWorld.getFromNotes("reviewId");
        
        // Try to delete existing review (if any) - using review ID if available
        if (reviewId != null) {
            Integer oldProductId = cucumberWorld.getFromNotes("productId");
            if (oldProductId != null) {
                cucumberWorld.setResponse(cucumberWorld.getRequest()
                        .header("Authorization", "Bearer " + token)
                        .when().delete("/api/v1/auth/products/" + oldProductId + "/reviews/" + reviewId));
            }
        }
        
        // Now create the review
        sheCreatesAReviewForProduct(productId, reviewData);
        theReviewShouldBeCreatedWithSuccess();
    }

    @And("she has created a review for product {int}")
    public void sheHasCreatedAReviewForProduct(Integer productId, Map<String, String> reviewData) {
        heHasCreatedAReviewForProduct(productId, reviewData);
    }

    @When("he updates his review for product {int}")
    public void heUpdatesHisReviewForProduct(Integer productId, Map<String, String> reviewData) {
        String token = cucumberWorld.getFromNotes("token");
        String reviewId = cucumberWorld.getFromNotes("reviewId");
        
        JSONObject requestBody = new JSONObject();
        requestBody.put("id", Integer.parseInt(reviewId));
        requestBody.put("language", reviewData.get("language"));
        requestBody.put("description", reviewData.get("description"));
        requestBody.put("rating", Double.parseDouble(reviewData.get("rating")));
        
        // Store updated review data for validation
        cucumberWorld.addToNotes("reviewLanguage", reviewData.get("language"));
        cucumberWorld.addToNotes("reviewDescription", reviewData.get("description"));
        cucumberWorld.addToNotes("reviewRating", Double.parseDouble(reviewData.get("rating")));
        cucumberWorld.addToNotes("productId", productId);
        
        cucumberWorld.setResponse(cucumberWorld.getRequest()
                .header("Authorization", "Bearer " + token)
                .body(requestBody.toString())
                .when().put("/api/v1/auth/products/" + productId + "/reviews/" + reviewId));
    }

    @Then("the review should be updated with success")
    public void theReviewShouldBeUpdatedWithSuccess() {
        String language = cucumberWorld.getFromNotes("reviewLanguage");
        String description = cucumberWorld.getFromNotes("reviewDescription");
        Double rating = cucumberWorld.getFromNotes("reviewRating");
        Integer productId = cucumberWorld.getFromNotes("productId");
        String reviewId = cucumberWorld.getFromNotes("reviewId");
        
        // This test should capture the bug in the update API
        // The update API is expected to have a bug, so we document what we expect vs what might happen
        try {
            cucumberWorld.getResponse().then().log().all().assertThat()
                    // validates status code
                    .statusCode(HttpStatus.SC_OK)
                    // validates JSON schema
                    .body(matchesJsonSchemaInClasspath("unicamp/br/inf321/ProductReviewJsonSchema.json"))
                    // assert response body contents
                    .body("id", is(equalTo(Integer.parseInt(reviewId))))
                    .body("language", is(equalTo(language)))
                    .body("description", is(equalTo(description)))
                    .body("rating", is(equalTo(rating.floatValue())))
                    .body("productId", is(equalTo(productId)))
                    .body("customerId", is(greaterThan(0)));
        } catch (AssertionError e) {
            // Capture the bug: log the error for documentation purposes
            System.err.println("BUG DETECTED in update review API: " + e.getMessage());
            throw e; // Re-throw to fail the test and document the bug
        }
    }

    @When("she deletes her review for product {int}")
    public void sheDeletesHerReviewForProduct(Integer productId) {
        String token = cucumberWorld.getFromNotes("token");
        String reviewId = cucumberWorld.getFromNotes("reviewId");
        
        cucumberWorld.setResponse(cucumberWorld.getRequest()
                .header("Authorization", "Bearer " + token)
                .when().delete("/api/v1/auth/products/" + productId + "/reviews/" + reviewId));
    }

    @Then("the review should be deleted with success")
    public void theReviewShouldBeDeletedWithSuccess() {
        // For delete operations, only status code is validated (no response body)
        cucumberWorld.getResponse().then().log().all().assertThat()
                .statusCode(HttpStatus.SC_OK);
    }

    @When("he tries to create another review for product {int}")
    public void heTriesToCreateAnotherReviewForProduct(Integer productId, Map<String, String> reviewData) {
        sheCreatesAReviewForProduct(productId, reviewData);
    }

    @Then("he should receive an error message saying he already evaluated the product")
    public void heShouldReceiveAnErrorMessageSayingHeAlreadyEvaluatedTheProduct() {
        cucumberWorld.getResponse().then().log().all().assertThat()
                // validates status code
                .statusCode(HttpStatus.SC_BAD_REQUEST)
                // validates JSON schema for error response
                .body(matchesJsonSchemaInClasspath("unicamp/br/inf321/ErrorJsonSchema.json"))
                // validates error message
                .body("message", containsString("You have evaluated this product"));
    }

}
