package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {

    private int    id;
    private int    postId;
    private String name;
    private String email;
    private String body;

    public Comment() {}

    public int    getId()     { return id; }
    public int    getPostId() { return postId; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }
    public String getBody()   { return body; }

    @Override
    public String toString() {
        return "Comment{id=" + id + ", postId=" + postId + ", email='" + email + "'}";
    }
}

