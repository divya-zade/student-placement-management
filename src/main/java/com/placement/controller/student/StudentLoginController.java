
package com.placement.controller.student;

import java.util.Map;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.placement.entity.User;
import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.service.student.StudentLoginService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/student")
public class StudentLoginController {

    private final StudentLoginService loginService;
    private final StudentRepository studentRepository;

    public StudentLoginController(
            StudentLoginService loginService,
            StudentRepository studentRepository) {

        this.loginService = loginService;
        this.studentRepository = studentRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginStudent(
            @RequestBody LoginRequest request) {

        try {
            User user = loginService.loginStudent(
                    request.getEmail(),
                    request.getPassword()
            );

            Student student = studentRepository.findByUserEmail(
                    request.getEmail()
            );

            if (student == null) {
                throw new RuntimeException("Student profile not found.");
            }

            return ResponseEntity.ok(
                    Map.of(
                        "studentId", student.getId(),
                        "name", user.getName(),
                        "message", "Login successful."
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                        Map.of(
                            "message",
                            e.getMessage()
                        )
                    );
        }
    }

    public static class LoginRequest {

        private String email;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
