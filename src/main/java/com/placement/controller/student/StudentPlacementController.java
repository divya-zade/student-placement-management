
package com.placement.controller.student;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placement.dto.StudentPlacementResponseDTO;
import com.placement.service.student.StudentPlacementService;

@RestController
@RequestMapping("/api/student/placements")
public class StudentPlacementController {

    private final StudentPlacementService studentPlacementService;

    public StudentPlacementController(
            StudentPlacementService studentPlacementService) {
        this.studentPlacementService = studentPlacementService;
    }

    @GetMapping("/{studentId}")
    public List<StudentPlacementResponseDTO> getStudentPlacements(
            @PathVariable Long studentId) {

        return studentPlacementService.getStudentPlacements(studentId);
    }
}
