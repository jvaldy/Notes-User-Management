package com.example.usermanagement.model;

/**
 * Simple Note model mapped manually from JDBC rows.
 * We keep timestamps as String to avoid SQLite datetime parsing issues.
 */
public class Note {

    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String createdAt;
    private String updatedAt;

    public Note() {}

    public Note(Long id, Long userId, String title, String content, String createdAt, String updatedAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
