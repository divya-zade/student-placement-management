package com.placement.service.student;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.placement.dto.EducationDTO;
import com.placement.entity.Education;
import com.placement.repository.EducationRepository;

@Service
public class EducationService {

    private final EducationRepository educationRepository;

    public EducationService(EducationRepository educationRepository) {
        this.educationRepository = educationRepository;
    }

    public List<EducationDTO> getEducationByStudent(Long studentId) {

        List<Education> educationList =
                educationRepository.findByStudentId(studentId);

        return educationList.stream()
                .map(education -> new EducationDTO(
                        education.getId(),
                        education.getQualification(),
                        education.getInstituteName(),
                        education.getPassingYear(),
                        education.getPercentage()
                ))
                .collect(Collectors.toList());
    }

    public Education saveEducation(Education education) {
        return educationRepository.save(education);
    }

    public void deleteEducation(Long id) {
        educationRepository.deleteById(id);
    }
}