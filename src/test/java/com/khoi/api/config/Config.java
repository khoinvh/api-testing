package com.khoi.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Reads settings for the selected environment (-Denv=..., default "restful-booker").
 * Lookup order for each key: JVM system property, then environment variable
 * (key upper-cased, dots to underscores: api.user -> API_USER), then config/&lt;env&gt;.properties.
 */
public final class Config {

    private static final String ENV = System.getProperty("env", "restful-booker");
    private static final Properties FILE = load(ENV);

    private Config() {
    }

    private static Properties load(String env) {
        Properties props = new Properties();
        String path = "/config/" + env + ".properties";
        try (InputStream in = Config.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Config file not found on classpath: " + path);
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return props;
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (value == null) {
            value = FILE.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting '" + key + "' for env '" + ENV
                    + "'. Set it in config/" + ENV + ".properties or as env var "
                    + key.toUpperCase().replace('.', '_'));
        }
        return value.trim();
    }

    public static String env() {
        return ENV;
    }

    public static String baseUrl() {
        return get("base.url");
    }

    public static String username() {
        return get("api.user");
    }

    public static String password() {
        return get("api.pass");
    }

    public static long maxResponseMs() {
        return Long.parseLong(get("max.response.ms"));
    }
}
