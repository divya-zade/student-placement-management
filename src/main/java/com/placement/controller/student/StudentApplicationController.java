
package com.placement.controller.student;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.entity.Application;
import com.placement.service.ApplicationService;
import com.placement.repository.ApplicationRepository;

@RestController
@RequestMapping("/api/student")
public class StudentApplicationController {

    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;

    public StudentApplicationController(
            ApplicationService applicationService,
            ApplicationRepository applicationRepository) {

        this.applicationService = applicationService;
        this.applicationRepository = applicationRepository;
    }

    // Apply for a job
    @PostMapping("/apply/{studentId}/{jobId}")
    public ResponseEntity<Map<String, Object>> applyForJob(
            @PathVariable Long studentId,
            @PathVariable Long jobId) {

        try {
            Application application =
                    applicationService.applyForJob(studentId, jobId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Application submitted successfully!",
                            "applicationId", application.getId(),
                            "status", application.getApplicationStatus()
                    ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Get student's applications
    @GetMapping("/applications/{studentId}")
    public ResponseEntity<List<Map<String, Object>>> getApplications(
            @PathVariable Long studentId) {

        List<Application> applications =
                applicationRepository.findByStudentId(studentId);

        List<Map<String, Object>> result = applications.stream()
                .map(application -> {

                    Map<String, Object> data = new HashMap<>();

                    data.put("applicationId", application.getId());
                    data.put("jobTitle",
                            application.getJob().getJobTitle());

                    data.put("companyName",
                            application.getJob().getCompany() != null
                            ? application.getJob().getCompany().getCompanyName()
                            : "Company");

                    data.put("appliedAt", application.getAppliedAt());
                    data.put("status",
                            application.getApplicationStatus());
                    data.put("adminRemarks",
                            application.getAdminRemarks());

                    return data;
                })
                .toList();

        return ResponseEntity.ok(result);
    }
 // Withdraw an application
    @PutMapping("/applications/{studentId}/{applicationId}/withdraw")
    public ResponseEntity<Map<String, String>> withdrawApplication(
            @PathVariable Long studentId,
            @PathVariable Long applicationId) {

        try {
            applicationService.withdrawApplication(
                    studentId, applicationId);

            return ResponseEntity.ok(
                    Map.of(
                        "message", "Application withdrawn successfully!",
                        "status", "WITHDRAWN"
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
