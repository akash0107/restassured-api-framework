package com.akashdebnath.api.tests.store;

import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.Order;
import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.common.mapper.TypeRef;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Store")
public class StoreOrderTest extends BaseTest {

    private Pet pet;

    @BeforeClass(alwaysRun = true)
    public void createPetToOrder() {
        pet = TestData.pet();
        petApi.create(pet).then().statusCode(200);
    }

    @AfterClass(alwaysRun = true)
    public void removePet() {
        petApi.delete(pet.id());
    }

    @Story("Orders")
    @Test(groups = {"smoke", "regression"}, description = "A placed order is stored and can be fetched")
    public void placedOrderCanBeFetched() {
        Order order = TestData.order(pet.id());

        Order placed = storeApi.placeOrder(order).then().statusCode(200).extract().as(Order.class);

        assertThat(placed).isEqualTo(order);
        assertThat(storeApi.getOrder(order.id()).then().statusCode(200).extract().as(Order.class)).isEqualTo(order);

        storeApi.deleteOrder(order.id());
    }

    @Story("Orders")
    @Test(groups = "regression", description = "A deleted order can no longer be fetched")
    public void deletedOrderIsGone() {
        Order order = TestData.order(pet.id());
        storeApi.placeOrder(order).then().statusCode(200);

        storeApi.deleteOrder(order.id()).then().statusCode(200);

        storeApi.getOrder(order.id()).then().statusCode(404);
    }

    @Story("Inventory")
    @Test(groups = "regression", description = "Inventory reports a non-negative count per status")
    public void inventoryCountsAreNonNegative() {
        Map<String, Integer> inventory = storeApi.inventory().then().statusCode(200)
                .extract().as(new TypeRef<Map<String, Integer>>() { });

        assertThat(inventory).isNotEmpty();
        assertThat(inventory.values()).allSatisfy(count -> assertThat(count).isNotNegative());
    }
}
