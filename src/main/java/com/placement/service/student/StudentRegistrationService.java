
package com.placement.service.student;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;

@Service
public class StudentRegistrationService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentRegistrationService(
            StudentRepository studentRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Student registerStudent(User user, Student student) {

        // Check duplicate enrollment number
        if (studentRepository.existsByEnrollmentNumber(
                student.getEnrollmentNumber())) {

            throw new RuntimeException(
                "This enrollment number is already registered!"
            );
        }

        // Encrypt password
        user.setPassword(
            passwordEncoder.encode(user.getPassword())
        );

        user.setRole("STUDENT");

        // Save user
        User savedUser = userRepository.save(user);
        
     // Set default approval status
        student.setApprovalStatus("PENDING");

        // Connect student with user
        student.setUser(savedUser);

        // Save student
        return studentRepository.save(student);
    }
}
