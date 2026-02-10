// UserReport.java
package com.coms3090.musicmingle.Segregation;

import com.coms3090.musicmingle.UserInfo;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class UserReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reporter_id")
    private UserInfo reporter;

    @ManyToOne
    @JoinColumn(name = "reported_id")
    private UserInfo reported;

    private String reason;

    @Enumerated(EnumType.STRING)
    private ReportStatus status = ReportStatus.PENDING;

    private LocalDateTime reportDate = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "resolved_by")
    private UserInfo resolvedBy;

    private LocalDateTime resolutionDate;

    private String resolutionNotes;

    // Enum for report status
    public enum ReportStatus {
        PENDING,
        APPROVED,
        DISMISSED
    }

    // Constructors
    public UserReport() {}

    public UserReport(UserInfo reporter, UserInfo reported, String reason) {
        this.reporter = reporter;
        this.reported = reported;
        this.reason = reason;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public UserInfo getReporter() {
        return reporter;
    }

    public void setReporter(UserInfo reporter) {
        this.reporter = reporter;
    }

    public UserInfo getReported() {
        return reported;
    }

    public void setReported(UserInfo reported) {
        this.reported = reported;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public LocalDateTime getReportDate() {
        return reportDate;
    }

    public UserInfo getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(UserInfo resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public LocalDateTime getResolutionDate() {
        return resolutionDate;
    }

    public void setResolutionDate(LocalDateTime resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}