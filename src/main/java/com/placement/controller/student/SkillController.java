package com.placement.controller.student;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.placement.dto.SkillDTO;
import com.placement.entity.Skill;
import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.service.student.SkillService;

@RestController
@RequestMapping("/api/student/skills")
@CrossOrigin
public class SkillController {

    private final SkillService skillService;
    private final StudentRepository studentRepository;

    public SkillController(
            SkillService skillService,
            StudentRepository studentRepository) {

        this.skillService = skillService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{studentId}")
    public List<SkillDTO> getSkills(@PathVariable Long studentId) {
        return skillService.getSkillsByStudent(studentId);
    }

    @PostMapping("/{studentId}")
    public SkillDTO addSkill(
            @PathVariable Long studentId,
            @RequestBody Skill skill) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        skill.setId(null);
        skill.setStudent(student);

        Skill savedSkill = skillService.saveSkill(skill);

        return new SkillDTO(
                savedSkill.getId(),
                savedSkill.getSkillName(),
                savedSkill.getProficiencyLevel()
        );
    }

    @DeleteMapping("/{id}")
    public String deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return "Skill deleted successfully";
    }
}