package com.akashdebnath.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Settings come from {@code config.properties}, and any of them can be overridden with a
 * JVM system property, so CI can point the same suite at another environment:
 * {@code mvn test -Dbase.url=https://petstore3.swagger.io/api/v3}.
 */
public final class Config {

    private static final Properties PROPERTIES = load();

    private Config() {
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String apiKey() {
        return get("api.key");
    }

    public static boolean contractValidation() {
        return Boolean.parseBoolean(get("contract.validation"));
    }

    public static String openApiSpec() {
        return get("openapi.spec");
    }

    public static long maxResponseTimeMs() {
        return Long.parseLong(get("max.response.time.ms"));
    }

    private static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting: " + key);
        }
        return value.trim();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties not found on the classpath");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
