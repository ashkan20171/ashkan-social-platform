package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "content_reports", indexes = @Index(name = "idx_report_status_created", columnList = "status, created_at"))
public class ContentReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private AppUser reporter;
    @ManyToOne(optional = false) private Post post;
    @Column(nullable = false, length = 500) private String reason;
    @Column(nullable = false, length = 20) private String status = "OPEN";
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();
    protected ContentReport() {}
    public ContentReport(AppUser reporter, Post post, String reason) { this.reporter = reporter; this.post = post; this.reason = reason; }
    public Long getId() { return id; }
    public AppUser getReporter() { return reporter; }
    public Post getPost() { return post; }
    public String getReason() { return reason; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}
