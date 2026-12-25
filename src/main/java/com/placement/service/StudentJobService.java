
package com.placement.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.placement.entity.Job;
import com.placement.repository.JobRepository;

@Service
public class StudentJobService {

    private final JobRepository jobRepository;

    public StudentJobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getAvailableJobs() {

        return jobRepository.findByJobStatus("OPEN")
                .stream()
                .filter(job -> job.getApplicationDeadline() == null
                        || !job.getApplicationDeadline().isBefore(LocalDate.now()))
                .toList();
    }
}
