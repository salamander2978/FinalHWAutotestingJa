package com.example.api.domain.services;

import com.example.api.core.Endpoints;
import com.example.api.core.http.ApiClient;
import com.example.api.core.http.ApiResponse;
import com.example.api.domain.models.Post;

/**
 * Domain service for the {@code /posts} resource. Exposes one method per operation and
 * hides the path/HTTP details behind intention-revealing names, so tests read like a
 * description of behaviour rather than a sequence of HTTP calls.
 */
public class PostService {

    private final ApiClient client;

    public PostService() {
        this(ApiClient.instance());
    }

    public PostService(ApiClient client) {
        this.client = client;
    }

    /** GET /posts */
    public ApiResponse getAll() {
        return client.get(Endpoints.POSTS);
    }

    /** GET /posts/{id} */
    public ApiResponse getById(int id) {
        return client.get(Endpoints.postById(id));
    }

    /** POST /posts */
    public ApiResponse create(Post post) {
        return client.post(Endpoints.POSTS, post);
    }

    /** PUT /posts/{id} */
    public ApiResponse update(int id, Post post) {
        return client.put(Endpoints.postById(id), post);
    }

    /** PATCH /posts/{id} */
    public ApiResponse patch(int id, Object partialBody) {
        return client.patch(Endpoints.postById(id), partialBody);
    }

    /** DELETE /posts/{id} */
    public ApiResponse delete(int id) {
        return client.delete(Endpoints.postById(id));
    }

    /** GET /posts/{id}/comments */
    public ApiResponse getComments(int postId) {
        return client.get(Endpoints.commentsForPost(postId));
    }
}
