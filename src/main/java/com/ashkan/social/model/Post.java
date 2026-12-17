package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "posts", indexes = {
        @Index(name = "idx_post_created", columnList = "created_at"),
        @Index(name = "idx_post_repost_of", columnList = "repost_of_id"),
        @Index(name = "idx_post_owner_state", columnList = "author_id, is_draft, deleted_at")
})
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser author;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(length = 700)
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repost_of_id")
    private Post repostOf;

    @Column(name = "is_draft", nullable = false, columnDefinition = "boolean default false")
    private boolean draft;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean pinned;

    private LocalDateTime editedAt;
    private LocalDateTime deletedAt;
    private LocalDateTime pinnedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected Post() {}

    public Post(AppUser author, String content, String imageUrl) {
        this(author, content, imageUrl, null);
    }

    public Post(AppUser author, String content, String imageUrl, Post repostOf) {
        this.author = author;
        this.content = content;
        this.imageUrl = imageUrl;
        this.repostOf = repostOf;
    }

    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
    public Post getRepostOf() { return repostOf; }
    public boolean isRepost() { return repostOf != null; }
    public boolean isDraft() { return draft; }
    public boolean isPinned() { return pinned; }
    public LocalDateTime getEditedAt() { return editedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public LocalDateTime getPinnedAt() { return pinnedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void edit(String content, String imageUrl) {
        this.content = content;
        this.imageUrl = imageUrl;
        this.editedAt = LocalDateTime.now();
    }

    public void saveAsDraft() { this.draft = true; }
    public void publish() { this.draft = false; }
    public void softDelete() { this.deletedAt = LocalDateTime.now(); this.pinned = false; this.pinnedAt = null; }
    public void restore() { this.deletedAt = null; }
    public void pin() { this.pinned = true; this.pinnedAt = LocalDateTime.now(); }
    public void unpin() { this.pinned = false; this.pinnedAt = null; }
}
