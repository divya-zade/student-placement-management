
package com.placement.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.entity.Application;
import com.placement.entity.Job;
import com.placement.entity.Student;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobRepository;
import com.placement.repository.StudentRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public Application applyForJob(Long studentId, Long jobId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                    new RuntimeException("Student account not found."));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                    new RuntimeException("Job not found."));

        if (!"OPEN".equalsIgnoreCase(job.getJobStatus())) {
            throw new RuntimeException(
                    "This job is currently not available.");
        }

        if (job.getApplicationDeadline() != null &&
                job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new RuntimeException(
                    "Application deadline has passed.");
        }

        if (job.getExternalApplyUrl() != null &&
                !job.getExternalApplyUrl().isBlank()) {
            throw new RuntimeException(
                    "Please apply through the original company website.");
        }

        if (applicationRepository.existsByStudentIdAndJobId(
                studentId, jobId)) {
            throw new RuntimeException(
                    "You have already applied for this job.");
        }

        Application application = new Application();

        application.setStudent(student);
        application.setJob(job);
        application.setAppliedAt(LocalDateTime.now());
        application.setApplicationStatus("APPLIED");

        return applicationRepository.save(application);
    }
    @Transactional
    public void withdrawApplication(Long studentId, Long applicationId) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                    new RuntimeException("Application not found."));

        // Check application ownership
        if (!application.getStudent().getId().equals(studentId)) {
            throw new RuntimeException(
                    "You are not authorized to withdraw this application.");
        }

        String status = application.getApplicationStatus();

        // Check application status
        if ("REJECTED".equalsIgnoreCase(status)
                || "SELECTED".equalsIgnoreCase(status)
                || "WITHDRAWN".equalsIgnoreCase(status)) {

            throw new RuntimeException(
                    "This application cannot be withdrawn.");
        }

        application.setApplicationStatus("WITHDRAWN");

        applicationRepository.save(application);
    }

public java.util.List<com.placement.dto.StudentApplicationDTO>
getStudentApplications(Long studentId) {

    return applicationRepository.findByStudentId(studentId)
            .stream()
            .map(application -> {

                com.placement.entity.Job job = application.getJob();

                com.placement.dto.StudentApplicationDTO dto =
                        new com.placement.dto.StudentApplicationDTO();

                dto.setApplicationId(application.getId());
                dto.setJobTitle(job.getJobTitle());

                if (job.getCompany() != null) {
                    dto.setCompanyName(
                            job.getCompany().getCompanyName());
                } else {
                    dto.setCompanyName(job.getExternalCompanyName());
                }

                dto.setLocation(job.getLocation());
                dto.setSalary(String.valueOf(job.getSalary()));
                dto.setAppliedAt(application.getAppliedAt());
                dto.setApplicationStatus(
                        application.getApplicationStatus());

                return dto;
            })
            .collect(java.util.stream.Collectors.toList());

		}
}
