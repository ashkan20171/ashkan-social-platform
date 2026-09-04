package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="messages") public class Message {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) User sender;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) User recipient;
 @Column(nullable=false,length=4000) String content;
 @Column(nullable=false) Instant createdAt=Instant.now();
 boolean readFlag=false;
 protected Message(){} public Message(User s,User r,String c){sender=s;recipient=r;content=c.trim();}
 public Long getId(){return id;} public User getSender(){return sender;} public User getRecipient(){return recipient;} public String getContent(){return content;} public Instant getCreatedAt(){return createdAt;} public boolean isReadFlag(){return readFlag;} public void markRead(){readFlag=true;}
}
