package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "saved_collections", indexes = @Index(name = "idx_saved_collection_owner", columnList = "owner_id"))
public class SavedCollection {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private AppUser owner;
    @Column(nullable = false, length = 60)
    private String name;
    @Column(nullable = false)
    private boolean isPrivate = true;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    @ManyToMany
    @JoinTable(name = "saved_collection_posts",
        joinColumns = @JoinColumn(name = "collection_id"),
        inverseJoinColumns = @JoinColumn(name = "post_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"collection_id", "post_id"}))
    private Set<Post> posts = new LinkedHashSet<>();

    protected SavedCollection() {}
    public SavedCollection(AppUser owner, String name) { this.owner = owner; this.name = name; }
    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public String getName() { return name; }
    public boolean isPrivate() { return isPrivate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Set<Post> getPosts() { return posts; }
    public void rename(String name) { this.name = name; this.updatedAt = LocalDateTime.now(); }
    public void setPrivate(boolean value) { this.isPrivate = value; this.updatedAt = LocalDateTime.now(); }
    public boolean addPost(Post post) { boolean changed = posts.add(post); if (changed) updatedAt = LocalDateTime.now(); return changed; }
    public boolean removePost(Post post) { boolean changed = posts.remove(post); if (changed) updatedAt = LocalDateTime.now(); return changed; }
}
