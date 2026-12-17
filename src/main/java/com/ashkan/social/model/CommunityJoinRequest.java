package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "community_join_requests", uniqueConstraints =
        @UniqueConstraint(name = "uk_community_join_request", columnNames = {"group_id", "user_id"}))
public class CommunityJoinRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "group_id", nullable = false) private ChatGroup group;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @Column(nullable = false, length = 16) private String status = "PENDING";
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false) private LocalDateTime updatedAt = LocalDateTime.now();
    protected CommunityJoinRequest() { }
    public CommunityJoinRequest(ChatGroup group, AppUser user) { this.group = group; this.user = user; }
    public Long getId() { return id; }
    public ChatGroup getGroup() { return group; }
    public AppUser getUser() { return user; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; this.updatedAt = LocalDateTime.now(); }
}
