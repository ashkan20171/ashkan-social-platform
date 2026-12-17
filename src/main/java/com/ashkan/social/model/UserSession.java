
package com.ashkan.social.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="user_sessions", indexes={@Index(name="idx_user_session_hash",columnList="sessionIdHash",unique=true),@Index(name="idx_user_session_user_active",columnList="user_id,revokedAt")})
public class UserSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
 @Column(nullable=false,unique=true,length=64) private String sessionIdHash;
 @Column(length=300) private String userAgent;
 @Column(length=64) private String ipAddress;
 @Column(nullable=false) private LocalDateTime createdAt;
 @Column(nullable=false) private LocalDateTime lastSeenAt;
 @Column(nullable=false) private LocalDateTime expiresAt;
 private LocalDateTime revokedAt;
 protected UserSession() {}
 public UserSession(AppUser user,String hash,String agent,String ip,LocalDateTime now,LocalDateTime expiry){this.user=user;this.sessionIdHash=hash;this.userAgent=agent;this.ipAddress=ip;this.createdAt=now;this.lastSeenAt=now;this.expiresAt=expiry;}
 public Long getId(){return id;} public AppUser getUser(){return user;} public String getSessionIdHash(){return sessionIdHash;} public String getUserAgent(){return userAgent;} public String getIpAddress(){return ipAddress;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getLastSeenAt(){return lastSeenAt;} public LocalDateTime getExpiresAt(){return expiresAt;} public LocalDateTime getRevokedAt(){return revokedAt;}
 public boolean isActive(LocalDateTime now){return revokedAt==null&&expiresAt.isAfter(now);} public void touch(LocalDateTime now,LocalDateTime expiry){lastSeenAt=now;expiresAt=expiry;} public void revoke(LocalDateTime now){if(revokedAt==null)revokedAt=now;}
}
