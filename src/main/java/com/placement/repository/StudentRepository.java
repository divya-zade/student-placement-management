package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Student findByEnrollmentNumber(String enrollmentNumber);

    boolean existsByEnrollmentNumber(String enrollmentNumber);

    Student findByUserEmail(String email);
    
    List<Student> findByApprovalStatus(String approvalStatus);
}