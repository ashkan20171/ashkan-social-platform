package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_relationships",
       uniqueConstraints = @UniqueConstraint(name = "uk_user_relationship_pair_type", columnNames = {"owner_id", "target_id", "type"}),
       indexes = {@Index(name = "idx_user_relationship_owner_type", columnList = "owner_id,type"),
                  @Index(name = "idx_user_relationship_target", columnList = "target_id")})
public class UserRelationship {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "owner_id", nullable = false) private AppUser owner;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "target_id", nullable = false) private AppUser target;
    @Column(nullable = false, length = 12) private String type;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected UserRelationship() {}
    public UserRelationship(AppUser owner, AppUser target, String type) { this.owner=owner; this.target=target; this.type=type; }
    public Long getId(){return id;} public AppUser getOwner(){return owner;} public AppUser getTarget(){return target;}
    public String getType(){return type;} public LocalDateTime getCreatedAt(){return createdAt;}
}
