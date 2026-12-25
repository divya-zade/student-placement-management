
package com.placement.service.company;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placement.entity.User;
import com.placement.entity.Company;
import com.placement.repository.UserRepository;
import com.placement.repository.CompanyRepository;

@Service
public class CompanyLoginService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public CompanyLoginService(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Company loginCompany(String email, String password) {

        User user = userRepository.findByEmail(email);

        if (user == null ||
            !"COMPANY".equals(user.getRole()) ||
            !passwordEncoder.matches(password, user.getPassword())) {

            throw new RuntimeException("Invalid email or password.");
        }

        Company company = companyRepository.findByUserEmail(email);

        if (company == null) {
            throw new RuntimeException("Company profile not found.");
        }

        return company;
    }
}
