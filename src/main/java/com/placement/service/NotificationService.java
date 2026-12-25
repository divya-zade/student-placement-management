
package com.placement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.entity.Notification;
import com.placement.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Create Notification
    public Notification createNotification(
            Long studentId,
            String title,
            String message,
            String notificationType) {

        Notification notification = new Notification();

        notification.setStudentId(studentId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    // Get All Notifications
    public List<Notification> getAllNotifications(Long studentId) {
        return notificationRepository
                .findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    // Get Unread Notifications
    public List<Notification> getUnreadNotifications(Long studentId) {
        return notificationRepository
                .findByStudentIdAndIsReadFalseOrderByCreatedAtDesc(studentId);
    }

    // Get Unread Count
    public long getUnreadCount(Long studentId) {
        return notificationRepository
                .countByStudentIdAndIsReadFalse(studentId);
    }

    // Mark Notification as Read
    @Transactional
    public boolean markAsRead(Long notificationId, Long studentId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElse(null);

        if (notification == null ||
                !notification.getStudentId().equals(studentId)) {
            return false;
        }

        notification.setRead(true);
        notificationRepository.save(notification);

        return true;
    }

    // Mark All Notifications as Read
    @Transactional
    public void markAllAsRead(Long studentId) {

        List<Notification> notifications =
                notificationRepository
                .findByStudentIdAndIsReadFalseOrderByCreatedAtDesc(studentId);

        for (Notification notification : notifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(notifications);
    }
}
