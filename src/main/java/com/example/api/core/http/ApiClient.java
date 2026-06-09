package com.example.api.core.http;

import com.example.api.core.config.Configuration;
import com.example.api.core.json.JsonMapper;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPatch;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.net.URIBuilder;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Thin, reusable HTTP client built on Apache HttpClient 5. This is the lowest layer of
 * the framework: it knows how to send requests and turn raw HTTP responses into
 * {@link ApiResponse} objects, but knows nothing about posts, comments or assertions.
 *
 * <p>A single underlying {@link CloseableHttpClient} (with a connection pool) is shared
 * across the whole suite via {@link #instance()} and closed automatically on JVM exit.</p>
 */
public final class ApiClient {

    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);

    private static volatile ApiClient instance;

    private final String baseUri;
    private final CloseableHttpClient httpClient;

    private ApiClient() {
        this.baseUri = Configuration.baseUri();
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(Configuration.connectTimeoutSeconds()))
                .setResponseTimeout(Timeout.ofSeconds(Configuration.responseTimeoutSeconds()))
                .build();
        this.httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();
        Runtime.getRuntime().addShutdownHook(new Thread(this::close, "api-client-shutdown"));
        log.info("ApiClient initialised against {}", baseUri);
    }

    /** Lazily-created, thread-safe singleton shared by all domain services. */
    public static ApiClient instance() {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    instance = new ApiClient();
                }
            }
        }
        return instance;
    }

    public ApiResponse get(String path) {
        return get(path, Map.of());
    }

    public ApiResponse get(String path, Map<String, String> queryParams) {
        return execute(new HttpGet(buildUri(path, queryParams)));
    }

    public ApiResponse post(String path, Object body) {
        return execute(withJsonBody(new HttpPost(buildUri(path, Map.of())), body));
    }

    public ApiResponse put(String path, Object body) {
        return execute(withJsonBody(new HttpPut(buildUri(path, Map.of())), body));
    }

    public ApiResponse patch(String path, Object body) {
        return execute(withJsonBody(new HttpPatch(buildUri(path, Map.of())), body));
    }

    public ApiResponse delete(String path) {
        return execute(new HttpDelete(buildUri(path, Map.of())));
    }

    private ApiResponse execute(ClassicHttpRequest request) {
        HttpClientResponseHandler<ApiResponse> handler = response -> {
            int status = response.getCode();
            HttpEntity entity = response.getEntity();
            String body = entity == null ? "" : EntityUtils.toString(entity, StandardCharsets.UTF_8);
            Map<String, String> headers = new HashMap<>();
            for (Header header : response.getHeaders()) {
                headers.put(header.getName().toLowerCase(Locale.ROOT), header.getValue());
            }
            return new ApiResponse(status, body, headers);
        };
        try {
            ApiResponse apiResponse = httpClient.execute(request, handler);
            log.info("{} {} -> {}", request.getMethod(), safeUri(request), apiResponse.statusCode());
            return apiResponse;
        } catch (IOException e) {
            throw new ApiException(request.getMethod() + " " + safeUri(request) + " failed", e);
        }
    }

    private HttpUriRequestBase withJsonBody(HttpUriRequestBase request, Object body) {
        request.setEntity(new StringEntity(JsonMapper.toJson(body), ContentType.APPLICATION_JSON));
        return request;
    }

    private URI buildUri(String path, Map<String, String> queryParams) {
        try {
            URIBuilder builder = new URIBuilder(baseUri + path);
            queryParams.forEach(builder::addParameter);
            return builder.build();
        } catch (URISyntaxException e) {
            throw new ApiException("Invalid URI for path: " + path, e);
        }
    }

    private static String safeUri(ClassicHttpRequest request) {
        try {
            return request.getUri().toString();
        } catch (URISyntaxException e) {
            return "<unknown-uri>";
        }
    }

    private void close() {
        try {
            httpClient.close();
        } catch (IOException e) {
            log.warn("Failed to close HttpClient cleanly", e);
        }
    }
}
