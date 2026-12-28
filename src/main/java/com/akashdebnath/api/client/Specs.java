package com.akashdebnath.api.client;

import com.akashdebnath.api.config.Config;
import com.atlassian.oai.validator.OpenApiInteractionValidator;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;
import com.atlassian.oai.validator.whitelist.ValidationErrorsWhitelist;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.Objects;

import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.allOf;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.anyOf;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.messageHasKey;
import static com.atlassian.oai.validator.whitelist.rule.WhitelistRules.pathContains;

/**
 * The single place where requests are configured. Services never build a spec by hand,
 * so logging, reporting and contract checks apply to every call without anyone remembering to add them.
 */
public final class Specs {

    private static final String SPEC_URL = Objects.requireNonNull(
            Specs.class.getClassLoader().getResource(Config.openApiSpec()),
            "OpenAPI spec not found: " + Config.openApiSpec()).toString();

    /**
     * Known gaps between the server and its own OpenAPI document. Each is named after the defect
     * it belongs to, tolerated here so it doesn't hide new problems, and pinned in KnownDefectsTest.
     */
    private static final ValidationErrorsWhitelist KNOWN_CONTRACT_DEFECTS = ValidationErrorsWhitelist.create()
            .withRule("CONTRACT-01: plain-text bodies on responses the contract declares empty",
                    messageHasKey("validation.response.body.unexpected"))
            .withRule("CONTRACT-02: /user/login answers with plain text and a non-RFC 3339 expiry header",
                    allOf(pathContains("/user/login"),
                            anyOf(messageHasKey("validation.response.body.schema.invalidJson"),
                                    messageHasKey("validation.response.header.schema.format.date-time"))))
            .withRule("CONTRACT-03: /user/createWithList returns an array where the contract promises one user",
                    allOf(pathContains("/user/createWithList"), messageHasKey("validation.response.body.schema.type")));

    // Parsing the OpenAPI document is slow, so each validator is built once per run.
    private static final OpenApiValidationFilter CONTRACT = new OpenApiValidationFilter(
            OpenApiInteractionValidator.createForSpecificationUrl(SPEC_URL)
                    .withWhitelist(KNOWN_CONTRACT_DEFECTS)
                    .build());

    private static final OpenApiValidationFilter STRICT_CONTRACT = new OpenApiValidationFilter(
            OpenApiInteractionValidator.createForSpecificationUrl(SPEC_URL).build());

    private Specs() {
    }

    /** Valid traffic: every request and response must match the OpenAPI contract. */
    public static RequestSpecification api() {
        RequestSpecBuilder builder = base();
        if (Config.contractValidation()) {
            builder.addFilter(CONTRACT);
        }
        return builder.build();
    }

    /** The contract with no tolerated defects. Used only to prove those defects still exist. */
    public static RequestSpecification apiStrictContract() {
        return base().addFilter(STRICT_CONTRACT).build();
    }

    /**
     * Deliberately invalid traffic for negative tests. The contract filter would reject
     * these requests before they reach the server, which is not what those tests are about.
     */
    public static RequestSpecification apiWithoutContract() {
        return base().build();
    }

    private static RequestSpecBuilder base() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new ResponseTimeFilter(Config.maxResponseTimeMs()))
                .addFilter(new AllureRestAssured())
                .log(LogDetail.METHOD)
                .log(LogDetail.URI);
    }
}
