
package com.placement.service.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.AdminInterviewRequestDTO;
import com.placement.entity.Application;
import com.placement.entity.Interview;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.InterviewRepository;
import com.placement.dto.AdminInterviewUpdateDTO;
import com.placement.service.NotificationService;
import com.placement.service.EmailService;
import com.placement.entity.Student;
@Service
public class AdminInterviewService {

    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public AdminInterviewService(
            ApplicationRepository applicationRepository,
            InterviewRepository interviewRepository,
            NotificationService notificationService,
            EmailService emailService) {

        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Transactional
    public Interview scheduleInterview(
            AdminInterviewRequestDTO request) {

        Application application = applicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() ->
                    new RuntimeException("Application not found."));

        Interview interview = new Interview();

        interview.setApplication(application);
        interview.setInterviewRound(request.getInterviewRound());
        interview.setInterviewDate(request.getInterviewDate());
        interview.setInterviewMode(request.getInterviewMode());

        // Save Meeting Link for ONLINE interview
        if ("ONLINE".equalsIgnoreCase(request.getInterviewMode())) {

            interview.setMeetingLink(request.getMeetingLink());
            interview.setInterviewLocation(null);

        }
        // Save Location for OFFLINE interview
        else if ("OFFLINE".equalsIgnoreCase(request.getInterviewMode())) {

            interview.setInterviewLocation(request.getInterviewLocation());
            interview.setMeetingLink(null);
        }

        interview.setInterviewStatus(
                request.getInterviewStatus() == null ||
                request.getInterviewStatus().isBlank()
                        ? "SCHEDULED"
                        : request.getInterviewStatus()
        );

        Interview savedInterview = interviewRepository.save(interview);

        Student student = application.getStudent();

        String message = "Your interview has been scheduled for "
                + savedInterview.getInterviewRound()
                + " on "
                + savedInterview.getInterviewDate()
                + ". Mode: "
                + savedInterview.getInterviewMode();

        if ("ONLINE".equalsIgnoreCase(savedInterview.getInterviewMode())) {
            message += ". Meeting Link: " + savedInterview.getMeetingLink();
        } else if ("OFFLINE".equalsIgnoreCase(savedInterview.getInterviewMode())) {
            message += ". Interview Location: " + savedInterview.getInterviewLocation();
        }

        // In-App Notification
        notificationService.createNotification(
                student.getId(),
                "Interview Scheduled",
                message,
                "INTERVIEW"
        );

        // Email Notification
        if (student.getUser() != null
                && student.getUser().getEmail() != null
                && !student.getUser().getEmail().isBlank()) {

            try {
                emailService.sendEmail(
                        student.getUser().getEmail(),
                        "Interview Scheduled - " + savedInterview.getInterviewRound(),
                        message
                );
            } catch (Exception e) {
                System.err.println("Interview notification email failed: " + e.getMessage());
            }
        }

        return savedInterview;
    }
    @Transactional
    public Interview updateInterview(
            Long interviewId,
            AdminInterviewUpdateDTO request) {

        Interview interview = interviewRepository
                .findById(interviewId)
                .orElseThrow(() -> new RuntimeException(
                        "Interview not found"));

        interview.setInterviewStatus(
                request.getInterviewStatus());

        interview.setInterviewResult(
                request.getInterviewResult());

        interview.setFeedback(
                request.getFeedback());

        Interview savedInterview = interviewRepository.save(interview);

        Student student = savedInterview.getApplication().getStudent();

        String message = "Your interview has been updated. "
                + "Round: " + savedInterview.getInterviewRound()
                + ", Status: " + savedInterview.getInterviewStatus()
                + ", Result: " + savedInterview.getInterviewResult();

        if (savedInterview.getFeedback() != null
                && !savedInterview.getFeedback().isBlank()) {
            message += ", Feedback: " + savedInterview.getFeedback();
        }

        // In-App Notification
        notificationService.createNotification(
                student.getId(),
                "Interview Updated",
                message,
                "INTERVIEW"
        );

        // Email Notification
        if (student.getUser() != null
                && student.getUser().getEmail() != null
                && !student.getUser().getEmail().isBlank()) {

            try {
                emailService.sendEmail(
                        student.getUser().getEmail(),
                        "Interview Updated - " + savedInterview.getInterviewRound(),
                        message
                );
            } catch (Exception e) {
                System.err.println(
                        "Interview update email failed: " + e.getMessage()
                );
            }
        }

        return savedInterview;
    }
}
