package com.example.api.tests.posts;

import com.example.api.core.http.ApiResponse;
import com.example.api.core.json.SchemaValidator;
import com.example.api.domain.models.Post;
import com.example.api.tests.BaseTest;
import org.apache.hc.core5.http.HttpStatus;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Read operations on the {@code /posts} resource: GET /posts and GET /posts/{id}.
 * Covers the positive critical path plus negative lookups, and validates the response
 * body (content type, item count, field values and full JSON schema) - not just status.
 */
public class GetPostsTest extends BaseTest {

    private static final int EXPECTED_POST_COUNT = 100;

    @Test(groups = {"posts", "positive"},
            description = "GET /posts returns all 100 posts as a JSON array matching the schema")
    public void getAllPosts_returnsHundredPosts_matchingSchema() {
        ApiResponse response = postService.getAll();

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        assertTrue(response.isJsonContentType(),
                "expected JSON content type but was: " + response.contentType());

        SchemaValidator.assertValid("schemas/posts-array-schema.json", response.asJson());

        List<Post> posts = response.asListOf(Post.class);
        assertEquals(posts.size(), EXPECTED_POST_COUNT, "number of posts");

        SoftAssert soft = new SoftAssert();
        for (Post post : posts) {
            soft.assertNotNull(post.getId(), "post id must be present");
            soft.assertNotNull(post.getUserId(), "post userId must be present");
            soft.assertFalse(post.getTitle() == null || post.getTitle().isBlank(),
                    "post " + post.getId() + " must have a non-blank title");
        }
        soft.assertAll();
    }

    @Test(groups = {"posts", "positive"},
            description = "GET /posts/1 returns the requested post with correct field values")
    public void getPostById_returnsRequestedPost() {
        int postId = 1;

        ApiResponse response = postService.getById(postId);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        SchemaValidator.assertValid("schemas/post-schema.json", response.asJson());

        Post post = response.as(Post.class);
        assertEquals(post.getId().intValue(), postId, "id echoed back");
        assertEquals(post.getUserId().intValue(), 1, "userId of post 1");
        assertFalse(post.getTitle().isBlank(), "title must not be blank");
        assertFalse(post.getBody().isBlank(), "body must not be blank");
    }

    @Test(groups = {"posts", "negative"},
            description = "GET /posts/{unknown} returns 404 with an empty JSON object")
    public void getPostById_unknownId_returnsNotFound() {
        ApiResponse response = postService.getById(9999);

        assertEquals(response.statusCode(), HttpStatus.SC_NOT_FOUND, "status code for unknown id");
        assertEquals(response.body().trim(), "{}", "body for unknown id");
    }

    @Test(groups = {"posts", "negative"},
            description = "GET /posts/0 (invalid id) returns 404")
    public void getPostById_zeroId_returnsNotFound() {
        ApiResponse response = postService.getById(0);

        assertEquals(response.statusCode(), HttpStatus.SC_NOT_FOUND, "status code for id 0");
    }
}
