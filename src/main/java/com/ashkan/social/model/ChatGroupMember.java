package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_group_members", uniqueConstraints =
        @UniqueConstraint(name = "uk_group_member", columnNames = {"group_id", "user_id"}))
public class ChatGroupMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ChatGroup group;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(nullable = false, length = 16)
    private String role;

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    protected ChatGroupMember() { }

    public ChatGroupMember(ChatGroup group, AppUser user, String role) {
        this.group = group;
        this.user = user;
        this.role = role;
    }

    public Long getId() { return id; }
    public ChatGroup getGroup() { return group; }
    public AppUser getUser() { return user; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
