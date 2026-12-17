package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments", indexes = {
        @Index(name = "idx_comment_post_created", columnList = "post_id, created_at"),
        @Index(name = "idx_comment_parent", columnList = "parent_id")
})
public class Comment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser author;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Post post;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Comment parent;
    @Column(nullable = false, length = 600)
    private String content;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime editedAt;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean deleted = false;

    protected Comment() {}
    public Comment(AppUser author, Post post, String content) { this(author, post, null, content); }
    public Comment(AppUser author, Post post, Comment parent, String content) {
        this.author = author; this.post = post; this.parent = parent; this.content = content;
    }
    public void edit(String content) { this.content = content; this.editedAt = LocalDateTime.now(); }
    public void redact() { this.content = ""; this.deleted = true; this.editedAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public Post getPost() { return post; }
    public Comment getParent() { return parent; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getEditedAt() { return editedAt; }
    public boolean isDeleted() { return deleted; }
}
