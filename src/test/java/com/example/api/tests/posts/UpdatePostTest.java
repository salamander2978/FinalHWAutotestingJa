package com.example.api.tests.posts;

import com.example.api.core.http.ApiResponse;
import com.example.api.domain.models.Post;
import com.example.api.tests.BaseTest;
import org.apache.hc.core5.http.HttpStatus;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/**
 * Update operations on the {@code /posts} resource: PUT (full replace) and
 * PATCH (partial update), plus a negative PUT to a non-existent id.
 */
public class UpdatePostTest extends BaseTest {

    @Test(groups = {"posts", "positive"},
            description = "PUT /posts/1 replaces the post and returns the updated representation")
    public void putUpdatesPost_returnsUpdatedFields() {
        int postId = 1;
        Post replacement = new Post(1, "Updated title", "Updated body");
        replacement.setId(postId);

        ApiResponse response = postService.update(postId, replacement);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        Post updated = response.as(Post.class);
        assertEquals(updated.getId().intValue(), postId, "id preserved");
        assertEquals(updated.getTitle(), "Updated title", "title updated");
        assertEquals(updated.getBody(), "Updated body", "body updated");
    }

    @Test(groups = {"posts", "positive"},
            description = "PATCH /posts/1 updates only the supplied field and keeps the rest")
    public void patchUpdatesOnlySuppliedField() {
        int postId = 1;

        ApiResponse response = postService.patch(postId, Map.of("title", "Patched title"));

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        Post patched = response.as(Post.class);
        assertEquals(patched.getTitle(), "Patched title", "title is patched");
        // The untouched field must survive the partial update.
        assertFalse(patched.getBody() == null || patched.getBody().isBlank(),
                "body should be preserved by a partial update");
    }

    @Test(groups = {"posts", "negative"},
            description = "PUT /posts/{unknown} is rejected by the server (500)")
    public void putToUnknownId_isRejected() {
        Post replacement = new Post(1, "No such post", "body");

        ApiResponse response = postService.update(9999, replacement);

        assertEquals(response.statusCode(), HttpStatus.SC_INTERNAL_SERVER_ERROR,
                "PUT to a non-existent id is not allowed by the service");
    }
}
