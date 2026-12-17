package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_reward_events",
       uniqueConstraints = @UniqueConstraint(name = "uk_reward_user_event", columnNames = {"user_id", "event_key"}),
       indexes = @Index(name = "idx_reward_user_created", columnList = "user_id, created_at"))
public class UserRewardEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser user;
    @Column(name = "event_key", nullable = false, length = 100)
    private String eventKey;
    @Column(nullable = false)
    private int points;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected UserRewardEvent() {}
    public UserRewardEvent(AppUser user, String eventKey, int points) {
        this.user = user; this.eventKey = eventKey; this.points = points;
    }
    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public String getEventKey() { return eventKey; }
    public int getPoints() { return points; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
