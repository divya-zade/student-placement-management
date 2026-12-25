package com.placement.dto;

public class ProjectDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String technologiesUsed;
    private String projectUrl;

    public ProjectDTO() {
    }

    public ProjectDTO(Long id, String projectTitle,
            String description, String technologiesUsed,
            String projectUrl) {

        this.id = id;
        this.projectTitle = projectTitle;
        this.description = description;
        this.technologiesUsed = technologiesUsed;
        this.projectUrl = projectUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTechnologiesUsed() {
        return technologiesUsed;
    }

    public void setTechnologiesUsed(String technologiesUsed) {
        this.technologiesUsed = technologiesUsed;
    }

    public String getProjectUrl() {
        return projectUrl;
    }

    public void setProjectUrl(String projectUrl) {
        this.projectUrl = projectUrl;
    }
}