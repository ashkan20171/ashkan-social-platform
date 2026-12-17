package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "poll_votes", uniqueConstraints = @UniqueConstraint(name = "uk_poll_vote_user", columnNames = {"poll_id", "user_id"}), indexes = @Index(name = "idx_poll_vote_poll", columnList = "poll_id"))
public class PollVote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private Poll poll;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private AppUser user;
    @Column(nullable = false) private int optionIndex;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected PollVote() {}
    public PollVote(Poll poll, AppUser user, int optionIndex) { this.poll = poll; this.user = user; this.optionIndex = optionIndex; }
    public Long getId() { return id; }
    public Poll getPoll() { return poll; }
    public AppUser getUser() { return user; }
    public int getOptionIndex() { return optionIndex; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
