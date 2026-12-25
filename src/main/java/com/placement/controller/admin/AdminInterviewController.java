
package com.placement.controller.admin;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.AdminInterviewRequestDTO;
import com.placement.entity.Interview;
import com.placement.service.admin.AdminInterviewService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.placement.dto.AdminInterviewUpdateDTO;

@RestController
@RequestMapping("/api/admin")
public class AdminInterviewController {

    private final AdminInterviewService interviewService;

    public AdminInterviewController(
            AdminInterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/interviews/schedule")
    public ResponseEntity<?> scheduleInterview(
            @RequestBody AdminInterviewRequestDTO request) {

        try {
            Interview interview =
                    interviewService.scheduleInterview(request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Interview scheduled successfully!",
                            "interviewId", interview.getId()
                    ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @PutMapping("/interviews/{interviewId}")
    public ResponseEntity<?> updateInterview(
            @PathVariable Long interviewId,
            @RequestBody AdminInterviewUpdateDTO request) {

        try {

            Interview interview = interviewService
                    .updateInterview(interviewId, request);

            return ResponseEntity.ok(Map.of(
                    "message", "Interview updated successfully!",
                    "interviewId", interview.getId()
            ));

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));
        }
    }
}
