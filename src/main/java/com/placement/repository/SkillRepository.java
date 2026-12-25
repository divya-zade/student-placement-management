package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByStudentId(Long studentId);

    List<Skill> findBySkillNameContainingIgnoreCase(String skillName);
}