package com.example.api.core;

/**
 * Single source of truth for the API paths under test. Keeping paths here (rather than
 * scattered through the services) means a route change is a one-line edit.
 */
public final class Endpoints {

    public static final String POSTS = "/posts";
    public static final String COMMENTS = "/comments";

    private Endpoints() {
    }

    public static String postById(int id) {
        return POSTS + "/" + id;
    }

    public static String commentById(int id) {
        return COMMENTS + "/" + id;
    }

    /** Comments nested under a post: {@code /posts/{id}/comments}. */
    public static String commentsForPost(int postId) {
        return postById(postId) + "/comments";
    }
}
