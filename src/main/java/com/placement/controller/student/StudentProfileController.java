
package com.placement.controller.student;

import java.util.Map;
import java.time.LocalDateTime;

import com.placement.entity.Resume;
import com.placement.repository.ResumeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.placement.dto.StudentProfileDTO;
import com.placement.service.student.StudentProfileService;
import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.placement.entity.Student;
import com.placement.repository.StudentRepository;
import com.placement.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
@RestController
@RequestMapping("/api/student")
public class StudentProfileController {

    private final StudentProfileService profileService;
    private final StudentRepository studentRepository;
    private final FileStorageService fileStorageService;
    private final ResumeRepository resumeRepository;
    public StudentProfileController(
            StudentProfileService profileService,
            StudentRepository studentRepository,
            FileStorageService fileStorageService,
            ResumeRepository resumeRepository) {

        this.profileService = profileService;
        this.studentRepository = studentRepository;
        this.fileStorageService = fileStorageService;
        this.resumeRepository = resumeRepository;
    }

    @GetMapping("/profile/{studentId}")
    public ResponseEntity<?> getStudentProfile(
            @PathVariable Long studentId) {

        try {
            return ResponseEntity.ok(
                    profileService.getStudentProfile(studentId));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message", "Student profile not found."));
        }
    }

    @PutMapping("/profile/{studentId}")
    public ResponseEntity<?> updateStudentProfile(
            @PathVariable Long studentId,
            @RequestBody StudentProfileDTO request) {

        try {
            StudentProfileDTO updatedProfile =
                    profileService.updateStudentProfile(
                            studentId, request);

            return ResponseEntity.ok(Map.of(
                    "message", "Profile updated successfully!",
                    "profile", updatedProfile
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
        
    }
    @PostMapping(
    	    value = "/profile/{studentId}/photo",
    	    consumes = "multipart/form-data"
    	)
    	public ResponseEntity<?> uploadProfilePhoto(
    	        @PathVariable Long studentId,
    	        @RequestParam("file") MultipartFile file) {

    	    try {
    	        Student student = studentRepository.findById(studentId)
    	                .orElseThrow(() ->
    	                    new RuntimeException("Student not found."));

    	        String filePath = fileStorageService.storeFile(
    	                file, "profile-photos");

    	        student.setProfilePhotoPath(filePath);
    	        studentRepository.save(student);

    	        return ResponseEntity.ok(Map.of(
    	                "message", "Profile photo uploaded successfully!",
    	                "filePath", filePath
    	        ));

    	    } catch (IOException | RuntimeException e) {
    	        return ResponseEntity.badRequest().body(
    	                Map.of("message", e.getMessage()));
    	    }
    	}
    @PostMapping(
    	    value = "/profile/{studentId}/resume",
    	    consumes = "multipart/form-data"
    	)
    	public ResponseEntity<?> uploadResume(
    	        @PathVariable Long studentId,
    	        @RequestParam("file") MultipartFile file) {

    	    try {

    	        Student student = studentRepository.findById(studentId)
    	                .orElseThrow(() ->
    	                    new RuntimeException("Student not found."));

    	        String filePath = fileStorageService.storeFile(
    	                file, "resumes");

    	        Resume resume = new Resume();

    	        resume.setFileName(file.getOriginalFilename());
    	        resume.setFilePath(filePath);
    	        resume.setUploadedAt(LocalDateTime.now());
    	        resume.setStudent(student);

    	        resumeRepository.save(resume);

    	        return ResponseEntity.ok(Map.of(
    	                "message", "Resume uploaded successfully!",
    	                "fileName", resume.getFileName(),
    	                "resumeId", resume.getId()
    	        ));

    	    } catch (IOException | RuntimeException e) {

    	        return ResponseEntity.badRequest().body(
    	                Map.of("message", "Resume upload failed. Please check the file."));
    	    }
    	}
    @GetMapping("/profile/{studentId}/resume")
    public ResponseEntity<?> getResume(
            @PathVariable Long studentId) {

        return resumeRepository
                .findTopByStudent_IdOrderByUploadedAtDesc(studentId)
                .<ResponseEntity<?>>map(resume ->
                        ResponseEntity.ok(Map.of(
                                "resumeId", resume.getId(),
                                "fileName", resume.getFileName(),
                                "uploadedAt", resume.getUploadedAt()
                        )))
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of(
                                        "message", "No resume found."
                                )));
    }
    @GetMapping("/profile/{studentId}/resume/view")
    public ResponseEntity<?> viewResume(
            @PathVariable Long studentId) {

        var latestResume = resumeRepository
                .findTopByStudent_IdOrderByUploadedAtDesc(studentId);

        if (latestResume.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No resume found."));
        }

        try {
            Resume resume = latestResume.get();

            Resource resource = fileStorageService
                    .loadFile(resume.getFilePath());

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Resume file not found."));
        }
    }
    @GetMapping("/profile/{studentId}/resume/download")
    public ResponseEntity<?> downloadResume(
            @PathVariable Long studentId) {

        var latestResume = resumeRepository
                .findTopByStudent_IdOrderByUploadedAtDesc(studentId);

        if (latestResume.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No resume found."));
        }

        try {
            Resume resume = latestResume.get();

            Resource resource = fileStorageService
                    .loadFile(resume.getFilePath());

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"resume.pdf\"")
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Resume file not found."));
        }
    }
    @GetMapping("/profile/{studentId}/photo/view")
    public ResponseEntity<?> viewProfilePhoto(
            @PathVariable Long studentId) {

        var student = studentRepository.findById(studentId);

        if (student.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Student not found."));
        }

        String photoPath = student.get().getProfilePhotoPath();

        if (photoPath == null || photoPath.isBlank()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No profile photo found."));
        }

        try {
            Resource resource = fileStorageService.loadFile(photoPath);

            MediaType mediaType = photoPath.toLowerCase()
                    .endsWith(".png")
                    ? MediaType.IMAGE_PNG
                    : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Profile photo file not found."));
        }
    }
}
