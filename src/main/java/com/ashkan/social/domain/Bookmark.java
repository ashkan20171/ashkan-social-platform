package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="bookmarks", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","post_id"})) public class Bookmark {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) User user;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) Post post;
 @Column(nullable=false) Instant createdAt=Instant.now();
 protected Bookmark(){} public Bookmark(User u,Post p){user=u;post=p;} public Long getId(){return id;} public User getUser(){return user;} public Post getPost(){return post;} public Instant getCreatedAt(){return createdAt;}
}
