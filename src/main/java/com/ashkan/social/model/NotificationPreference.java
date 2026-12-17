package com.ashkan.social.model;

import jakarta.persistence.*;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {
    @Id
    @Column(name = "user_id")
    private Long userId;
    @Column(nullable = false) private boolean likesEnabled = true;
    @Column(nullable = false) private boolean commentsEnabled = true;
    @Column(nullable = false) private boolean followsEnabled = true;
    @Column(nullable = false) private boolean messagesEnabled = true;
    @Column(nullable = false) private boolean otherEnabled = true;
    protected NotificationPreference() { }
    public NotificationPreference(Long userId) { this.userId = userId; }
    public Long getUserId() { return userId; }
    public boolean isLikesEnabled() { return likesEnabled; }
    public boolean isCommentsEnabled() { return commentsEnabled; }
    public boolean isFollowsEnabled() { return followsEnabled; }
    public boolean isMessagesEnabled() { return messagesEnabled; }
    public boolean isOtherEnabled() { return otherEnabled; }
    public void update(boolean likes, boolean comments, boolean follows, boolean messages, boolean other) {
        likesEnabled = likes; commentsEnabled = comments; followsEnabled = follows; messagesEnabled = messages; otherEnabled = other;
    }
    public boolean allows(String type) {
        return switch (type == null ? "" : type.toUpperCase()) {
            case "LIKE" -> likesEnabled;
            case "COMMENT" -> commentsEnabled;
            case "FOLLOW" -> followsEnabled;
            case "MESSAGE" -> messagesEnabled;
            default -> otherEnabled;
        };
    }
}
