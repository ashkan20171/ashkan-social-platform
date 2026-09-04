package com.ashkan.social.domain;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="mutes", uniqueConstraints=@UniqueConstraint(columnNames={"muter_id","muted_id"}))
public class Mute { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; @ManyToOne(optional=false) User muter; @ManyToOne(optional=false) User muted; Instant createdAt=Instant.now(); protected Mute(){} public Mute(User a,User b){muter=a;muted=b;} public Long getId(){return id;} public User getMuter(){return muter;} public User getMuted(){return muted;} }
