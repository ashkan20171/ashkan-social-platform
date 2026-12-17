package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_audit_logs")
public class AdminAuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long actorId;
    @Column(nullable = false, length = 30) private String actorUsername;
    @Column(nullable = false) private Long targetId;
    @Column(nullable = false, length = 30) private String targetUsername;
    @Column(nullable = false, length = 40) private String action;
    @Column(nullable = false, length = 600) private String details;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected AdminAuditLog() {}
    public AdminAuditLog(Long actorId, String actorUsername, Long targetId, String targetUsername, String action, String details) {
        this.actorId=actorId; this.actorUsername=actorUsername; this.targetId=targetId; this.targetUsername=targetUsername; this.action=action; this.details=details;
    }
    public Long getId(){return id;} public String getActorUsername(){return actorUsername;} public String getTargetUsername(){return targetUsername;} public String getAction(){return action;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
}
