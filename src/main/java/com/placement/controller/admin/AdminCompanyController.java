
package com.placement.controller.admin;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.entity.Company;
import com.placement.entity.Student;
import com.placement.repository.CompanyRepository;
import com.placement.repository.StudentRepository;
@RestController
@RequestMapping("/api/admin")
public class AdminCompanyController {

	private final CompanyRepository companyRepository;
	private final StudentRepository studentRepository;

	public AdminCompanyController(
	        CompanyRepository companyRepository,
	        StudentRepository studentRepository) {

	    this.companyRepository = companyRepository;
	    this.studentRepository = studentRepository;
	}

    @GetMapping("/companies/pending")
    public List<Map<String, Object>> getPendingCompanies() {

        return companyRepository.findByApprovalStatus("PENDING")
                .stream()
                .map(company -> Map.<String, Object>of(
                        "id", company.getId(),
                        "companyName", company.getCompanyName(),
                        "industry", company.getIndustry() == null ? "" : company.getIndustry(),
                        "location", company.getLocation() == null ? "" : company.getLocation(),
                        "status", company.getApprovalStatus()
                ))
                .toList();
    }

    @PutMapping("/companies/{id}/approve")
    public ResponseEntity<Map<String, String>> approveCompany(@PathVariable Long id) {
        return updateCompanyStatus(id, "APPROVED");
    }

    @PutMapping("/companies/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectCompany(@PathVariable Long id) {
        return updateCompanyStatus(id, "REJECTED");
    }

    private ResponseEntity<Map<String, String>> updateCompanyStatus(
            Long id, String status) {

        Company company = companyRepository.findById(id).orElse(null);

        if (company == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Company not found."));
        }

        company.setApprovalStatus(status);
        companyRepository.save(company);

        return ResponseEntity.ok(
                Map.of("message", "Company " + status.toLowerCase() + " successfully.")
        );
    }
    @GetMapping("/companies/counts")
    public Map<String, Long> getCompanyCounts() {

        return Map.of(
            "totalCompanies", companyRepository.count(),

            "pendingCompanies",
            companyRepository.countByApprovalStatus("PENDING"),

            "approvedCompanies",
            companyRepository.countByApprovalStatus("APPROVED")
        );
    }
    @GetMapping("/students/count")
    public Map<String, Long> getStudentCount() {

        return Map.of(
            "totalStudents", studentRepository.count()
        );
    }
 // Get Pending Students
    @GetMapping("/students/pending")
    public List<Map<String, Object>> getPendingStudents() {

        return studentRepository.findByApprovalStatus("PENDING")
                .stream()
                .map(student -> Map.<String, Object>of(
                        "id", student.getId(),
                        "name", student.getUser().getName(),
                        "email", student.getUser().getEmail(),
                        "enrollmentNumber", student.getEnrollmentNumber(),
                        "department", student.getDepartment() == null ? "" : student.getDepartment(),
                        "passingYear", student.getPassingYear() == null ? 0 : student.getPassingYear(),
                        "cgpa", student.getCgpa() == null ? 0.0 : student.getCgpa(),
                        "status", student.getApprovalStatus()
                ))
                .toList();
    }

    // Approve Student
    @PutMapping("/students/{id}/approve")
    public ResponseEntity<Map<String, String>> approveStudent(
            @PathVariable Long id) {

        return updateStudentStatus(id, "APPROVED");
    }

    // Reject Student
    @PutMapping("/students/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectStudent(
            @PathVariable Long id) {

        return updateStudentStatus(id, "REJECTED");
    }

    // Update Student Status
    private ResponseEntity<Map<String, String>> updateStudentStatus(
            Long id, String status) {

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Student not found."));
        }

        student.setApprovalStatus(status);
        studentRepository.save(student);

        return ResponseEntity.ok(
                Map.of("message", "Student " + status.toLowerCase() + " successfully.")
        );
    }
    @GetMapping("/companies")
    public List<Map<String, Object>> getAllCompanies() {

        return companyRepository.findAll()
                .stream()
                .map(company -> {

                    Map<String, Object> data = new java.util.HashMap<>();

                    data.put("id", company.getId());
                    data.put("companyName", company.getCompanyName());
                    data.put("industry", company.getIndustry());
                    data.put("location", company.getLocation());
                    data.put("status", company.getApprovalStatus());

                    return data;
                })
                .toList();
    }
    @GetMapping("/students")
    public List<Map<String, Object>> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(student -> {

                    Map<String, Object> data = new java.util.HashMap<>();

                    data.put("id", student.getId());
                    data.put("name", student.getUser().getName());
                    data.put("email", student.getUser().getEmail());
                    data.put("enrollmentNumber", student.getEnrollmentNumber());
                    data.put("department", student.getDepartment());
                    data.put("passingYear", student.getPassingYear());
                    data.put("cgpa", student.getCgpa());
                    data.put("status", student.getApprovalStatus());

                    return data;
                })
                .toList();
    }
}
