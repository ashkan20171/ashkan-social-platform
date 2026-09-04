package com.ashkan.social.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=30) private String username;
    @Column(nullable=false, unique=true, length=160) private String email;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false, length=80) private String displayName;
    @Column(length=500) private String bio;
    private String avatarUrl;
    @Column(nullable=false) private boolean privateAccount=false;
    @Column(nullable=false) private boolean emailNotifications=true;
    @Column(nullable=false,length=20) private String role="USER";
    @Column(nullable=false) private boolean enabled=true;
    @Column(nullable=false) private Instant createdAt = Instant.now();
    @ManyToMany(fetch=FetchType.LAZY) @JoinTable(name="user_followers", joinColumns=@JoinColumn(name="user_id"), inverseJoinColumns=@JoinColumn(name="follower_id"))
    private Set<User> followers = new HashSet<>();
    @ManyToMany(fetch=FetchType.LAZY, mappedBy="followers") private Set<User> following = new HashSet<>();
    protected User() {}
    public User(String username,String email,String passwordHash,String displayName){this.username=username;this.email=email;this.passwordHash=passwordHash;this.displayName=displayName;}
    public Long getId(){return id;} public String getUsername(){return username;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public String getDisplayName(){return displayName;} public String getBio(){return bio;} public String getAvatarUrl(){return avatarUrl;} public Instant getCreatedAt(){return createdAt;} public Set<User> getFollowers(){return followers;} public Set<User> getFollowing(){return following;}
    public void setPasswordHash(String v){passwordHash=v;} public void setBio(String v){bio=v;} public void setAvatarUrl(String v){avatarUrl=v;} public void setDisplayName(String v){displayName=v;} public boolean isPrivateAccount(){return privateAccount;} public boolean isEmailNotifications(){return emailNotifications;} public String getRole(){return role;} public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;} public void setRole(String v){role=v;} public void setPrivateAccount(boolean v){privateAccount=v;} public void setEmailNotifications(boolean v){emailNotifications=v;}
}
