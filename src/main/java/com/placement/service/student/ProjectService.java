package com.placement.service.student;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.placement.dto.ProjectDTO;
import com.placement.entity.Project;
import com.placement.repository.ProjectRepository;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<ProjectDTO> getProjectsByStudent(Long studentId) {

        List<Project> projects =
                projectRepository.findByStudentId(studentId);

        return projects.stream()
                .map(project -> new ProjectDTO(
                        project.getId(),
                        project.getProjectTitle(),
                        project.getDescription(),
                        project.getTechnologiesUsed(),
                        project.getProjectUrl()
                ))
                .collect(Collectors.toList());
    }

    public Project saveProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}