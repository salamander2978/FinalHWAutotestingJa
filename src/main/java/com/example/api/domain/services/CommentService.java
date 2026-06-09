package com.example.api.domain.services;

import com.example.api.core.Endpoints;
import com.example.api.core.http.ApiClient;
import com.example.api.core.http.ApiResponse;

import java.util.Map;

/**
 * Domain service for the {@code /comments} resource, including the filtered
 * {@code /comments?postId=} query the JSONPlaceholder Routes section advertises.
 */
public class CommentService {

    private final ApiClient client;

    public CommentService() {
        this(ApiClient.instance());
    }

    public CommentService(ApiClient client) {
        this.client = client;
    }

    /** GET /comments */
    public ApiResponse getAll() {
        return client.get(Endpoints.COMMENTS);
    }

    /** GET /comments/{id} */
    public ApiResponse getById(int id) {
        return client.get(Endpoints.commentById(id));
    }

    /** GET /comments?postId={postId} */
    public ApiResponse getByPostId(int postId) {
        return client.get(Endpoints.COMMENTS, Map.of("postId", String.valueOf(postId)));
    }
}
