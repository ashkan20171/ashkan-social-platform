package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "stories", indexes = {
        @Index(name = "idx_story_expiry", columnList = "expires_at"),
        @Index(name = "idx_story_author", columnList = "author_id")
})
public class Story {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser author;

    @Column(nullable = false, length = 700)
    private String mediaUrl;

    @Column(length = 300)
    private String caption;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private long viewCount = 0;

    @Column(nullable = false, length = 20)
    private String audience = "PUBLIC";

    @Column(nullable = false)
    private boolean highlighted = false;

    @ElementCollection
    @CollectionTable(name = "story_viewers", joinColumns = @JoinColumn(name = "story_id"))
    @Column(name = "viewer_id", nullable = false)
    private Set<Long> viewerIds = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "story_reactions", joinColumns = @JoinColumn(name = "story_id"))
    @MapKeyColumn(name = "user_id")
    @Column(name = "reaction", nullable = false, length = 16)
    private Map<Long, String> reactions = new HashMap<>();

    @Version
    private Long version;

    protected Story() {}

    public Story(AppUser author, String mediaUrl, String caption) {
        this.author = author;
        this.mediaUrl = mediaUrl;
        this.caption = caption;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusHours(24);
    }

    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public String getMediaUrl() { return mediaUrl; }
    public String getCaption() { return caption; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public long getViewCount() { return Math.max(viewCount, viewerIds.size()); }
    public Set<Long> getViewerIds() { return Collections.unmodifiableSet(viewerIds); }
    public Map<Long, String> getReactions() { return Collections.unmodifiableMap(reactions); }
    public String getAudience() { return audience; }
    public boolean isHighlighted() { return highlighted; }
    public boolean registerView(Long viewerId) {
        if (viewerId == null || author.getId().equals(viewerId)) return false;
        boolean added = viewerIds.add(viewerId);
        if (added) viewCount++;
        return added;
    }
    public void react(Long userId, String reaction) {
        if (userId == null || author.getId().equals(userId)) throw new IllegalArgumentException("Invalid reaction");
        if (reaction == null || !Set.of("❤️", "😂", "😮", "😢", "👏", "🔥").contains(reaction))
            throw new IllegalArgumentException("Unsupported story reaction");
        reactions.put(userId, reaction);
    }
    public void setAudience(String audience) {
        if (!Set.of("PUBLIC", "FOLLOWERS").contains(audience)) throw new IllegalArgumentException("Audience must be PUBLIC or FOLLOWERS");
        this.audience = audience;
    }
    public void setHighlighted(boolean highlighted) { this.highlighted = highlighted; }
}
