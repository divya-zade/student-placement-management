package com.placement.service.student;

import java.util.List;

import org.springframework.stereotype.Service;

import com.placement.dto.SkillDTO;
import com.placement.entity.Skill;
import com.placement.repository.SkillRepository;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<SkillDTO> getSkillsByStudent(Long studentId) {

        return skillRepository.findByStudentId(studentId)
                .stream()
                .map(skill -> new SkillDTO(
                        skill.getId(),
                        skill.getSkillName(),
                        skill.getProficiencyLevel()
                ))
                .toList();
    }

    public Skill saveSkill(Skill skill) {
        return skillRepository.save(skill);
    }

    public void deleteSkill(Long id) {
        skillRepository.deleteById(id);
    }

    public List<Skill> searchSkills(String skillName) {
        return skillRepository.findBySkillNameContainingIgnoreCase(skillName);
    }
}