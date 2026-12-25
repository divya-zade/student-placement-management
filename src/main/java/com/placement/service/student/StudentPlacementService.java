
package com.placement.service.student;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.StudentPlacementResponseDTO;
import com.placement.entity.PlacementHistory;
import com.placement.repository.PlacementHistoryRepository;

@Service
public class StudentPlacementService {

    private final PlacementHistoryRepository placementHistoryRepository;

    public StudentPlacementService(
            PlacementHistoryRepository placementHistoryRepository) {
        this.placementHistoryRepository = placementHistoryRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentPlacementResponseDTO> getStudentPlacements(Long studentId) {

        List<PlacementHistory> histories =
                placementHistoryRepository.findByApplicationStudentId(studentId);

        return histories.stream()
                .map(history -> new StudentPlacementResponseDTO(
                        history.getId(),
                        history.getApplication().getStudent()
                                .getUser().getName(),
                        history.getApplication().getJob()
                                .getCompany().getCompanyName(),
                        history.getDesignation(),
                        history.getPackageAmount(),
                        history.getPlacementDate(),
                        history.getPlacementStatus()
                ))
                .collect(Collectors.toList());
    }
}
