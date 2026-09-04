package com.ashkan.social.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name="posts")
public class Post {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private User author;
    @Column(nullable=false,length=2000) private String content;
    private String mediaUrl;
    private boolean edited=false;
    private boolean deleted=false;
    @ManyToOne(fetch=FetchType.LAZY) private Post repostOf;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    @ManyToMany(fetch=FetchType.LAZY) @JoinTable(name="post_likes",joinColumns=@JoinColumn(name="post_id"),inverseJoinColumns=@JoinColumn(name="user_id")) private Set<User> likedBy=new HashSet<>();
    protected Post(){} public Post(User author,String content,String mediaUrl){this.author=author;this.content=content;this.mediaUrl=mediaUrl;}
    public Long getId(){return id;} public User getAuthor(){return author;} public String getContent(){return content;} public String getMediaUrl(){return mediaUrl;} public Instant getCreatedAt(){return createdAt;} public Set<User> getLikedBy(){return likedBy;} public boolean isEdited(){return edited;} public boolean isDeleted(){return deleted;} public Post getRepostOf(){return repostOf;}
    public void edit(String c,String m){content=c.trim();mediaUrl=m;edited=true;} public void softDelete(){deleted=true;content="";mediaUrl=null;} public void setRepostOf(Post p){repostOf=p;}
}
