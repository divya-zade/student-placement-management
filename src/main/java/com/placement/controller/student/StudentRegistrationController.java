
package com.placement.controller.student;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.StudentRegistrationDTO;
import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.service.student.StudentRegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/student")
public class StudentRegistrationController {

    private final StudentRegistrationService registrationService;

    public StudentRegistrationController(
            StudentRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerStudent(
            @Valid @RequestBody StudentRegistrationDTO dto) {

        try {

            User user = new User();
            user.setName(dto.getName());
            user.setEmail(dto.getEmail());
            user.setPassword(dto.getPassword());

            Student student = new Student();
            student.setEnrollmentNumber(dto.getEnrollmentNumber());
            student.setPhone(dto.getPhone());
            student.setDepartment(dto.getDepartment());
            student.setPassingYear(dto.getPassingYear());
            student.setCgpa(dto.getCgpa());

            registrationService.registerStudent(user, student);

            return ResponseEntity.ok(
                "Student registered successfully! Please login."
            );

        } catch (RuntimeException e) {

            if (e.getMessage() != null &&
                e.getMessage().contains("enrollment number")) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Duplicate Entry! This enrollment number is already registered. Please login instead.");
            }

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Registration failed. Please check your details and try again.");
        }
    }
}
