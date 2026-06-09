package com.example.api.core.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validates JSON payloads against Draft-07 JSON Schemas stored on the classpath
 * (see {@code src/test/resources/schemas}). This lets tests assert the full shape and
 * types of a response in one line, well beyond a simple status-code check.
 */
public final class SchemaValidator {

    private static final JsonSchemaFactory FACTORY =
            JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);

    private SchemaValidator() {
    }

    /**
     * Returns the set of validation problems found when checking {@code json} against
     * the schema at {@code schemaResource}. An empty set means the JSON is valid.
     */
    public static Set<ValidationMessage> validate(String schemaResource, JsonNode json) {
        return loadSchema(schemaResource).validate(json);
    }

    /**
     * Fails with a descriptive {@link AssertionError} if {@code json} does not conform
     * to the schema at {@code schemaResource}.
     */
    public static void assertValid(String schemaResource, JsonNode json) {
        Set<ValidationMessage> problems = validate(schemaResource, json);
        if (!problems.isEmpty()) {
            String details = problems.stream()
                    .map(ValidationMessage::getMessage)
                    .collect(Collectors.joining("\n  - ", "\n  - ", ""));
            throw new AssertionError("Response does not match schema '" + schemaResource + "':" + details);
        }
    }

    private static JsonSchema loadSchema(String schemaResource) {
        try (InputStream in = SchemaValidator.class.getClassLoader().getResourceAsStream(schemaResource)) {
            if (in == null) {
                throw new IllegalArgumentException("Schema not found on classpath: " + schemaResource);
            }
            return FACTORY.getSchema(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read schema: " + schemaResource, e);
        }
    }
}
