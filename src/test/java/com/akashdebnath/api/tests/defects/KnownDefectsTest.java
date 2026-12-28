package com.akashdebnath.api.tests.defects;

import com.akashdebnath.api.client.Specs;
import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.models.User;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Defects found while building this suite. Each test pins today's wrong behaviour, so it
 * passes now and fails the day the API is fixed. When that happens, flip the test to the
 * correct expectation and, for contract defects, delete the matching rule in Specs.
 */
@Feature("Known defects")
public class KnownDefectsTest extends BaseTest {

    @Issue("DEF-01")
    @Test(groups = "known-defect",
            description = "DEF-01: creating a pet without an id causes a 500 (id is optional in the contract)")
    public void petWithoutIdCausesServerError() {
        given(Specs.apiWithoutContract())
                .body("{\"name\": \"NoId\", \"photoUrls\": [\"https://example.com/p.jpg\"]}")
                .post("/pet")
                .then().statusCode(500);
    }

    @Issue("DEF-02")
    @Test(groups = "known-defect",
            description = "DEF-02: deleting a pet that does not exist returns 200 (should be 404)")
    public void deletingUnknownPetReportsSuccess() {
        given(Specs.apiWithoutContract())
                .pathParam("id", TestData.uniqueId())
                .delete("/pet/{id}")
                .then().statusCode(200);
    }

    @Issue("DEF-03")
    @Test(groups = "known-defect",
            description = "DEF-03: inventory is served without the api_key the contract requires (should be 401)")
    public void inventoryIgnoresMissingApiKey() {
        given(Specs.apiWithoutContract()).get("/store/inventory").then().statusCode(200);
    }

    @Issue("DEF-04")
    @Test(groups = "known-defect",
            description = "DEF-04: a pet missing the required name and photoUrls is accepted (should be 400)")
    public void requiredPetFieldsAreNotEnforced() {
        long id = TestData.uniqueId();
        given(Specs.apiWithoutContract())
                .body("{\"id\": %d}".formatted(id))
                .post("/pet")
                .then().statusCode(200);
        petApi.delete(id);
    }

    @Issue("CONTRACT-01")
    @Test(groups = "known-defect",
            description = "CONTRACT-01: DELETE /pet answers with a text body the contract declares empty")
    public void deleteReturnsUndocumentedBody() {
        Pet pet = TestData.pet();
        petApi.create(pet).then().statusCode(200);

        assertThatThrownBy(() -> given(Specs.apiStrictContract()).pathParam("id", pet.id()).delete("/pet/{id}"))
                .hasMessageContaining("validation.response.body.unexpected");
    }

    @Issue("CONTRACT-02")
    @Test(groups = "known-defect",
            description = "CONTRACT-02: /user/login answers with plain text instead of a JSON string")
    public void loginBreaksItsContract() {
        User user = TestData.user();
        userApi.create(user).then().statusCode(200);

        assertThatThrownBy(() -> given(Specs.apiStrictContract())
                .queryParam("username", user.username())
                .queryParam("password", user.password())
                .get("/user/login"))
                .hasMessageContaining("validation.response.body.schema.invalidJson")
                .hasMessageContaining("validation.response.header.schema.format.date-time");

        userApi.delete(user.username());
    }

    @Issue("CONTRACT-03")
    @Test(groups = "known-defect",
            description = "CONTRACT-03: /user/createWithList returns an array where the contract promises one user")
    public void createWithListBreaksItsContract() {
        User user = TestData.user();

        assertThatThrownBy(() -> given(Specs.apiStrictContract()).body(List.of(user)).post("/user/createWithList"))
                .hasMessageContaining("validation.response.body.schema.type");

        userApi.delete(user.username());
    }
}
