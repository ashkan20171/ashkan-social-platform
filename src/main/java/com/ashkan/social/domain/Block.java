package com.ashkan.social.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="user_blocks", uniqueConstraints=@UniqueConstraint(columnNames={"blocker_id","blocked_id"}))
public class Block {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private User blocker;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private User blocked;
 @Column(nullable=false) private Instant createdAt=Instant.now();
 protected Block(){}
 public Block(User blocker,User blocked){this.blocker=blocker;this.blocked=blocked;}
 public Long getId(){return id;} public User getBlocker(){return blocker;} public User getBlocked(){return blocked;} public Instant getCreatedAt(){return createdAt;}
}
