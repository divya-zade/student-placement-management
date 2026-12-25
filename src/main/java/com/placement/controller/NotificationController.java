
package com.placement.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.entity.Notification;
import com.placement.service.NotificationService;

@RestController
@RequestMapping("/api/student/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

	private final NotificationService notificationService;

	public NotificationController(NotificationService notificationService) {
	    this.notificationService = notificationService;
	}
       

    // Get All Notifications
    @GetMapping("/{studentId}")
    public ResponseEntity<List<Notification>> getAllNotifications(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                notificationService.getAllNotifications(studentId));
    }

    // Get Unread Notifications
    @GetMapping("/{studentId}/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(studentId));
    }

    // Get Unread Count
    @GetMapping("/{studentId}/count")
    public ResponseEntity<Long> getUnreadCount(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(studentId));
    }

    // Mark One Notification as Read
    @PutMapping("/{studentId}/{notificationId}/read")
    public ResponseEntity<String> markAsRead(
            @PathVariable Long studentId,
            @PathVariable Long notificationId) {

        boolean updated = notificationService.markAsRead(
                notificationId, studentId);

        if (!updated) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok("Notification marked as read");
    }

    // Mark All Notifications as Read
    @PutMapping("/{studentId}/read-all")
    public ResponseEntity<String> markAllAsRead(
            @PathVariable Long studentId) {

        notificationService.markAllAsRead(studentId);

        return ResponseEntity.ok("All notifications marked as read");
    }

    // Create Test Notification
//    @PostMapping("/{studentId}/test")
//    public ResponseEntity<Notification> createTestNotification(
//            @PathVariable Long studentId) {
//
//        Notification notification = notificationService.createNotification(
//                studentId,
//                "Welcome to Placement Portal",
//                "Your notification system is working successfully!",
//                "GENERAL"
//        );
//
//        return ResponseEntity.ok(notification);
//    }
//    @GetMapping("/{studentId}/test")
//    public ResponseEntity<Notification> createTestNotificationFromBrowser(
//            @PathVariable Long studentId) {
//
//        Notification notification = notificationService.createNotification(
//                studentId,
//                "Welcome to Placement Portal",
//                "Your notification system is working successfully!",
//                "GENERAL"
//        );
//
//        return ResponseEntity.ok(notification);
//    }
 // Temporary Placement Notification Test
//    @PostMapping("/{studentId}/placement-test")
//    public ResponseEntity<String> sendPlacementTest(
//            @PathVariable Long studentId) {
//
//        Student student = studentRepository.findById(studentId)
//                .orElseThrow(() ->
//                        new RuntimeException("Student not found"));
//
//        String studentName = student.getUser().getName();
//        String email = student.getUser().getEmail();
//
//        String message = "Congratulations " + studentName
//                + "! You have been placed at TCS as Java Developer"
//                + " with a package of ₹6 LPA.";
//
//        // In-app notification
//        notificationService.createNotification(
//                studentId,
//                "Placement Announcement",
//                message,
//                "PLACEMENT"
//        );
//
//        // Email notification
//        if (email != null && !email.isBlank()) {
//            try {
//                emailService.sendEmail(
//                        email,
//                        "Congratulations! You are Placed",
//                        message
//                );
//            } catch (Exception e) {
//                System.err.println(
//                        "Placement test email failed: " + e.getMessage()
//                );
//            }
//        }
//
//        return ResponseEntity.ok(
//                "Placement test notification and email sent successfully");
//    }
}
