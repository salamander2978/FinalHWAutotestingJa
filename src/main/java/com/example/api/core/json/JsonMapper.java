package com.example.api.core.json;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Central Jackson {@link ObjectMapper} configuration plus thin helpers used across the
 * framework. Keeping a single configured mapper avoids subtle differences between the
 * serialization done by the HTTP client and the deserialization done in assertions.
 */
public final class JsonMapper {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            // Responses may carry fields the models don't declare - never fail on those.
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            // Don't send nulls (e.g. omit "id" when creating a resource).
            .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private JsonMapper() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    public static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not serialize object to JSON: " + value, e);
        }
    }

    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not deserialize JSON to " + type.getSimpleName()
                    + ": " + preview(json), e);
        }
    }

    public static <T> List<T> fromJsonArray(String json, Class<T> elementType) {
        try {
            return MAPPER.readValue(json,
                    MAPPER.getTypeFactory().constructCollectionType(List.class, elementType));
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not deserialize JSON array of "
                    + elementType.getSimpleName() + ": " + preview(json), e);
        }
    }

    public static JsonNode toNode(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Could not parse JSON: " + preview(json), e);
        }
    }

    private static String preview(String json) {
        if (json == null) {
            return "null";
        }
        return json.length() <= 200 ? json : json.substring(0, 200) + "...";
    }
}
