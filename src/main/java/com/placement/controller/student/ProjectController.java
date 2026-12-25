package com.placement.controller.student;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.placement.dto.ProjectDTO;
import com.placement.entity.Project;
import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.service.student.ProjectService;

@RestController
@RequestMapping("/api/student/projects")
@CrossOrigin
public class ProjectController {

    private final ProjectService projectService;
    private final StudentRepository studentRepository;

    public ProjectController(
            ProjectService projectService,
            StudentRepository studentRepository) {

        this.projectService = projectService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{studentId}")
    public List<ProjectDTO> getProjects(
            @PathVariable Long studentId) {

        return projectService.getProjectsByStudent(studentId);
    }

    @PostMapping("/{studentId}")
    public ProjectDTO addProject(
            @PathVariable Long studentId,
            @RequestBody Project project) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        project.setId(null);
        project.setStudent(student);

        Project saved = projectService.saveProject(project);

        return new ProjectDTO(
                saved.getId(),
                saved.getProjectTitle(),
                saved.getDescription(),
                saved.getTechnologiesUsed(),
                saved.getProjectUrl()
        );
    }

    @DeleteMapping("/{id}")
    public String deleteProject(@PathVariable Long id) {

        projectService.deleteProject(id);

        return "Project deleted successfully";
    }
}