package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "polls", indexes = {
    @Index(name = "idx_poll_created", columnList = "created_at"),
    @Index(name = "idx_poll_creator", columnList = "creator_id")
})
public class Poll {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser creator;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private ChatGroup group;
    @Column(nullable = false, length = 240)
    private String question;
    @ElementCollection
    @CollectionTable(name = "poll_options", joinColumns = @JoinColumn(name = "poll_id"))
    @OrderColumn(name = "option_order")
    @Column(name = "option_text", nullable = false, length = 100)
    private List<String> options = new ArrayList<>();
    @Column(nullable = false, length = 12)
    private String visibility = "PUBLIC";
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt;

    protected Poll() {}
    public Poll(AppUser creator, String question, List<String> options, String visibility, LocalDateTime expiresAt) {
        this(creator, null, question, options, visibility, expiresAt);
    }
    public Poll(AppUser creator, ChatGroup group, String question, List<String> options, String visibility, LocalDateTime expiresAt) {
        this.creator = creator; this.group = group;
        this.question = question;
        this.options = new ArrayList<>(options);
        this.visibility = visibility;
        this.expiresAt = expiresAt;
    }
    public Long getId() { return id; }
    public AppUser getCreator() { return creator; }
    public ChatGroup getGroup() { return group; }
    public String getQuestion() { return question; }
    public List<String> getOptions() { return List.copyOf(options); }
    public String getVisibility() { return visibility; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isExpired() { return expiresAt != null && !expiresAt.isAfter(LocalDateTime.now()); }
}
