
package com.placement.service.company;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.dto.CompanyRegistrationDTO;
import com.placement.entity.User;
import com.placement.entity.Company;
import com.placement.repository.UserRepository;
import com.placement.repository.CompanyRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyRegistrationService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public CompanyRegistrationService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerCompany(CompanyRegistrationDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email is already registered!");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole("COMPANY");

        userRepository.save(user);

        Company company = new Company();
        company.setCompanyName(dto.getCompanyName());
        company.setWebsite(dto.getWebsite());
        company.setIndustry(dto.getIndustry());
        company.setLocation(dto.getLocation());
        company.setDescription(dto.getDescription());
        company.setApprovalStatus("PENDING");
        company.setUser(user);

        companyRepository.save(company);

        return "Company registration successful! Waiting for admin approval.";
    }
}
