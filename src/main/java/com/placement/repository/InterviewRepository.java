package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Interview;
import java.time.LocalDateTime;
public interface InterviewRepository
        extends JpaRepository<Interview, Long> {

    List<Interview> findByApplicationId(Long applicationId);

    List<Interview> findByInterviewStatus(String status);

    List<Interview> findByInterviewResult(String result);

    List<Interview> findByApplicationStudentId(Long studentId);
    List<Interview> findByApplicationStudentIdAndInterviewDateGreaterThanEqualAndInterviewStatusNotIn(
            Long studentId,
            LocalDateTime currentDateTime,
            List<String> excludedStatuses
    );
}