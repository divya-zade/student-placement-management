
package com.placement.service.student;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placement.dto.InterviewDTO;
import com.placement.entity.Interview;
import com.placement.repository.InterviewRepository;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;

    public InterviewService(
            InterviewRepository interviewRepository) {
        this.interviewRepository = interviewRepository;
    }

    // Get all interviews of a student
    @Transactional(readOnly = true)
    public List<InterviewDTO> getStudentInterviews(Long studentId) {

        List<Interview> interviews =
                interviewRepository.findByApplicationStudentId(studentId);

        return interviews.stream().map(interview -> {

            InterviewDTO dto = new InterviewDTO();

            dto.setId(interview.getId());
            dto.setInterviewRound(interview.getInterviewRound());
            dto.setInterviewDate(interview.getInterviewDate());
            dto.setInterviewMode(interview.getInterviewMode());
            dto.setInterviewStatus(interview.getInterviewStatus());
            dto.setInterviewResult(interview.getInterviewResult());
            dto.setFeedback(interview.getFeedback());
            dto.setMeetingLink(interview.getMeetingLink());
            dto.setInterviewLocation(interview.getInterviewLocation());

            if (interview.getApplication() != null) {

                if (interview.getApplication().getJob() != null) {

                    dto.setJobTitle(
                            interview.getApplication()
                                    .getJob().getJobTitle());

                    if (interview.getApplication()
                            .getJob().getCompany() != null) {

                        dto.setCompanyName(
                                interview.getApplication()
                                        .getJob().getCompany()
                                        .getCompanyName());

                    } else {
                        dto.setCompanyName("Company");
                    }
                }
            }

            return dto;

        }).toList();
    }

    // Count upcoming interviews
    @Transactional(readOnly = true)
    public long getUpcomingInterviewCount(Long studentId) {

        List<Interview> upcomingInterviews =
                interviewRepository
                    .findByApplicationStudentIdAndInterviewDateGreaterThanEqualAndInterviewStatusNotIn(
                        studentId,
                        LocalDateTime.now(),
                        Arrays.asList("COMPLETED", "CANCELLED")
                    );

        return upcomingInterviews.size();
    }
}
