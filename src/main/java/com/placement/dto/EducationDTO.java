package com.placement.dto;

public class EducationDTO {

    private Long id;
    private String qualification;
    private String instituteName;
    private Integer passingYear;
    private Double percentage;

    public EducationDTO() {
    }

    public EducationDTO(Long id, String qualification,
            String instituteName, Integer passingYear,
            Double percentage) {
        this.id = id;
        this.qualification = qualification;
        this.instituteName = instituteName;
        this.passingYear = passingYear;
        this.percentage = percentage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getInstituteName() {
        return instituteName;
    }

    public void setInstituteName(String instituteName) {
        this.instituteName = instituteName;
    }

    public Integer getPassingYear() {
        return passingYear;
    }

    public void setPassingYear(Integer passingYear) {
        this.passingYear = passingYear;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
}