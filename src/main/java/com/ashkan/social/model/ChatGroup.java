package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_groups")
public class ChatGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 16)
    private String kind;

    @Column(nullable = false, length = 16)
    private String visibility;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected ChatGroup() { }

    public ChatGroup(String name, String description, String kind, String visibility, AppUser owner) {
        this.name = name;
        this.description = description;
        this.kind = kind;
        this.visibility = visibility;
        this.owner = owner;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getKind() { return kind; }
    public String getVisibility() { return visibility; }
    public AppUser getOwner() { return owner; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
