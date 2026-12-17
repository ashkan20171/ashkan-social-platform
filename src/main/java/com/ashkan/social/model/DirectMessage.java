package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "direct_messages", indexes = {
        @Index(name = "idx_dm_sender_recipient_sent", columnList = "sender_id,recipient_id,sent_at"),
        @Index(name = "idx_dm_recipient_read", columnList = "recipient_id,read_at")
})
public class DirectMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private AppUser sender;
    @ManyToOne(optional = false) private AppUser recipient;
    @Column(nullable = false, length = 2000) private String content;
    @Column(nullable = false) private LocalDateTime sentAt = LocalDateTime.now();
    @Column private LocalDateTime readAt;
    @Column private LocalDateTime editedAt;
    @Column private LocalDateTime deletedAt;

    protected DirectMessage() {}
    public DirectMessage(AppUser sender, AppUser recipient, String content) {
        this.sender = sender; this.recipient = recipient; this.content = content;
    }
    public Long getId(){return id;} public AppUser getSender(){return sender;} public AppUser getRecipient(){return recipient;}
    public String getContent(){return content;} public LocalDateTime getSentAt(){return sentAt;} public LocalDateTime getReadAt(){return readAt;}
    public LocalDateTime getEditedAt(){return editedAt;} public LocalDateTime getDeletedAt(){return deletedAt;}
    public void edit(String value){this.content=value;this.editedAt=LocalDateTime.now();}
    public void deleteForEveryone(){this.content="";this.deletedAt=LocalDateTime.now();}
    public void markRead(){if(readAt==null)readAt=LocalDateTime.now();}
    public boolean isDeleted(){return deletedAt!=null;}
}
