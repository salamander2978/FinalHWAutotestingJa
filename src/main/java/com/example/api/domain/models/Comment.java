package com.example.api.domain.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Objects;

/**
 * Domain model for the {@code /comments} resource.
 * Mirrors the JSON shape: {@code { postId, id, name, email, body }}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {

    private Integer postId;
    private Integer id;
    private String name;
    private String email;
    private String body;

    public Comment() {
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Comment)) {
            return false;
        }
        Comment comment = (Comment) o;
        return Objects.equals(postId, comment.postId)
                && Objects.equals(id, comment.id)
                && Objects.equals(name, comment.name)
                && Objects.equals(email, comment.email)
                && Objects.equals(body, comment.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(postId, id, name, email, body);
    }

    @Override
    public String toString() {
        return "Comment{postId=" + postId + ", id=" + id + ", name='" + name
                + "', email='" + email + "', body='" + body + "'}";
    }
}
