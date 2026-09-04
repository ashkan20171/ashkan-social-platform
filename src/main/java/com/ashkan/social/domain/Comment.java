package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="comments") public class Comment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private Post post;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private User author;
 @Column(nullable=false,length=1000) private String content;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Comment(){} public Comment(Post p,User a,String c){post=p;author=a;content=c;}
 public Long getId(){return id;} public Post getPost(){return post;} public User getAuthor(){return author;} public String getContent(){return content;} public Instant getCreatedAt(){return createdAt;}
}
