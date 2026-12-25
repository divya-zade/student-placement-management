
package com.placement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_notification_preferences")
public class StudentNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "student_id", unique = true)
    private Student student;

    private boolean emailNotifications = true;

    private boolean jobAlerts = true;

    private boolean applicationUpdates = true;

    private boolean interviewReminders = true;

    private boolean placementAnnouncements = true;

    public StudentNotificationPreference() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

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
