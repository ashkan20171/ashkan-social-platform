package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="stories") public class Story {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) User author;
 @Column(nullable=false,length=2000) String mediaUrl;
 @Column(length=500) String caption;
 @Column(nullable=false) Instant createdAt=Instant.now();
 @Column(nullable=false) Instant expiresAt;
 protected Story(){} public Story(User a,String m,String c){author=a;mediaUrl=m;caption=c;expiresAt=Instant.now().plusSeconds(86400);}
 public Long getId(){return id;} public User getAuthor(){return author;} public String getMediaUrl(){return mediaUrl;} public String getCaption(){return caption;} public Instant getCreatedAt(){return createdAt;} public Instant getExpiresAt(){return expiresAt;}
}
