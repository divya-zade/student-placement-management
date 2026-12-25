
package com.placement.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.entity.Job;
import com.placement.repository.JobRepository;

@Service
public class ExternalJobImportService {

    private final JobRepository jobRepository;
    private final ObjectMapper objectMapper;

    private final RestClient restClient = RestClient.create();

    public ExternalJobImportService(
            JobRepository jobRepository,
            ObjectMapper objectMapper) {

        this.jobRepository = jobRepository;
        this.objectMapper = objectMapper;
    }

    public int importGreenhouseJobs(
            String boardToken,
            String companyName) {

        String apiUrl =
                "https://boards-api.greenhouse.io/v1/boards/"
                + boardToken + "/jobs?content=true";

        String response = restClient.get()
                .uri(apiUrl)
                .retrieve()
                .body(String.class);

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode jobs = root.path("jobs");

            List<Job> newJobs = new ArrayList<>();

            for (JsonNode item : jobs) {

                String applyUrl =
                        item.path("absolute_url").asText("");

                if (applyUrl.isBlank()) {
                    continue;
                }

                // Skip duplicate jobs
                if (jobRepository.existsByExternalApplyUrl(applyUrl)) {
                    continue;
                }

                Job job = new Job();

                job.setJobTitle(
                        item.path("title").asText("Untitled Job"));

                job.setJobDescription(
                        item.path("content").asText(""));

                job.setLocation(
                        item.path("location")
                            .path("name").asText("Not specified"));

                job.setExternalCompanyName(companyName);

                job.setSourceName("Greenhouse");

                job.setExternalApplyUrl(applyUrl);

                job.setJobStatus("OPEN");

                // Greenhouse response may not specify these details
                job.setEmploymentType("NOT_SPECIFIED");
                job.setWorkMode("NOT_SPECIFIED");

                newJobs.add(job);
            }

            jobRepository.saveAll(newJobs);

            return newJobs.size();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to process Greenhouse job data.", e);
        }
    }
}
