package com.akashdebnath.api.tests.pet;

import com.akashdebnath.api.client.Specs;
import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.ApiError;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Feature("Pets")
@Story("Input validation")
public class PetNegativeTest extends BaseTest {

    @Test(groups = "regression", description = "An unknown pet id returns 404")
    public void unknownPetReturns404() {
        petApi.get(TestData.uniqueId()).then().statusCode(404);
    }

    @Test(groups = "regression", description = "A non-numeric pet id is rejected with 400")
    public void nonNumericIdIsRejected() {
        ApiError error = given(Specs.apiWithoutContract()).get("/pet/not-a-number")
                .then().statusCode(400).extract().as(ApiError.class);

        assertThat(error.message()).contains("not-a-number");
    }

    @Test(groups = "regression", description = "An unsupported status filter is rejected with a helpful message")
    public void unknownStatusFilterIsRejected() {
        ApiError error = given(Specs.apiWithoutContract()).queryParam("status", "lost").get("/pet/findByStatus")
                .then().statusCode(400).extract().as(ApiError.class);

        assertThat(error.message()).contains("lost").contains("available");
    }

    @Test(groups = "regression", description = "A pet whose id is not a number is rejected with 400")
    public void wrongFieldTypeIsRejected() {
        given(Specs.apiWithoutContract())
                .body("{\"id\":\"abc\",\"name\":\"Rex\",\"photoUrls\":[]}")
                .post("/pet")
                .then().statusCode(400);
    }

    @Test(groups = "regression", description = "Malformed JSON is rejected with 400")
    public void malformedJsonIsRejected() {
        given(Specs.apiWithoutContract()).body("{\"name\": \"Rex\", ").post("/pet").then().statusCode(400);
    }
}
