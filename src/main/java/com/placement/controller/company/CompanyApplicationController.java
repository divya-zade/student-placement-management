
package com.placement.controller.company;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.CompanyApplicationDTO;
import com.placement.service.company.CompanyApplicationService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
@RestController
@RequestMapping("/api/company")
public class CompanyApplicationController {

    private final CompanyApplicationService applicationService;

    public CompanyApplicationController(
            CompanyApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping("/applications/{companyId}")
    public ResponseEntity<List<CompanyApplicationDTO>> getCompanyApplications(
            @PathVariable Long companyId) {

        List<CompanyApplicationDTO> applications =
                applicationService.getCompanyApplications(companyId);

        return ResponseEntity.ok(applications);
    }
    @PutMapping("/applications/{companyId}/{applicationId}/status")
    public ResponseEntity<Map<String, String>> updateApplicationStatus(
    		
            @PathVariable Long companyId,
            @PathVariable Long applicationId,
            @RequestBody Map<String, String> request)
    {
    	System.out.println("STATUS UPDATE METHOD CALLED");
        try {
            applicationService.updateApplicationStatus(
                    companyId,
                    applicationId,
                    request.get("status"),
                    request.get("remarks"));

            return ResponseEntity.ok(
                    Map.of("message",
                            "Application updated successfully."));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
