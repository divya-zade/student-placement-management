
package com.placement.controller.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placement.entity.Application;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.InterviewRepository;
@RestController
@RequestMapping("/api/admin")
public class AdminApplicationController {

	private final ApplicationRepository applicationRepository;
	private final InterviewRepository interviewRepository;

    public AdminApplicationController(
            ApplicationRepository applicationRepository,
            InterviewRepository interviewRepository) {

        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
    }

    @GetMapping("/applications")
    public List<Map<String, Object>> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(application -> {

                    Map<String, Object> data = new HashMap<>();

                    data.put("applicationId", application.getId());
                    data.put("applicationStatus",
                            application.getApplicationStatus());
                    data.put("adminRemarks",
                            application.getAdminRemarks());
                    List<Map<String, Object>> interviewDetails =
                            interviewRepository.findByApplicationId(application.getId())
                                    .stream()
                                    .map(interview -> {

                                        Map<String, Object> interviewData = new HashMap<>();

                                        interviewData.put("interviewId", interview.getId());
                                        interviewData.put("interviewRound", interview.getInterviewRound());
                                        interviewData.put("interviewDate", interview.getInterviewDate());
                                        interviewData.put("interviewMode", interview.getInterviewMode());
                                        interviewData.put("interviewStatus", interview.getInterviewStatus());
                                        interviewData.put("interviewResult", interview.getInterviewResult());
                                        interviewData.put("feedback", interview.getFeedback());

                                        return interviewData;
                                    })
                                    .toList();

                    data.put("interviews", interviewDetails);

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
                                    application.getJob()
                                            .getExternalCompanyName());
                        }
                    }

                    return data;
                })
                .toList();
    }
    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<Map<String, String>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody Map<String, String> request) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElse(null);

        if (application == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Application not found."));
        }

        String status = request.get("status");

        if (status == null ||
                !List.of("SHORTLISTED", "REJECTED", "SELECTED")
                        .contains(status.toUpperCase())) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid application status."));
        }

        application.setApplicationStatus(status.toUpperCase());
        applicationRepository.save(application);

        return ResponseEntity.ok(
                Map.of("message", "Application status updated successfully.")
        );
    }
    @GetMapping("/applications/count")
    public Map<String, Long> getTotalApplications() {

        long totalApplications = applicationRepository.count();

        return Map.of("totalApplications", totalApplications);
    }
    @PutMapping("/applications/{applicationId}/remarks")
    public ResponseEntity<Map<String, String>> updateAdminRemarks(
            @PathVariable Long applicationId,
            @RequestBody Map<String, String> request) {

        Application application = applicationRepository
                .findById(applicationId)
                .orElse(null);

        if (application == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Application not found."));
        }

        String remarks = request.get("adminRemarks");

        if (remarks == null || remarks.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Admin remarks cannot be empty."));
        }

        application.setAdminRemarks(remarks.trim());

        applicationRepository.save(application);

        return ResponseEntity.ok(
                Map.of("message", "Admin remarks updated successfully.")
        );
    }
}
