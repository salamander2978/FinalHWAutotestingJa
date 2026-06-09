package com.example.api.tests.posts;

import com.example.api.core.http.ApiResponse;
import com.example.api.domain.models.Post;
import com.example.api.tests.BaseTest;
import org.apache.hc.core5.http.HttpStatus;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Create operation on the {@code /posts} resource: POST /posts.
 * Verifies the 201 status, that the service echoes the payload back, and that a new
 * resource id is assigned.
 */
public class CreatePostTest extends BaseTest {

    @Test(groups = {"posts", "positive"},
            description = "POST /posts creates a resource (201), echoes the payload and assigns an id")
    public void createPost_returnsCreated_andEchoesPayload() {
        Post newPost = new Post(7, "Automation in action", "Created by the API test suite");

        ApiResponse response = postService.create(newPost);

        assertEquals(response.statusCode(), HttpStatus.SC_CREATED, "status code");
        assertTrue(response.isJsonContentType(),
                "expected JSON content type but was: " + response.contentType());

        Post created = response.as(Post.class);
        assertNotNull(created.getId(), "a new id must be assigned");
        assertEquals(created.getTitle(), newPost.getTitle(), "title echoed back");
        assertEquals(created.getBody(), newPost.getBody(), "body echoed back");
        assertEquals(created.getUserId(), newPost.getUserId(), "userId echoed back");
    }

    @Test(groups = {"posts", "negative"},
            description = "JSONPlaceholder fakes writes: the created post is not actually persisted")
    public void createdPost_isNotPersisted() {
        Post newPost = new Post(7, "Ephemeral", "This will not be stored");

        int newId = postService.create(newPost).as(Post.class).getId();

        ApiResponse lookup = postService.getById(newId);
        assertEquals(lookup.statusCode(), HttpStatus.SC_NOT_FOUND,
                "newly created id " + newId + " should not be retrievable on a fake API");
    }
}
