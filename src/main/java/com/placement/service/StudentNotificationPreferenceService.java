package com.placement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.StudentNotificationPreferenceDTO;
import com.placement.entity.Student;
import com.placement.entity.StudentNotificationPreference;
import com.placement.repository.StudentNotificationPreferenceRepository;
import com.placement.repository.StudentRepository;

@Service
public class StudentNotificationPreferenceService {

    private final StudentNotificationPreferenceRepository preferenceRepository;
    private final StudentRepository studentRepository;

    public StudentNotificationPreferenceService(
            StudentNotificationPreferenceRepository preferenceRepository,
            StudentRepository studentRepository) {

        this.preferenceRepository = preferenceRepository;
        this.studentRepository = studentRepository;
    }

    // Get Student Notification Preferences
    @Transactional
    public StudentNotificationPreferenceDTO getPreferences(Long studentId) {

        StudentNotificationPreference preference =
                getOrCreatePreference(studentId);

        return convertToDTO(preference);
    }

    // Update Student Notification Preferences
    @Transactional
    public StudentNotificationPreferenceDTO updatePreferences(
            Long studentId,
            StudentNotificationPreferenceDTO dto) {

        StudentNotificationPreference preference =
                getOrCreatePreference(studentId);

        preference.setEmailNotifications(dto.isEmailNotifications());
        preference.setJobAlerts(dto.isJobAlerts());
        preference.setApplicationUpdates(dto.isApplicationUpdates());
        preference.setInterviewReminders(dto.isInterviewReminders());
        preference.setPlacementAnnouncements(dto.isPlacementAnnouncements());

        StudentNotificationPreference savedPreference =
                preferenceRepository.save(preference);

        return convertToDTO(savedPreference);
    }

    // Find Existing Preference or Create Default Preference
    private StudentNotificationPreference getOrCreatePreference(
            Long studentId) {

        return preferenceRepository.findByStudentId(studentId)
                .orElseGet(() -> {

                    Student student = studentRepository.findById(studentId)
                            .orElseThrow(() ->
                                    new RuntimeException("Student not found"));

                    StudentNotificationPreference preference =
                            new StudentNotificationPreference();

                    preference.setStudent(student);

                    return preferenceRepository.save(preference);
                });
    }

    // Convert Entity to DTO
    private StudentNotificationPreferenceDTO convertToDTO(
            StudentNotificationPreference preference) {

        StudentNotificationPreferenceDTO dto =
                new StudentNotificationPreferenceDTO();

        dto.setEmailNotifications(preference.isEmailNotifications());
        dto.setJobAlerts(preference.isJobAlerts());
        dto.setApplicationUpdates(preference.isApplicationUpdates());
        dto.setInterviewReminders(preference.isInterviewReminders());
        dto.setPlacementAnnouncements(preference.isPlacementAnnouncements());

        return dto;
    }
}