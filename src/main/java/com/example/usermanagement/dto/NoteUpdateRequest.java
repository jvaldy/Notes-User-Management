package com.example.usermanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating an existing note.
 * The note id is passed in the URL, not trusted from the client.
 */
public class NoteUpdateRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 120, message = "Title must be at most 120 characters.")
    private String title;

    @NotBlank(message = "Content is required.")
    @Size(max = 2000, message = "Content must be at most 2000 characters.")
    private String content;

    public NoteUpdateRequest() {}

    public String getTitle() { return title; }
    public String getContent() { return content; }

    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
}
