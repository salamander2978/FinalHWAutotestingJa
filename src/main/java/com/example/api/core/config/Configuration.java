package com.example.api.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Loads framework configuration from {@code config.properties} on the classpath.
 *
 * <p>Every property can be overridden at runtime via a JVM system property of the
 * same name (e.g. {@code -Dbase.uri=http://localhost:3000}), which makes the suite
 * easy to point at a different environment without touching the code.</p>
 */
public final class Configuration {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = load();

    private Configuration() {
    }

    /** Base URI of the service under test, without a trailing slash. */
    public static String baseUri() {
        return stripTrailingSlash(require("base.uri"));
    }

    public static int connectTimeoutSeconds() {
        return Integer.parseInt(get("timeout.connect.seconds", "10"));
    }

    public static int responseTimeoutSeconds() {
        return Integer.parseInt(get("timeout.response.seconds", "15"));
    }

    /** Returns the value of {@code key}, preferring a system property over the file. */
    public static String get(String key, String defaultValue) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }
        return PROPERTIES.getProperty(key, defaultValue);
    }

    private static String require(String key) {
        String value = get(key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration property: " + key);
        }
        return value;
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Configuration.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Could not find " + CONFIG_FILE + " on the classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load " + CONFIG_FILE, e);
        }
        return properties;
    }

    private static String stripTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }
}
