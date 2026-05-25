package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * POJO (Plain Old Java Object) representing a Post from the API.
 *
 * Jackson maps JSON fields to Java fields by name automatically.
 * @JsonIgnoreProperties(ignoreUnknown = true) → don't fail if JSON
 * has extra fields we didn't declare.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Post {

    private int    id;
    private int    userId;
    private String title;
    private String body;

    // Default constructor (required by Jackson)
    public Post() {}

    // Constructor for building request bodies
    public Post(int userId, String title, String body) {
        this.userId = userId;
        this.title  = title;
        this.body   = body;
    }

    // Getters & Setters
    public int    getId()              { return id; }
    public void   setId(int id)        { this.id = id; }

    public int    getUserId()          { return userId; }
    public void   setUserId(int uid)   { this.userId = uid; }

    public String getTitle()           { return title; }
    public void   setTitle(String t)   { this.title = t; }

    public String getBody()            { return body; }
    public void   setBody(String b)    { this.body = b; }

    @Override
    public String toString() {
        return "Post{id=" + id + ", userId=" + userId +
               ", title='" + title + "'}";
    }
}

