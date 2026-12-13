package kz.ku.lms.model;

import java.time.LocalDateTime;

/**
 * Entity: a post in the discussion forum of an LMS course.
 * Stored in PostgreSQL (table forum_posts) and in MongoDB (collection forum_posts).
 */
public class ForumPost {
    private int id;
    private String title;
    private String author;
    private String content;
    private String course;
    private LocalDateTime createdAt;

    // Constructor for a NEW post: the id is given later by the database/repository
    public ForumPost(String title, String author, String content, String course) {
        this.title = title;
        this.author = author;
        this.content = content;
        this.course = course;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor for a post READ from the database (all fields are known)
    public ForumPost(int id, String title, String author, String content, String course, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.content = content;
        this.course = course;
        this.createdAt = createdAt;
    }

    // Getters and setters (encapsulation: fields are private)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "ForumPost{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", content='" + content + '\'' +
                ", course='" + course + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}