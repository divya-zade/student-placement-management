package com.placement.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
public class StudentRegistrationDTO {

    // User details
	@NotBlank(message = "Name is required")
    private String name;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email")
    private String email;
	
	@NotBlank(message = "Password is required")
	@Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    // Student details
	@NotBlank(message = "Enrollment number is required")
    private String enrollmentNumber;
	
	@NotBlank(message = "Phone is required")
    private String phone;
	
	@NotBlank(message = "Department is required")
    private String department;
	
	@NotNull(message = "Passing year is required")
    private Integer passingYear;
	
	@NotNull(message = "CGPA is required")
	@PositiveOrZero(message = "CGPA cannot be negative")
    private Double cgpa;

    public StudentRegistrationDTO() {
    }

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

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

    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }

    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getPassingYear() {
        return passingYear;
    }

    public void setPassingYear(Integer passingYear) {
        this.passingYear = passingYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }
}