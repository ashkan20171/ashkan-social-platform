package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "group_messages", indexes = @Index(name = "idx_group_message_time", columnList = "group_id, sent_at"))
public class GroupMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ChatGroup group;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private AppUser sender;

    @Column(nullable = false, length = 2000)
    private String content;

    @Column(nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    @Column(nullable = false)
    private boolean edited;

    @Column(nullable = false)
    private boolean deleted;

    @Column(nullable = true)
    private boolean pinned;

    private LocalDateTime pinnedAt;

    protected GroupMessage() { }

    public GroupMessage(ChatGroup group, AppUser sender, String content) {
        this.group = group;
        this.sender = sender;
        this.content = content;
    }

    public Long getId() { return id; }
    public ChatGroup getGroup() { return group; }
    public AppUser getSender() { return sender; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isEdited() { return edited; }
    public boolean isDeleted() { return deleted; }
    public boolean isPinned() { return pinned; }
    public LocalDateTime getPinnedAt() { return pinnedAt; }
    public void setPinned(boolean value) { this.pinned = value; this.pinnedAt = value ? LocalDateTime.now() : null; }
    public void edit(String value) { this.content = value; this.edited = true; }
    public void redact() { this.content = ""; this.deleted = true; setPinned(false); }
}
