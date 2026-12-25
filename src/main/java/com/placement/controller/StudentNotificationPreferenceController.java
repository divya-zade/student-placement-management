package com.placement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.StudentNotificationPreferenceDTO;
import com.placement.service.StudentNotificationPreferenceService;

@RestController
@RequestMapping("/api/student/notification-preferences")
@CrossOrigin(origins = "*")
public class StudentNotificationPreferenceController {

    private final StudentNotificationPreferenceService preferenceService;

    public StudentNotificationPreferenceController(
            StudentNotificationPreferenceService preferenceService) {
        this.preferenceService = preferenceService;
    }

    // Get Student Preferences
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentNotificationPreferenceDTO> getPreferences(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                preferenceService.getPreferences(studentId));
    }

    // Update Student Preferences
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentNotificationPreferenceDTO> updatePreferences(
            @PathVariable Long studentId,
            @RequestBody StudentNotificationPreferenceDTO dto) {

        return ResponseEntity.ok(
                preferenceService.updatePreferences(studentId, dto));
    }
}