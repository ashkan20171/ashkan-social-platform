package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="post_reactions",uniqueConstraints=@UniqueConstraint(columnNames={"post_id","user_id"}))
public class Reaction { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; @ManyToOne(optional=false) Post post; @ManyToOne(optional=false) User user; @Column(nullable=false) String type; @Column(nullable=false) Instant createdAt=Instant.now(); protected Reaction(){} public Reaction(Post p,User u,String t){post=p;user=u;type=t;} public String getType(){return type;} public User getUser(){return user;} public Post getPost(){return post;} }
