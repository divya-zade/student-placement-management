
package com.placement.controller.company;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.entity.Company;
import com.placement.service.company.CompanyLoginService;

@RestController
@RequestMapping("/api/company")
public class CompanyLoginController {

    private final CompanyLoginService companyLoginService;

    public CompanyLoginController(CompanyLoginService companyLoginService) {
        this.companyLoginService = companyLoginService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginCompany(
            @RequestBody CompanyLoginRequest request) {

        try {
            Company company = companyLoginService.loginCompany(
                    request.getEmail(),
                    request.getPassword()
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Company login successful.",
                    "companyId", company.getId(),
                    "companyName", company.getCompanyName(),
                    "approvalStatus", company.getApprovalStatus()
            ));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "Invalid email or password. Please try again."
                    ));
        }
    }

    public static class CompanyLoginRequest {

        private String email;
        private String password;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
