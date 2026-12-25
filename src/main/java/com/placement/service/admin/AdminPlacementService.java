package com.placement.service.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.AdminPlacementRequestDTO;
import com.placement.entity.Application;
import com.placement.entity.PlacementHistory;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.PlacementHistoryRepository;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import com.placement.entity.Student;
import com.placement.service.NotificationService;
import com.placement.service.EmailService;
@Service
public class AdminPlacementService {

    private final ApplicationRepository applicationRepository;
    private final PlacementHistoryRepository placementHistoryRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public AdminPlacementService(
            ApplicationRepository applicationRepository,
            PlacementHistoryRepository placementHistoryRepository,
            NotificationService notificationService,
            EmailService emailService) {

        this.applicationRepository = applicationRepository;
        this.placementHistoryRepository = placementHistoryRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Transactional
    public String addPlacement(AdminPlacementRequestDTO request) {

        // Find application
        Application application = applicationRepository
                .findById(request.getApplicationId())
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Application not found"));

        // Check selection status
        if (!"SELECTED".equalsIgnoreCase(
                application.getApplicationStatus())) {

            throw new IllegalArgumentException(
                    "Student is not selected");
        }

        // Check duplicate placement
        if (placementHistoryRepository.existsByApplicationId(
                request.getApplicationId())) {

            throw new IllegalArgumentException(
                    "Placement already added");
        }

        // Validate placement details
        if (request.getDesignation() == null
                || request.getDesignation().isBlank()
                || request.getPackageAmount() == null
                || request.getPackageAmount() <= 0
                || request.getPlacementDate() == null) {

            throw new IllegalArgumentException(
                    "Enter valid placement details");
        }

        // Create placement history
        PlacementHistory history = new PlacementHistory();

        history.setApplication(application);
        history.setDesignation(request.getDesignation());
        history.setPackageAmount(request.getPackageAmount());
        history.setPlacementDate(request.getPlacementDate());
        history.setPlacementStatus("PLACED");

     // Save placement in database
        PlacementHistory savedHistory =
                placementHistoryRepository.save(history);

        // Get student details
        Student student = application.getStudent();

        String studentName = student.getUser().getName();
        String companyName = application.getJob().getCompany() != null
                ? application.getJob().getCompany().getCompanyName()
                : application.getJob().getExternalCompanyName();

        String message = "Congratulations " + studentName
                + "! You have been placed at " + companyName
                + " as " + savedHistory.getDesignation()
                + " with a package of ₹"
                + savedHistory.getPackageAmount() + " LPA.";

        // In-app notification
        notificationService.createNotification(
                student.getId(),
                "Placement Announcement",
                message,
                "PLACEMENT"
        );

        // Email notification
        if (student.getUser().getEmail() != null
                && !student.getUser().getEmail().isBlank()) {

            try {
                emailService.sendEmail(
                        student.getUser().getEmail(),
                        "Congratulations! You are Placed",
                        message
                );
            } catch (Exception e) {
                System.err.println(
                        "Placement notification email failed: "
                        + e.getMessage()
                );
            }
        }

        return "Placement added successfully!";
    }
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSelectedApplications() {

        List<Application> applications =
                applicationRepository.findByApplicationStatus("SELECTED");

        return applications.stream()
                .filter(application ->
                    !placementHistoryRepository.existsByApplicationId(
                        application.getId()))
                .map(application -> {

                    Map<String, Object> data = new HashMap<>();

                    data.put("applicationId", application.getId());
                    data.put("applicationStatus",
                            application.getApplicationStatus());

                    if (application.getStudent() != null) {
                        data.put("studentName",
                                application.getStudent().getUser().getName());

                        data.put("studentEmail",
                                application.getStudent().getUser().getEmail());
                    }

                    if (application.getJob() != null) {
                        data.put("jobTitle",
                                application.getJob().getJobTitle());

                        if (application.getJob().getCompany() != null) {
                            data.put("companyName",
                                    application.getJob().getCompany()
                                            .getCompanyName());
                        } else {
                            data.put("companyName",
                                    application.getJob().getExternalCompanyName());
                        }
                    }

                    return data;
                })
                .toList();
    }

 // GET ALL PLACEMENT HISTORY

 @Transactional(readOnly = true)
 public List<PlacementHistory> getPlacementHistory() {

     // Fetch all placement records from database
     return placementHistoryRepository.findAll();
 }
}