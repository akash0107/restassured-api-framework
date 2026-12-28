package com.akashdebnath.api.client;

import com.akashdebnath.api.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public final class UserApi {

    @Step("Create user {user.username}")
    public Response create(User user) {
        return given(Specs.api()).body(user).post("/user");
    }

    @Step("Create several users in one call")
    public Response createWithList(List<User> users) {
        return given(Specs.api()).body(users).post("/user/createWithList");
    }

    @Step("Get user {username}")
    public Response get(String username) {
        return given(Specs.api()).pathParam("username", username).get("/user/{username}");
    }

    @Step("Update user {username}")
    public Response update(String username, User user) {
        return given(Specs.api()).pathParam("username", username).body(user).put("/user/{username}");
    }

    @Step("Delete user {username}")
    public Response delete(String username) {
        return given(Specs.api()).pathParam("username", username).delete("/user/{username}");
    }

    @Step("Log in as {username}")
    public Response login(String username, String password) {
        return given(Specs.api())
                .queryParam("username", username)
                .queryParam("password", password)
                .get("/user/login");
    }
}
