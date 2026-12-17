package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "post_likes", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}))
public class PostLike {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private AppUser user;
    @ManyToOne(optional = false) private Post post;
    @Column(name = "created_at") private LocalDateTime createdAt = LocalDateTime.now();
    protected PostLike() {}
    public PostLike(AppUser user, Post post) { this.user = user; this.post = post; }
    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public Post getPost() { return post; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
