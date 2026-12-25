
package com.placement.controller.company;

import java.util.Map;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.JobPostDTO;
import com.placement.entity.Job;
import com.placement.service.company.CompanyJobService;
import java.util.List;
import com.placement.dto.CompanyJobDTO;
@RestController
@RequestMapping("/api/company")
public class CompanyJobController {

    private final CompanyJobService companyJobService;

    public CompanyJobController(CompanyJobService companyJobService) {
        this.companyJobService = companyJobService;
    }

    @PostMapping("/jobs/{companyId}")
    public ResponseEntity<Map<String, Object>> postJob(
            @PathVariable Long companyId,
            @RequestBody JobPostDTO dto) {

        try {
            Job job = companyJobService.postJob(companyId, dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                        "message", "Job posted successfully!",
                        "jobId", job.getId()
                    ));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @GetMapping("/jobs/{companyId}")
    public ResponseEntity<?> getCompanyJobs(
            @PathVariable Long companyId) {

        try {
            List<CompanyJobDTO> jobs = companyJobService.getCompanyJobs(companyId);

            return ResponseEntity.ok(jobs);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @PutMapping("/jobs/{companyId}/{jobId}/close")
    public ResponseEntity<Map<String, String>> closeJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId) {

        try {

            companyJobService.closeJob(companyId, jobId);

            return ResponseEntity.ok(
                    Map.of("message", "Job closed successfully."));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @PutMapping("/jobs/{companyId}/{jobId}/reopen")
    public ResponseEntity<Map<String, String>> reopenJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId) {
        try {
            companyJobService.reopenJob(companyId, jobId);
            return ResponseEntity.ok(
                    Map.of("message", "Job reopened successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @PutMapping("/jobs/{companyId}/{jobId}")
    public ResponseEntity<?> updateJob(
            @PathVariable Long companyId,
            @PathVariable Long jobId,
            @RequestBody JobPostDTO dto) {

        try {

            Job updatedJob =
                    companyJobService.updateJob(companyId, jobId, dto);

            return ResponseEntity.ok(
                    Map.of(
                        "message", "Job updated successfully!",
                        "jobId", updatedJob.getId()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
