// ResolveReportDTO.java
package com.coms3090.musicmingle.Segregation;

public class ResolveReportDTO {
    private String modUsername;
    private UserReport.ReportStatus resolution;
    private String notes;

    // Getters and setters
    public String getModUsername() {
        return modUsername;
    }

    public void setModUsername(String modUsername) {
        this.modUsername = modUsername;
    }

    public UserReport.ReportStatus getResolution() {
        return resolution;
    }

    public void setResolution(UserReport.ReportStatus resolution) {
        this.resolution = resolution;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}