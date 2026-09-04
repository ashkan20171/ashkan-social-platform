package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="reports") public class Report {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) User reporter;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) Post post;
 @Column(nullable=false,length=500) String reason;
 @Column(nullable=false) Instant createdAt=Instant.now();
 @Enumerated(EnumType.STRING) Status status=Status.OPEN;
 public enum Status{OPEN,REVIEWED,RESOLVED}
 protected Report(){} public Report(User r,Post p,String reason){reporter=r;post=p;this.reason=reason.trim();}
 public Long getId(){return id;} public User getReporter(){return reporter;} public Post getPost(){return post;} public String getReason(){return reason;} public Instant getCreatedAt(){return createdAt;} public Status getStatus(){return status;} public void resolve(){status=Status.RESOLVED;}
}
