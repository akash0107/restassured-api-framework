package com.akashdebnath.api.data;

import com.akashdebnath.api.models.Category;
import com.akashdebnath.api.models.Order;
import com.akashdebnath.api.models.Pet;
import com.akashdebnath.api.models.PetStatus;
import com.akashdebnath.api.models.Tag;
import com.akashdebnath.api.models.User;
import net.datafaker.Faker;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds realistic, unique test data. Ids are random in a high range so parallel runs,
 * and other people using a shared server, never collide with each other.
 */
public final class TestData {

    private static final Faker FAKER = new Faker();
    private static final DateTimeFormatter SHIP_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx");

    private TestData() {
    }

    public static long uniqueId() {
        return ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_000_000_000L);
    }

    public static Pet pet() {
        return pet(PetStatus.AVAILABLE);
    }

    public static Pet pet(PetStatus status) {
        return new Pet(
                uniqueId(),
                FAKER.dog().name(),
                new Category(1L, "Dogs"),
                List.of("https://example.com/photos/" + FAKER.internet().uuid() + ".jpg"),
                List.of(new Tag(uniqueId(), "tag-" + FAKER.internet().uuid().substring(0, 8))),
                status);
    }

    public static Order order(long petId) {
        String shipDate = OffsetDateTime.now(ZoneOffset.UTC).plusDays(3).truncatedTo(ChronoUnit.MILLIS).format(SHIP_DATE);
        return new Order(uniqueId(), petId, FAKER.number().numberBetween(1, 5), shipDate, "placed", false);
    }

    public static User user() {
        String first = FAKER.name().firstName();
        String last = FAKER.name().lastName();
        return new User(
                uniqueId(),
                "qa_" + FAKER.internet().uuid().substring(0, 12),
                first,
                last,
                FAKER.internet().emailAddress(first.toLowerCase() + "." + last.toLowerCase()),
                FAKER.credentials().password(12, 20),
                FAKER.phoneNumber().cellPhone(),
                1);
    }
}
