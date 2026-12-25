package com.placement.controller.student;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.placement.dto.EducationDTO;
import com.placement.entity.Education;
import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.service.student.EducationService;

@RestController
@RequestMapping("/api/student/education")
@CrossOrigin
public class EducationController {

    private final EducationService educationService;
    private final StudentRepository studentRepository;

    public EducationController(
            EducationService educationService,
            StudentRepository studentRepository) {

        this.educationService = educationService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{studentId}")
    public List<EducationDTO> getEducation(
            @PathVariable Long studentId) {

        return educationService.getEducationByStudent(studentId);
    }

    @PostMapping("/{studentId}")
    public EducationDTO addEducation(
            @PathVariable Long studentId,
            @RequestBody Education education) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        education.setId(null);
        education.setStudent(student);

        Education saved = educationService.saveEducation(education);

        return new EducationDTO(
                saved.getId(),
                saved.getQualification(),
                saved.getInstituteName(),
                saved.getPassingYear(),
                saved.getPercentage()
        );
    }

    @DeleteMapping("/{id}")
    public String deleteEducation(@PathVariable Long id) {

        educationService.deleteEducation(id);

        return "Education record deleted successfully";
    }
}