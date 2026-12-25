package com.placement.service.student;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.entity.User;
import com.placement.entity.Student;
import com.placement.repository.UserRepository;
import com.placement.repository.StudentRepository;

@Service
public class StudentLoginService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentLoginService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User loginStudent(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException(
                "Invalid email or password. Please try again."
            );
        }

        if (!"STUDENT".equals(user.getRole())) {
            throw new RuntimeException(
                "Invalid email or password. Please try again."
            );
        }
       
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException(
                "Invalid email or password. Please try again."
            );
        }

        // Fetch student details
        Student student = studentRepository.findByUserEmail(email);

        if (student == null) {
            throw new RuntimeException(
                "Student profile not found. Please contact administrator."
            );
        }

        // Check approval status
        if (!"APPROVED".equals(student.getApprovalStatus())) {

            if ("PENDING".equals(student.getApprovalStatus())) {
                throw new RuntimeException(
                    "Your account is waiting for admin approval."
                );
            }

            if ("REJECTED".equals(student.getApprovalStatus())) {
                throw new RuntimeException(
                    "Your registration has been rejected. Please contact administrator."
                );
            }

            throw new RuntimeException(
                "Your account is not approved. Please contact administrator."
            );
        }

        return user;
    }
}