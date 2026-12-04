
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AssignmentSubmissionDto;
import com.bezy.school_system.dtos.RegisterAssignmentSubmissionRequest;
import com.bezy.school_system.dtos.UpdateAssignmentSubmissionRequest;
import com.bezy.school_system.services.AssignmentSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignment-submissions")
public class AssignmentSubmissionController {

    private final AssignmentSubmissionService submissionService;

    public AssignmentSubmissionController(
            AssignmentSubmissionService submissionService
    ) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<AssignmentSubmissionDto> submitAssignment(
            @Valid @RequestBody RegisterAssignmentSubmissionRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        AssignmentSubmissionDto submission =
                submissionService.submitAssignment(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(submission);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssignmentSubmissionDto> updateSubmission(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAssignmentSubmissionRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.updateSubmission(
                        userId,
                        id,
                        request
                )
        );
    }

    @GetMapping("/my-submissions")
    public ResponseEntity<List<AssignmentSubmissionDto>> getMySubmissions(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.getMySubmissions(userId)
        );
    }

    @GetMapping("/assignment/{assignmentId}")
    public ResponseEntity<AssignmentSubmissionDto> getMySubmission(
            @PathVariable Long assignmentId,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.getMySubmission(
                        userId,
                        assignmentId
                )
        );
    }
}
