package com.ashkan.social.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="notifications")
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private AppUser recipient; @ManyToOne(optional=false) private AppUser actor;
 @Column(nullable=false,length=30) private String type; @Column(length=500) private String message;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now(); @Column(name="is_read", nullable=false) private boolean read;
 protected Notification(){} public Notification(AppUser recipient,AppUser actor,String type,String message){this.recipient=recipient;this.actor=actor;this.type=type;this.message=message;}
 public Long getId(){return id;} public AppUser getRecipient(){return recipient;} public AppUser getActor(){return actor;} public String getType(){return type;} public String getMessage(){return message;} public LocalDateTime getCreatedAt(){return createdAt;} public boolean isRead(){return read;} public void markRead(){read=true;}
}
