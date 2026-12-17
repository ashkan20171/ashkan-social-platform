package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "community_events", indexes = @Index(name = "idx_community_event_group_start", columnList = "group_id, starts_at"))
public class CommunityEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "group_id", nullable = false)
    private ChatGroup group;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "creator_id", nullable = false)
    private AppUser creator;
    @Column(nullable = false, length = 120) private String title;
    @Column(length = 1000) private String description;
    @Column(nullable = false) private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false) private boolean cancelled;
    protected CommunityEvent() { }
    public CommunityEvent(ChatGroup group, AppUser creator, String title, String description, LocalDateTime startsAt, LocalDateTime endsAt) {
        this.group = group; this.creator = creator; this.title = title; this.description = description; this.startsAt = startsAt; this.endsAt = endsAt;
    }
    public Long getId() { return id; }
    public ChatGroup getGroup() { return group; }
    public AppUser getCreator() { return creator; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public LocalDateTime getEndsAt() { return endsAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isCancelled() { return cancelled; }
    public void cancel() { cancelled = true; }
}
