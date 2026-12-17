package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "follow_requests",
       uniqueConstraints = @UniqueConstraint(name = "uk_follow_request_pair", columnNames = {"requester_id", "target_id"}),
       indexes = {@Index(name = "idx_follow_request_target_status", columnList = "target_id,status")})
public class FollowRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "requester_id", nullable = false) private AppUser requester;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "target_id", nullable = false) private AppUser target;
    @Column(nullable = false, length = 12) private String status = "PENDING";
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    protected FollowRequest() {}
    public FollowRequest(AppUser requester, AppUser target) { this.requester=requester; this.target=target; }
    public Long getId(){return id;} public AppUser getRequester(){return requester;} public AppUser getTarget(){return target;}
    public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void setStatus(String status){this.status=status; this.updatedAt=LocalDateTime.now();}
}
