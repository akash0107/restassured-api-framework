package com.akashdebnath.api.tests.user;

import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.User;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Users")
public class UserLifecycleTest extends BaseTest {

    @Story("Account lifecycle")
    @Test(groups = {"smoke", "regression"}, description = "Create, read, update and delete one user")
    public void userLifecycle() {
        User user = TestData.user();

        userApi.create(user).then().statusCode(200);
        assertThat(userApi.get(user.username()).then().statusCode(200).extract().as(User.class)).isEqualTo(user);

        User updated = user.withEmail("updated." + user.email());
        userApi.update(user.username(), updated).then().statusCode(200);
        assertThat(userApi.get(user.username()).as(User.class)).isEqualTo(updated);

        userApi.delete(user.username()).then().statusCode(200);
        userApi.get(user.username()).then().statusCode(404);
    }

    @Story("Login")
    @Test(groups = "regression", description = "Login returns the rate-limit and session-expiry headers")
    public void loginReturnsSessionHeaders() {
        User user = TestData.user();
        userApi.create(user).then().statusCode(200);

        Response login = userApi.login(user.username(), user.password());

        login.then().statusCode(200);
        assertThat(login.header("X-Rate-Limit")).isNotBlank();
        assertThat(login.header("X-Expires-After")).isNotBlank();

        userApi.delete(user.username());
    }

    @Story("Bulk create")
    @Test(groups = "regression", description = "createWithList creates every user in the list")
    public void createWithListCreatesAll() {
        List<User> users = List.of(TestData.user(), TestData.user());

        userApi.createWithList(users).then().statusCode(200);

        for (User user : users) {
            assertThat(userApi.get(user.username()).then().statusCode(200).extract().as(User.class)).isEqualTo(user);
            userApi.delete(user.username());
        }
    }
}
