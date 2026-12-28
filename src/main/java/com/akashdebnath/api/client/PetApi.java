package com.akashdebnath.api.client;

import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.models.PetStatus;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Arrays;

import static io.restassured.RestAssured.given;

/** Service object for /pet. Methods return the raw Response so tests decide what to assert. */
public final class PetApi {

    @Step("Create pet {pet.name}")
    public Response create(Pet pet) {
        return given(Specs.api()).body(pet).post("/pet");
    }

    @Step("Get pet {id}")
    public Response get(long id) {
        return given(Specs.api()).pathParam("id", id).get("/pet/{id}");
    }

    @Step("Replace pet {pet.id}")
    public Response update(Pet pet) {
        return given(Specs.api()).body(pet).put("/pet");
    }

    @Step("Update pet {id} with form fields")
    public Response updateWithForm(long id, String name, PetStatus status) {
        return given(Specs.api())
                .pathParam("id", id)
                .queryParam("name", name)
                .queryParam("status", status.value())
                .post("/pet/{id}");
    }

    @Step("Delete pet {id}")
    public Response delete(long id) {
        return given(Specs.api()).pathParam("id", id).delete("/pet/{id}");
    }

    @Step("Find pets by status {statuses}")
    public Response findByStatus(PetStatus... statuses) {
        return given(Specs.api())
                .queryParam("status", Arrays.stream(statuses).map(PetStatus::value).toArray())
                .get("/pet/findByStatus");
    }

    @Step("Find pets by tags {tags}")
    public Response findByTags(String... tags) {
        return given(Specs.api()).queryParam("tags", (Object[]) tags).get("/pet/findByTags");
    }
}
