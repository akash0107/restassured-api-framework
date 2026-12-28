# REST Assured API Framework

[![API tests](https://github.com/akash0107/restassured-api-framework/actions/workflows/api-tests.yml/badge.svg)](https://github.com/akash0107/restassured-api-framework/actions/workflows/api-tests.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-7-4CAF50)
![TestNG](https://img.shields.io/badge/TestNG-7-FF7F00)
![Allure](https://img.shields.io/badge/report-Allure-6E3FF3)

A Java API test framework for the [Swagger Petstore](https://petstore3.swagger.io) (OpenAPI 3), built with REST Assured, TestNG and Allure. Every request and response in the suite is validated against the API's own OpenAPI contract, which is how it found seven defects in a widely used practice API.

## What this repo shows

| Area | How it's done |
| --- | --- |
| **Contract testing** | An OpenAPI validation filter checks every request and response against `petstore-v3.yaml`, with no per-test effort |
| **Clean layers** | Config → request specs → service objects (`PetApi`, `StoreApi`, `UserApi`) → tests; tests never build HTTP calls by hand |
| **Modern Java models** | Immutable Java 21 records with value equality, so a whole object is compared in one assertion |
| **Test data** | Datafaker builds realistic pets, orders and users with random high-range ids, so parallel and shared runs never collide |
| **Independent tests** | Every test creates and cleans up its own data, so classes run in parallel (4 threads) |
| **Readable assertions** | AssertJ, including recursive comparison that ignores only the fields a test changed |
| **Non-functional** | A response-time filter fails any call over the configured budget and names it |
| **Defect tracking** | Known defects are pinned as tests; tolerated contract gaps are named rules, not silent ignores |
| **Reporting** | Allure report with steps, request and response bodies per test |
| **CI** | GitHub Actions runs against a Petstore service container on every push, and against the public API nightly |

## Coverage

26 tests: 19 functional and 7 pinned defects.

| Class | Tests | Covers |
| --- | :-: | --- |
| `PetLifecycleTest` | 4 | Create and read back, replace with PUT, form update, delete |
| `PetSearchTest` | 4 | `findByStatus` for each status (data provider), `findByTags` |
| `PetNegativeTest` | 5 | Unknown id, non-numeric id, invalid status filter, wrong field type, malformed JSON |
| `StoreOrderTest` | 3 | Place and fetch an order, delete an order, inventory counts |
| `UserLifecycleTest` | 3 | Full user CRUD, login session headers, bulk create |
| `KnownDefectsTest` | 7 | The defects below |

Groups: `smoke` (4 critical-path tests), `regression`, `known-defect`.

## Defects found

| Id | What happens | Expected |
| --- | --- | --- |
| DEF-01 | Creating a pet without an `id` returns 500, though `id` is optional in the contract | Server assigns an id, or 400 |
| DEF-02 | Deleting a pet that doesn't exist returns 200 "Pet deleted" | 404 |
| DEF-03 | `/store/inventory` works without the `api_key` the contract requires | 401 |
| DEF-04 | A pet without the required `name` and `photoUrls` is accepted | 400 |
| CONTRACT-01 | DELETE responses and 404s carry plain-text bodies the contract declares empty | Empty body, as documented |
| CONTRACT-02 | `/user/login` returns plain text, and `X-Expires-After` isn't an RFC 3339 date-time | A JSON string and a valid date-time |
| CONTRACT-03 | `/user/createWithList` returns an array; the contract promises a single user | Match the contract, or fix the contract |

Contract defects are tolerated in normal runs through named whitelist rules in `Specs.java`, so they don't hide new problems. `KnownDefectsTest` runs the same calls against the strict contract to prove each gap still exists. When the API is fixed, that test fails: delete the rule and flip the test.

## Architecture

```mermaid
flowchart LR
  T[TestNG tests] --> S[Service objects<br/>PetApi · StoreApi · UserApi]
  S --> R[Specs<br/>base URL · JSON · filters]
  R --> F1[OpenAPI contract filter]
  R --> F2[Response-time filter]
  R --> F3[Allure filter]
  F1 --> A[(Petstore API)]
  D[TestData<br/>Datafaker] --> T
  M[Java records] --- S
```

```
src
├── main/java/com/akashdebnath/api
│   ├── config/Config.java          config.properties, overridable with -D flags
│   ├── client/Specs.java           Request specs, contract filter, named defect rules
│   ├── client/ResponseTimeFilter   Per-call response-time budget
│   ├── client/*Api.java            One service object per resource
│   ├── models/                     Java records: Pet, Order, User, ...
│   └── data/TestData.java          Datafaker-based builders
└── test
    ├── java/.../tests              Tests by resource, plus defects/
    └── resources/openapi           The OpenAPI document the suite validates against
```

## Design decisions

- **The contract is checked on every call, not in a separate suite.** A dedicated contract test only covers the calls someone remembered to write. A filter covers every call the suite makes, for free.
- **Negative tests bypass the contract filter on purpose.** The filter rejects invalid requests before they're sent, so tests that send bad input use `Specs.apiWithoutContract()` to check what the server does.
- **Service objects return `Response`, tests decide what to assert.** Status checks stay visible in the test, and a negative test can use the same method as a positive one.
- **Records over Lombok.** Java 21 records give immutability, `equals` and `toString` with no annotation processor.
- **Random high-range ids.** The public Petstore is shared, so sequential ids would collide with other users' data.
- **Surefire 3.5.x.** It's the last line that runs TestNG suite XML files natively, and suite files are how most TestNG teams organise runs.

## Run it

Requires Java 21 and Maven.

Start a local Petstore, either with Docker:

```bash
docker run -d -p 8080:8080 swaggerapi/petstore3:unstable
```

or from source:

```bash
git clone https://github.com/swagger-api/swagger-petstore && cd swagger-petstore
mvn package jetty:run
```

Then:

```bash
mvn test                                            # full suite against localhost:8080
mvn test -DsuiteXmlFile=testng-smoke.xml            # smoke only
mvn test -Dbase.url=https://petstore3.swagger.io/api/v3 -Dmax.response.time.ms=5000
mvn allure:serve                                    # open the Allure report
```

All settings in `src/main/resources/config.properties` can be overridden with `-D`.

---

Built by [Akash Debnath](https://akashdebnath.in), Senior SDET.
