package com.placement.dto;

import java.time.LocalDate;

public class StudentPlacementResponseDTO {

    private Long id;
    private String studentName;
    private String companyName;
    private String designation;
    private Double packageAmount;
    private LocalDate placementDate;
    private String placementStatus;

    public StudentPlacementResponseDTO(
            Long id,
            String studentName,
            String companyName,
            String designation,
            Double packageAmount,
            LocalDate placementDate,
            String placementStatus) {

        this.id = id;
        this.studentName = studentName;
        this.companyName = companyName;
        this.designation = designation;
        this.packageAmount = packageAmount;
        this.placementDate = placementDate;
        this.placementStatus = placementStatus;
    }

    public Long getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getDesignation() {
        return designation;
    }

    public Double getPackageAmount() {
        return packageAmount;
    }

    public LocalDate getPlacementDate() {
        return placementDate;
    }

    public String getPlacementStatus() {
        return placementStatus;
    }
}