
package com.placement.controller.company;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.CompanyRegistrationDTO;
import com.placement.service.company.CompanyRegistrationService;

@RestController
@RequestMapping("/api/company")
public class CompanyRegistrationController {

    private final CompanyRegistrationService registrationService;

    public CompanyRegistrationController(
            CompanyRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerCompany(
            @RequestBody CompanyRegistrationDTO dto) {

        try {
            String message = registrationService.registerCompany(dto);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", message));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
