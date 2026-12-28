package com.akashdebnath.api.client;

import com.akashdebnath.api.config.Config;
import com.akashdebnath.api.models.Order;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class StoreApi {

    @Step("Place order for pet {order.petId}")
    public Response placeOrder(Order order) {
        return given(Specs.api()).body(order).post("/store/order");
    }

    @Step("Get order {id}")
    public Response getOrder(long id) {
        return given(Specs.api()).pathParam("id", id).get("/store/order/{id}");
    }

    @Step("Delete order {id}")
    public Response deleteOrder(long id) {
        return given(Specs.api()).pathParam("id", id).delete("/store/order/{id}");
    }

    @Step("Get inventory")
    public Response inventory() {
        return given(Specs.api()).header("api_key", Config.apiKey()).get("/store/inventory");
    }
}
