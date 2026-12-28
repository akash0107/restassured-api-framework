package com.akashdebnath.api.tests;

import com.akashdebnath.api.client.PetApi;
import com.akashdebnath.api.client.StoreApi;
import com.akashdebnath.api.client.UserApi;
import com.akashdebnath.api.config.Config;
import io.restassured.RestAssured;
import org.testng.SkipException;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;
import java.time.Instant;

public abstract class BaseTest {

    protected final PetApi petApi = new PetApi();
    protected final StoreApi storeApi = new StoreApi();
    protected final UserApi userApi = new UserApi();

    /**
     * Waits for the API to answer before any test runs, so a server that is still starting
     * shows up as one clear message instead of dozens of connection errors.
     */
    @BeforeSuite(alwaysRun = true)
    public void waitForApi() throws InterruptedException {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        Instant deadline = Instant.now().plus(Duration.ofSeconds(60));
        while (Instant.now().isBefore(deadline)) {
            try {
                if (RestAssured.given().baseUri(Config.baseUrl()).get("/store/inventory").statusCode() == 200) {
                    return;
                }
            } catch (Exception notUpYet) {
                // keep waiting
            }
            Thread.sleep(2_000);
        }
        throw new SkipException("API not reachable at " + Config.baseUrl());
    }
}
