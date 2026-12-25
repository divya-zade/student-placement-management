
package com.placement.controller.student;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.InterviewDTO;
import com.placement.service.student.InterviewService;

@RestController
@RequestMapping("/api/student")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    // Get all interviews of a student
    @GetMapping("/interviews/{studentId}")
    public ResponseEntity<?> getStudentInterviews(
            @PathVariable Long studentId) {

        try {

            List<InterviewDTO> interviews =
                    interviewService.getStudentInterviews(studentId);

            return ResponseEntity.ok(interviews);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Unable to load interview details."
                    ));
        }
    }

    // Get upcoming interview count
    @GetMapping("/interviews/{studentId}/upcoming-count")
    public ResponseEntity<Long> getUpcomingInterviewCount(
            @PathVariable Long studentId) {

        long count =
                interviewService.getUpcomingInterviewCount(studentId);

        return ResponseEntity.ok(count);
    }
}
