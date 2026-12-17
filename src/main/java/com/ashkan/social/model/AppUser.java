package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_users", indexes = @Index(name = "idx_user_username", columnList = "username", unique = true))
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String username;
    @Column(nullable = false, unique = true, length = 160) private String email;
    @Column(nullable = false) private String password;
    @Column(length = 80) private String displayName;
    @Column(length = 500) private String bio;
    @Column(length = 500) private String avatarUrl;
    @Column(length = 500) private String coverUrl;
    @Column(length = 160) private String website;
    @Column(length = 120) private String location;
    @Column(nullable = false, length = 12, columnDefinition = "varchar(12) default 'PUBLIC'") private String profileVisibility = "PUBLIC";
    @Column(nullable = false) private String role = "USER";
    @Column(nullable = false, columnDefinition = "boolean default true") private boolean enabled = true;
    private LocalDateTime suspendedAt;
    @Column(length = 500) private String suspensionReason;
    @Column(nullable = false, columnDefinition = "boolean default false") private boolean emailVerified = false;
    @Column(nullable = false, columnDefinition = "integer default 0") private int points = 0;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected AppUser() {}
    public AppUser(String username, String email, String password, String displayName) { this.username=username; this.email=email; this.password=password; this.displayName=displayName; }
    public Long getId(){return id;} public String getUsername(){return username;} public String getEmail(){return email;} public String getPassword(){return password;} public String getDisplayName(){return displayName;} public String getBio(){return bio;} public String getAvatarUrl(){return avatarUrl;} public String getCoverUrl(){return coverUrl;} public String getWebsite(){return website;} public String getLocation(){return location;} public String getProfileVisibility(){return profileVisibility;} public String getRole(){return role;} public boolean isEnabled(){return enabled;} public LocalDateTime getSuspendedAt(){return suspendedAt;} public String getSuspensionReason(){return suspensionReason;} public boolean isEmailVerified(){return emailVerified;} public LocalDateTime getCreatedAt(){return createdAt;} public int getPoints(){return points;}
    public void setPoints(int points){this.points=Math.max(0, points);} public void addPoints(int amount){if(amount>0)this.points+=amount;} public void setRole(String role){this.role=role;} public void suspend(String reason){this.enabled=false;this.suspendedAt=LocalDateTime.now();this.suspensionReason=reason;} public void activate(){this.enabled=true;this.suspendedAt=null;this.suspensionReason=null;} public void setPassword(String password){this.password=password;} public void setEmailVerified(boolean verified){this.emailVerified=verified;} public void setBio(String bio){this.bio=bio;} public void setAvatarUrl(String avatarUrl){this.avatarUrl=avatarUrl;} public void setCoverUrl(String coverUrl){this.coverUrl=coverUrl;} public void setWebsite(String website){this.website=website;} public void setLocation(String location){this.location=location;} public void setProfileVisibility(String visibility){this.profileVisibility=visibility;} public void setDisplayName(String displayName){this.displayName=displayName;}
}
