// ReportRequestDTO.java
package com.coms3090.musicmingle.Segregation;

public class ReportRequestDTO {
    private String reporterUsername;
    private String reportedUsername;
    private String reason;

    // Getters and setters
    public String getReporterUsername() {
        return reporterUsername;
    }

    public void setReporterUsername(String reporterUsername) {
        this.reporterUsername = reporterUsername;
    }

    public String getReportedUsername() {
        return reportedUsername;
    }

    public void setReportedUsername(String reportedUsername) {
        this.reportedUsername = reportedUsername;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}