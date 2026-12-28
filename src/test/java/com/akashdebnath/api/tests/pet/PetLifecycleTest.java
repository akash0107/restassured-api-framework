package com.akashdebnath.api.tests.pet;

import com.akashdebnath.api.data.TestData;
import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.models.PetStatus;
import com.akashdebnath.api.tests.BaseTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Feature("Pets")
public class PetLifecycleTest extends BaseTest {

    private final List<Long> created = new ArrayList<>();

    private Pet givenAPet(PetStatus status) {
        Pet pet = TestData.pet(status);
        petApi.create(pet).then().statusCode(200);
        created.add(pet.id());
        return pet;
    }

    @AfterMethod(alwaysRun = true)
    public void cleanUp() {
        created.forEach(petApi::delete);
        created.clear();
    }

    @Story("Create")
    @Test(groups = {"smoke", "regression"}, description = "A new pet is stored exactly as sent")
    public void createdPetCanBeReadBack() {
        Pet pet = TestData.pet();

        Pet echoed = petApi.create(pet).then().statusCode(200).extract().as(Pet.class);
        created.add(pet.id());

        assertThat(echoed).isEqualTo(pet);
        assertThat(petApi.get(pet.id()).then().statusCode(200).extract().as(Pet.class)).isEqualTo(pet);
    }

    @Story("Update")
    @Test(groups = "regression", description = "PUT replaces the pet's name and status")
    public void replacingPetUpdatesStoredFields() {
        Pet pet = givenAPet(PetStatus.AVAILABLE);
        Pet changed = pet.withName(pet.name() + " Jr.").withStatus(PetStatus.PENDING);

        petApi.update(changed).then().statusCode(200);

        assertThat(petApi.get(pet.id()).as(Pet.class)).isEqualTo(changed);
    }

    @Story("Update")
    @Test(groups = "regression", description = "Form update changes only name and status")
    public void formUpdateChangesNameAndStatus() {
        Pet pet = givenAPet(PetStatus.AVAILABLE);

        petApi.updateWithForm(pet.id(), "Biscuit", PetStatus.SOLD).then().statusCode(200);

        Pet stored = petApi.get(pet.id()).as(Pet.class);
        assertThat(stored.name()).isEqualTo("Biscuit");
        assertThat(stored.status()).isEqualTo(PetStatus.SOLD);
        assertThat(stored)
                .usingRecursiveComparison()
                .ignoringFields("name", "status")
                .isEqualTo(pet);
    }

    @Story("Delete")
    @Test(groups = {"smoke", "regression"}, description = "A deleted pet can no longer be fetched")
    public void deletedPetIsGone() {
        Pet pet = TestData.pet();
        petApi.create(pet).then().statusCode(200);

        petApi.delete(pet.id()).then().statusCode(200);

        petApi.get(pet.id()).then().statusCode(404);
    }
}
