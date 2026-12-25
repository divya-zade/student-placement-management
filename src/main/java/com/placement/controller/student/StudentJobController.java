
package com.placement.controller.student;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placement.dto.StudentJobDTO;
import com.placement.entity.Job;
import com.placement.service.StudentJobService;

@RestController
@RequestMapping("/api/student")
public class StudentJobController {

    private final StudentJobService studentJobService;

    public StudentJobController(StudentJobService studentJobService) {
        this.studentJobService = studentJobService;
    }

    @GetMapping("/jobs")
    public List<StudentJobDTO> getAvailableJobs() {

        List<Job> jobs = studentJobService.getAvailableJobs();

        return jobs.stream().map(job -> {

            StudentJobDTO dto = new StudentJobDTO();
            
            dto.setId(job.getId());

            dto.setJobTitle(job.getJobTitle());

            dto.setCompanyName(
            	    job.getCompany() != null
            	        ? job.getCompany().getCompanyName()
            	        : job.getExternalCompanyName() != null
            	            ? job.getExternalCompanyName()
            	            : "Company"
            	);
            dto.setJobDescription(job.getJobDescription());
            dto.setRequiredSkills(job.getRequiredSkills());
            dto.setLocation(job.getLocation());
            dto.setSalary(job.getSalary());

            dto.setApplicationDeadline(
                job.getApplicationDeadline() != null
                    ? job.getApplicationDeadline().toString()
                    : "Not specified"
            );

            dto.setJobStatus(job.getJobStatus());
            
            dto.setEmploymentType(job.getEmploymentType());

            dto.setWorkMode(job.getWorkMode());

            dto.setSourceName(job.getSourceName());

            dto.setExternalApplyUrl(job.getExternalApplyUrl());

            return dto;

        }).toList();
    }
}
