
package com.placement.service.student;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.StudentProfileDTO;
import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;

@Service
public class StudentProfileService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentProfileService(
            StudentRepository studentRepository,
            UserRepository userRepository) {

        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public StudentProfileDTO getStudentProfile(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                    new RuntimeException("Student profile not found."));

        User user = student.getUser();

        StudentProfileDTO dto = new StudentProfileDTO();

        dto.setId(student.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setEnrollmentNumber(student.getEnrollmentNumber());
        dto.setPhone(student.getPhone());
        dto.setDepartment(student.getDepartment());
        dto.setPassingYear(student.getPassingYear());
        dto.setCgpa(student.getCgpa());

        return dto;
    }

    @Transactional
    public StudentProfileDTO updateStudentProfile(
            Long studentId, StudentProfileDTO request) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                    new RuntimeException("Student profile not found."));

        User user = student.getUser();

        if (request.getName() == null ||
                request.getName().isBlank()) {
            throw new RuntimeException("Name cannot be empty.");
        }

        user.setName(request.getName().trim());
        student.setPhone(request.getPhone());
        student.setDepartment(request.getDepartment());
        student.setPassingYear(request.getPassingYear());
        student.setCgpa(request.getCgpa());

        userRepository.save(user);
        studentRepository.save(student);

        return getStudentProfile(studentId);
    }
}
