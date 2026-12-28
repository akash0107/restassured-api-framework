package com.akashdebnath.api.tests.pet;

import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.models.PetStatus;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Pets")
@Story("Search")
public class PetSearchTest extends BaseTest {

    private final List<Long> created = new ArrayList<>();

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        created.forEach(petApi::delete);
        created.clear();
    }

    @DataProvider
    public Object[][] statuses() {
        return new Object[][]{{PetStatus.AVAILABLE}, {PetStatus.PENDING}, {PetStatus.SOLD}};
    }

    @Test(dataProvider = "statuses", groups = "regression",
            description = "findByStatus returns only pets with that status, including a new one")
    public void findByStatusReturnsOnlyMatchingPets(PetStatus status) {
        Pet pet = TestData.pet(status);
        petApi.create(pet).then().statusCode(200);
        created.add(pet.id());

        List<Pet> found = List.of(petApi.findByStatus(status).then().statusCode(200).extract().as(Pet[].class));

        assertThat(found).extracting(Pet::status).containsOnly(status);
        assertThat(found).extracting(Pet::id).contains(pet.id());
    }

    @Test(groups = "regression", description = "findByTags finds a pet by its unique tag")
    public void findByTagsFindsTaggedPet() {
        Pet pet = TestData.pet();
        petApi.create(pet).then().statusCode(200);
        created.add(pet.id());
        String tag = pet.tags().getFirst().name();

        List<Pet> found = List.of(petApi.findByTags(tag).then().statusCode(200).extract().as(Pet[].class));

        assertThat(found).extracting(Pet::id).containsExactly(pet.id());
    }
}
