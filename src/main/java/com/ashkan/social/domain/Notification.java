package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="notifications") public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private User recipient;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private User actor;
 @Column(nullable=false,length=80) private String type;
 private Long postId; private boolean readFlag=false; @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Notification(){} public Notification(User r,User a,String t,Long p){recipient=r;actor=a;type=t;postId=p;}
 public Long getId(){return id;} public User getRecipient(){return recipient;} public User getActor(){return actor;} public String getType(){return type;} public Long getPostId(){return postId;} public boolean isReadFlag(){return readFlag;} public Instant getCreatedAt(){return createdAt;} public void markRead(){readFlag=true;}
}
