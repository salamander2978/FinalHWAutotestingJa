package com.example.api.tests.posts;

import com.example.api.core.http.ApiResponse;
import com.example.api.tests.BaseTest;
import org.apache.hc.core5.http.HttpStatus;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

/**
 * Delete operation on the {@code /posts} resource: DELETE /posts/{id}.
 */
public class DeletePostTest extends BaseTest {

    @Test(groups = {"posts", "positive"},
            description = "DELETE /posts/1 succeeds (200) and returns an empty JSON object")
    public void deletePost_returnsOk_withEmptyBody() {
        ApiResponse response = postService.delete(1);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        assertEquals(response.body().trim(), "{}", "delete returns an empty object");
    }
}
