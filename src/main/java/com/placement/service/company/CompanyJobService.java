
package com.placement.service.company;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import com.placement.dto.CompanyJobDTO;

import com.placement.dto.JobPostDTO;
import com.placement.entity.Company;
import com.placement.entity.Job;
import com.placement.repository.CompanyRepository;
import com.placement.repository.JobRepository;
import java.util.List;
import com.placement.service.NotificationService;
import com.placement.service.EmailService;
import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.repository.StudentNotificationPreferenceRepository;
import com.placement.entity.StudentNotificationPreference;
@Service
public class CompanyJobService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final StudentRepository studentRepository;
    private final StudentNotificationPreferenceRepository preferenceRepository;
    public CompanyJobService(
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            NotificationService notificationService,
            EmailService emailService,
            StudentRepository studentRepository,
            StudentNotificationPreferenceRepository preferenceRepository) {

        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.studentRepository = studentRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional
    public Job postJob(Long companyId, JobPostDTO dto) {

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        if (!"APPROVED".equalsIgnoreCase(company.getApprovalStatus())) {
            throw new RuntimeException("Company is not approved");
        }

        Job job = new Job();
        job.setJobTitle(dto.getJobTitle());
        job.setJobDescription(dto.getJobDescription());
        job.setRequiredSkills(dto.getRequiredSkills());
        job.setMinimumCgpa(dto.getMinimumCgpa());
        job.setPassingYear(dto.getPassingYear());
        job.setExperienced(dto.getExperienced());
        job.setRelocationRequired(dto.getRelocationRequired());
        job.setLocation(dto.getLocation());
        job.setSalary(dto.getSalary());
        job.setApplicationDeadline(dto.getApplicationDeadline());
        job.setEmploymentType(dto.getEmploymentType());
        job.setWorkMode(dto.getWorkMode());
        
        // Keep your existing DTO-to-Job field assignments here.
        // Do not remove the existing set methods from your old postJob().

        job.setJobStatus("OPEN");
        job.setCompany(company);

        Job savedJob = jobRepository.save(job);

        // Get only approved students
        List<Student> students =
                studentRepository.findByApprovalStatus("APPROVED");

        String message = "A new job opportunity is available: "
                + savedJob.getJobTitle()
                + " at " + company.getCompanyName() + ".";

        for (Student student : students) {

            StudentNotificationPreference preference =
                    preferenceRepository.findByStudentId(student.getId())
                            .orElse(null);

            // No preference record means all settings are ON by default
            boolean jobAlertsEnabled =
                    preference == null || preference.isJobAlerts();

            boolean emailNotificationsEnabled =
                    preference == null || preference.isEmailNotifications();

            // Stop both notifications if Job Alerts are OFF
            if (!jobAlertsEnabled) {
                continue;
            }

            // In-app notification
            notificationService.createNotification(
                    student.getId(),
                    "New Job Posted",
                    message,
                    "JOB"
            );

            // Email notification only if Email Notifications are ON
            if (emailNotificationsEnabled
                    && student.getUser() != null
                    && student.getUser().getEmail() != null
                    && !student.getUser().getEmail().isBlank()) {

                try {
                    emailService.sendEmail(
                            student.getUser().getEmail(),
                            "New Job Opportunity - " + savedJob.getJobTitle(),
                            message
                    );
                } catch (Exception e) {
                    System.err.println(
                            "Job notification email failed: " + e.getMessage()
                    );
                }
            }
        }
        return savedJob;
    }

@Transactional(readOnly = true)
public List<CompanyJobDTO> getCompanyJobs(Long companyId) {

    if (!companyRepository.existsById(companyId)) {
        throw new RuntimeException("Company not found.");
    }

    List<Job> jobs = jobRepository.findByCompanyId(companyId);

    return jobs.stream().map(job -> {

        CompanyJobDTO dto = new CompanyJobDTO();

        dto.setId(job.getId());
        dto.setJobTitle(job.getJobTitle());
        dto.setJobDescription(job.getJobDescription());
        dto.setRequiredSkills(job.getRequiredSkills());
        dto.setMinimumCgpa(job.getMinimumCgpa());
        dto.setPassingYear(job.getPassingYear());
        dto.setExperienced(job.getExperienced());
        dto.setRelocationRequired(job.getRelocationRequired());
        dto.setLocation(job.getLocation());
        dto.setSalary(job.getSalary());
        dto.setApplicationDeadline(job.getApplicationDeadline());
        dto.setJobStatus(job.getJobStatus());
        dto.setEmploymentType(job.getEmploymentType());
        dto.setWorkMode(job.getWorkMode());
        dto.setSourceName(job.getSourceName());
        dto.setExternalCompanyName(job.getExternalCompanyName());
        dto.setExternalApplyUrl(job.getExternalApplyUrl());

        return dto;

    }).toList();
}

    @Transactional
    public void closeJob(Long companyId, Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                    new RuntimeException("Job not found."));

        if (job.getCompany() == null ||
                !job.getCompany().getId().equals(companyId)) {
            throw new RuntimeException(
                    "You are not authorized to close this job.");
        }

        if (!"OPEN".equalsIgnoreCase(job.getJobStatus())) {
            throw new RuntimeException(
                    "This job is already closed.");
        }

        job.setJobStatus("CLOSED");

        jobRepository.save(job);
    }
    @Transactional
    public void reopenJob(Long companyId, Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                    new RuntimeException("Job not found."));

        if (job.getCompany() == null ||
                !job.getCompany().getId().equals(companyId)) {
            throw new RuntimeException(
                    "You are not authorized to reopen this job.");
        }

        if (!"CLOSED".equalsIgnoreCase(job.getJobStatus())) {
            throw new RuntimeException(
                    "Only closed jobs can be reopened.");
        }

        if (job.getApplicationDeadline() != null &&
                job.getApplicationDeadline().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException(
                    "Cannot reopen this job because its application deadline has passed.");
        }

        job.setJobStatus("OPEN");
        jobRepository.save(job);
    }
    @Transactional
    public Job updateJob(Long companyId, Long jobId, JobPostDTO dto) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                    new RuntimeException("Job not found."));

        if (job.getCompany() == null ||
                !job.getCompany().getId().equals(companyId)) {
            throw new RuntimeException(
                    "You are not authorized to edit this job.");
        }

        job.setJobTitle(dto.getJobTitle());
        job.setJobDescription(dto.getJobDescription());
        job.setRequiredSkills(dto.getRequiredSkills());
        job.setMinimumCgpa(dto.getMinimumCgpa());
        job.setPassingYear(dto.getPassingYear());
        job.setExperienced(dto.getExperienced());
        job.setRelocationRequired(dto.getRelocationRequired());
        job.setLocation(dto.getLocation());
        job.setSalary(dto.getSalary());
        job.setApplicationDeadline(dto.getApplicationDeadline());
        job.setEmploymentType(dto.getEmploymentType());
        job.setWorkMode(dto.getWorkMode());

        return jobRepository.save(job);
    }
}
