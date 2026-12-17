
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.EnrollmentDto;
import com.bezy.school_system.dtos.EnrollmentRequest;
import com.bezy.school_system.services.EnrollmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    // Student: retrieve only their own enrollments.
    @GetMapping("/my-enrollments")
    public ResponseEntity<List<EnrollmentDto>> getMyEnrollments(
            @AuthenticationPrincipal Long userId
    ) {
        return ResponseEntity.ok(
                enrollmentService.getMyEnrollments(userId)
        );
    }

    // Principal: retrieve all enrollments.
    @GetMapping
    public ResponseEntity<List<EnrollmentDto>> getAllEnrollments() {
        return ResponseEntity.ok(enrollmentService.getAllEnrollments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentDto> getEnrollmentById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                enrollmentService.getEnrollmentById(id)
        );
    }

    @PostMapping
    public ResponseEntity<EnrollmentDto> createEnrollment(
            @Valid @RequestBody EnrollmentRequest request
    ) {
        EnrollmentDto enrollment =
                enrollmentService.createEnrollment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EnrollmentDto> updateEnrollment(
            @PathVariable Long id,
            @Valid @RequestBody EnrollmentRequest request
    ) {
        return ResponseEntity.ok(
                enrollmentService.updateEnrollment(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(
            @PathVariable Long id
    ) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}
