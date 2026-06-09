package com.example.api.tests.comments;

import com.example.api.core.http.ApiResponse;
import com.example.api.core.json.SchemaValidator;
import com.example.api.domain.models.Comment;
import com.example.api.tests.BaseTest;
import org.apache.hc.core5.http.HttpStatus;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Operations on the {@code /comments} resource: the full collection, lookup by id, the
 * advertised {@code ?postId=} filter and the nested {@code /posts/{id}/comments} route.
 *
 * <p>Beyond status codes these tests assert collection sizes, full JSON schema, that the
 * filter only returns matching comments, and that every email is well-formed.</p>
 */
public class GetCommentsTest extends BaseTest {

    private static final int EXPECTED_TOTAL_COMMENTS = 500;
    private static final int COMMENTS_FOR_POST_1 = 5;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Test(groups = {"comments", "positive"},
            description = "GET /comments returns all 500 comments matching the schema")
    public void getAllComments_returnsFiveHundred_matchingSchema() {
        ApiResponse response = commentService.getAll();

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        SchemaValidator.assertValid("schemas/comments-array-schema.json", response.asJson());
        assertEquals(response.asListOf(Comment.class).size(), EXPECTED_TOTAL_COMMENTS, "number of comments");
    }

    @Test(groups = {"comments", "positive"},
            description = "GET /comments/1 returns the comment with a well-formed email")
    public void getCommentById_returnsComment_withValidEmail() {
        ApiResponse response = commentService.getById(1);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        SchemaValidator.assertValid("schemas/comment-schema.json", response.asJson());

        Comment comment = response.as(Comment.class);
        assertEquals(comment.getId().intValue(), 1, "id echoed back");
        assertEquals(comment.getPostId().intValue(), 1, "comment 1 belongs to post 1");
        assertTrue(EMAIL.matcher(comment.getEmail()).matches(),
                "email should be well-formed but was: " + comment.getEmail());
    }

    @Test(groups = {"comments", "positive"},
            description = "GET /comments?postId=1 returns only comments for post 1")
    public void getCommentsByPostId_returnsOnlyMatchingComments() {
        int postId = 1;

        ApiResponse response = commentService.getByPostId(postId);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        List<Comment> comments = response.asListOf(Comment.class);
        assertEquals(comments.size(), COMMENTS_FOR_POST_1, "comments for post " + postId);

        SoftAssert soft = new SoftAssert();
        for (Comment comment : comments) {
            soft.assertEquals(comment.getPostId().intValue(), postId,
                    "every comment must belong to post " + postId);
            soft.assertTrue(EMAIL.matcher(comment.getEmail()).matches(),
                    "email should be well-formed but was: " + comment.getEmail());
        }
        soft.assertAll();
    }

    @Test(groups = {"comments", "positive"},
            description = "GET /posts/1/comments (nested route) returns the same 5 comments for post 1")
    public void getNestedCommentsForPost_returnsMatchingComments() {
        int postId = 1;

        ApiResponse response = postService.getComments(postId);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "status code");
        List<Comment> comments = response.asListOf(Comment.class);
        assertEquals(comments.size(), COMMENTS_FOR_POST_1, "nested comments for post " + postId);
        assertTrue(comments.stream().allMatch(c -> c.getPostId() == postId),
                "every nested comment must belong to post " + postId);
    }

    @Test(groups = {"comments", "negative"},
            description = "GET /comments/{unknown} returns 404")
    public void getCommentById_unknownId_returnsNotFound() {
        ApiResponse response = commentService.getById(9999);

        assertEquals(response.statusCode(), HttpStatus.SC_NOT_FOUND, "status code for unknown id");
    }

    @Test(groups = {"comments", "negative"},
            description = "GET /comments?postId={unknown} returns 200 with an empty array")
    public void getCommentsByUnknownPostId_returnsEmptyArray() {
        ApiResponse response = commentService.getByPostId(9999);

        assertEquals(response.statusCode(), HttpStatus.SC_OK, "filtering is still a 200");
        assertTrue(response.asListOf(Comment.class).isEmpty(), "no comments expected");
        assertEquals(response.body().trim(), "[]", "body should be an empty array");
    }
}
