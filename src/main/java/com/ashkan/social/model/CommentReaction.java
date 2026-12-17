package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comment_reactions", uniqueConstraints = @UniqueConstraint(name = "uk_comment_reaction_user", columnNames = {"comment_id", "user_id"}),
        indexes = @Index(name = "idx_comment_reaction_comment", columnList = "comment_id"))
public class CommentReaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "comment_id")
    private Comment comment;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "user_id")
    private AppUser user;
    @Column(nullable = false, length = 20)
    private String type;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    protected CommentReaction() {}
    public CommentReaction(Comment comment, AppUser user, String type) { this.comment = comment; this.user = user; this.type = type; }
    public Long getId() { return id; }
    public Comment getComment() { return comment; }
    public AppUser getUser() { return user; }
    public String getType() { return type; }
}
