
package com.placement.service.company;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.CompanyApplicationDTO;
import com.placement.entity.Application;
import com.placement.repository.ApplicationRepository;
import com.placement.service.EmailService;
import com.placement.service.NotificationService;

@Service
public class CompanyApplicationService {

	private final ApplicationRepository applicationRepository;
	private final NotificationService notificationService;
	private final EmailService emailService;

	public CompanyApplicationService(
	        ApplicationRepository applicationRepository,
	        NotificationService notificationService,
	        EmailService emailService) {

	    this.applicationRepository = applicationRepository;
	    this.notificationService = notificationService;
	    this.emailService = emailService;
	}
    @Transactional(readOnly = true)
    public List<CompanyApplicationDTO> getCompanyApplications(
            Long companyId) {

        List<Application> applications =
                applicationRepository.findByJobCompanyId(companyId);

        return applications.stream().map(application -> {

            CompanyApplicationDTO dto = new CompanyApplicationDTO();

            dto.setApplicationId(application.getId());
            dto.setStudentName(
                    application.getStudent().getUser().getName());
            dto.setStudentEmail(
                    application.getStudent().getUser().getEmail());
            dto.setJobTitle(
                    application.getJob().getJobTitle());
            dto.setAppliedAt(application.getAppliedAt());
            dto.setApplicationStatus(
                    application.getApplicationStatus());
            dto.setCompanyRemarks(
                    application.getCompanyRemarks());
            return dto;

        }).toList();
    }
    @Transactional
    public void updateApplicationStatus(
            Long companyId,
            Long applicationId,
            String status,
            String remarks) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found."));

        // Check company ownership
        if (application.getJob() == null ||
                application.getJob().getCompany() == null ||
                !application.getJob().getCompany()
                        .getId().equals(companyId)) {

            throw new RuntimeException(
                    "You are not authorized to update this application.");
        }

        String updatedStatus = status == null
                ? ""
                : status.trim().toUpperCase();

        if (!List.of("SHORTLISTED", "REJECTED", "SELECTED")
                .contains(updatedStatus)) {

            throw new IllegalArgumentException(
                    "Invalid application status.");
        }

        String previousStatus = application.getApplicationStatus();

        application.setApplicationStatus(updatedStatus);

        if (remarks != null) {
            application.setCompanyRemarks(remarks.trim());
        }
        System.out.println("Previous Status: " + previousStatus);
        System.out.println("Updated Status: " + updatedStatus);
        applicationRepository.save(application);

        // Send notification only when status changes
        if (!updatedStatus.equalsIgnoreCase(
                previousStatus == null ? "" : previousStatus)) {

            Long studentId = application.getStudent().getId();

            String jobTitle = application.getJob().getJobTitle();

            String message = "Your application for "
                    + jobTitle + " has been updated to "
                    + updatedStatus + ".";
            System.out.println("SENDING NOTIFICATION AND EMAIL");
            // In-App Notification
            notificationService.createNotification(
                    studentId,
                    "Application Status Updated",
                    message,
                    "APPLICATION");

            // Email Notification
            emailService.sendEmail(
                    application.getStudent().getUser().getEmail(),
                    "Application Status Updated",
                    message
            );
        }
    }
}
