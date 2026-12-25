package com.placement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.placement.entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Company findByUserEmail(String email);

    List<Company> findByApprovalStatus(String approvalStatus);

    boolean existsByUserEmail(String email);

    long countByApprovalStatus(String approvalStatus);
}