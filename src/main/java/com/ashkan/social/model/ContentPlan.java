package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "content_plans", indexes = {
        @Index(name = "idx_content_plan_due", columnList = "status, scheduled_at"),
        @Index(name = "idx_content_plan_owner", columnList = "owner_id, created_at")
})
public class ContentPlan {
    public enum Status { DRAFT, SCHEDULED, PUBLISHED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;
    @Column(nullable = false, length = 2000)
    private String content;
    @Column(length = 700)
    private String imageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16)
    private Status status = Status.DRAFT;
    private LocalDateTime scheduledAt;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private Long publishedPostId;

    protected ContentPlan() { }
    public ContentPlan(AppUser owner, String content, String imageUrl) {
        this.owner = owner; this.content = content; this.imageUrl = imageUrl;
    }
    public void edit(String content, String imageUrl) {
        if (status == Status.PUBLISHED) throw new IllegalStateException("Published content cannot be edited here");
        this.content = content; this.imageUrl = imageUrl; this.updatedAt = LocalDateTime.now();
    }
    public void schedule(LocalDateTime at) {
        if (status == Status.PUBLISHED) throw new IllegalStateException("Published content cannot be scheduled");
        this.scheduledAt = at; this.status = Status.SCHEDULED; this.updatedAt = LocalDateTime.now();
    }
    public void saveDraft() {
        if (status == Status.PUBLISHED) throw new IllegalStateException("Published content cannot be changed to a draft");
        this.scheduledAt = null; this.status = Status.DRAFT; this.updatedAt = LocalDateTime.now();
    }
    public void markPublished(Long postId) {
        if (status == Status.PUBLISHED) return;
        this.status = Status.PUBLISHED; this.scheduledAt = null; this.publishedPostId = postId; this.updatedAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getContent() { return content; }
    public String getImageUrl() { return imageUrl; }
    public Status getStatus() { return status; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Long getPublishedPostId() { return publishedPostId; }
}
