package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="community_event_rsvps", uniqueConstraints=@UniqueConstraint(name="uk_event_rsvp_user", columnNames={"event_id","user_id"}), indexes=@Index(name="idx_event_rsvp_event_status", columnList="event_id,status"))
public class CommunityEventRsvp {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="event_id", nullable=false) private CommunityEvent event;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="user_id", nullable=false) private AppUser user;
    @Column(nullable=false, length=16) private String status;
    @Column(nullable=false) private LocalDateTime updatedAt=LocalDateTime.now();
    protected CommunityEventRsvp() {}
    public CommunityEventRsvp(CommunityEvent event, AppUser user, String status) { this.event=event; this.user=user; this.status=status; }
    public Long getId(){return id;} public CommunityEvent getEvent(){return event;} public AppUser getUser(){return user;} public String getStatus(){return status;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void setStatus(String status){this.status=status; this.updatedAt=LocalDateTime.now();}
}
