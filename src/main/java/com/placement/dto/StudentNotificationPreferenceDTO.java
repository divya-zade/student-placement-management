package com.placement.dto;

public class StudentNotificationPreferenceDTO {

    private boolean emailNotifications;
    private boolean jobAlerts;
    private boolean applicationUpdates;
    private boolean interviewReminders;
    private boolean placementAnnouncements;

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public boolean isJobAlerts() {
        return jobAlerts;
    }

    public void setJobAlerts(boolean jobAlerts) {
        this.jobAlerts = jobAlerts;
    }

    public boolean isApplicationUpdates() {
        return applicationUpdates;
    }

    public void setApplicationUpdates(boolean applicationUpdates) {
        this.applicationUpdates = applicationUpdates;
    }

    public boolean isInterviewReminders() {
        return interviewReminders;
    }

    public void setInterviewReminders(boolean interviewReminders) {
        this.interviewReminders = interviewReminders;
    }

    public boolean isPlacementAnnouncements() {
        return placementAnnouncements;
    }

    public void setPlacementAnnouncements(boolean placementAnnouncements) {
        this.placementAnnouncements = placementAnnouncements;
    }
}