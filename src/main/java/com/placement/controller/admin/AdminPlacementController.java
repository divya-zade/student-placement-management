package com.placement.controller.admin;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.placement.dto.AdminPlacementRequestDTO;
import com.placement.service.admin.AdminPlacementService;
import java.util.List;
import java.util.Map;
import com.placement.entity.PlacementHistory;
@RestController
@RequestMapping("/api/admin/placements")
public class AdminPlacementController {

    private final AdminPlacementService service;

    public AdminPlacementController(
            AdminPlacementService service) {

        this.service = service;
    }

    @PostMapping
    public ResponseEntity<String> addPlacement(
            @RequestBody AdminPlacementRequestDTO request) {

        try {
            return ResponseEntity.ok(
                    service.addPlacement(request));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }
    @GetMapping("/selected")
    public ResponseEntity<List<Map<String, Object>>> getSelectedApplications() {

        return ResponseEntity.ok(
                service.getSelectedApplications()
        );
    }
 // GET ALL PLACEMENT HISTORY
    @GetMapping("/history")
    public ResponseEntity<List<PlacementHistory>> getPlacementHistory() {
        return ResponseEntity.ok(service.getPlacementHistory());
    }
}