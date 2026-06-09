package com.example.api.core.http;

import com.example.api.core.json.JsonMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

/**
 * Transport-agnostic view of an HTTP response. Holds the status code, raw body and
 * (lower-cased) headers, and offers convenience methods to interpret the body as a
 * domain model, a list of models or a raw JSON tree.
 *
 * <p>Keeping this type separate from the underlying HttpClient classes means the
 * domain and test layers never depend on the transport library directly.</p>
 */
public final class ApiResponse {

    private final int statusCode;
    private final String body;
    private final Map<String, String> headers;

    public ApiResponse(int statusCode, String body, Map<String, String> headers) {
        this.statusCode = statusCode;
        this.body = body == null ? "" : body;
        this.headers = Map.copyOf(headers);
    }

    public int statusCode() {
        return statusCode;
    }

    public String body() {
        return body;
    }

    /** Case-insensitive header lookup; returns {@code null} if absent. */
    public String header(String name) {
        return headers.get(name.toLowerCase());
    }

    public String contentType() {
        return header("content-type");
    }

    public boolean isJsonContentType() {
        String contentType = contentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }

    /** Deserialize the body into a single domain object. */
    public <T> T as(Class<T> type) {
        return JsonMapper.fromJson(body, type);
    }

    /** Deserialize the body into a list of domain objects. */
    public <T> List<T> asListOf(Class<T> elementType) {
        return JsonMapper.fromJsonArray(body, elementType);
    }

    /** Parse the body into a raw JSON tree (handy for schema validation / ad-hoc checks). */
    public JsonNode asJson() {
        return JsonMapper.toNode(body);
    }

    @Override
    public String toString() {
        return "ApiResponse{status=" + statusCode + ", body='" + preview() + "'}";
    }

    private String preview() {
        return body.length() <= 120 ? body : body.substring(0, 120) + "...";
    }
}
