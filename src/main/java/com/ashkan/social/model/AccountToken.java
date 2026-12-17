package com.ashkan.social.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="account_tokens", indexes={@Index(name="idx_account_token_hash",columnList="tokenHash",unique=true),@Index(name="idx_account_token_user_purpose",columnList="user_id,purpose")})
public class AccountToken {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private AppUser user;
 @Column(nullable=false,unique=true,length=64) private String tokenHash;
 @Column(nullable=false,length=24) private String purpose;
 @Column(nullable=false) private LocalDateTime expiresAt;
 private LocalDateTime usedAt;
 protected AccountToken() {}
 public AccountToken(AppUser user,String tokenHash,String purpose,LocalDateTime expiresAt){this.user=user;this.tokenHash=tokenHash;this.purpose=purpose;this.expiresAt=expiresAt;}
 public AppUser getUser(){return user;} public String getPurpose(){return purpose;}
 public boolean isUsable(LocalDateTime now){return usedAt==null&&expiresAt.isAfter(now);}
 public void markUsed(LocalDateTime now){usedAt=now;}
}
