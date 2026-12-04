
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AssignmentSubmissionDto;
import com.bezy.school_system.dtos.GradeAssignmentSubmissionRequest;
import com.bezy.school_system.services.AssignmentSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teacher/assignment-submissions")
public class TeacherAssignmentSubmissionController {

    private final AssignmentSubmissionService submissionService;

    public TeacherAssignmentSubmissionController(
            AssignmentSubmissionService submissionService
    ) {
        this.submissionService = submissionService;
    }

    @GetMapping
    public ResponseEntity<List<AssignmentSubmissionDto>> getMySubmissions(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.getTeacherSubmissions(userId)
        );
    }

    @GetMapping("/assignment/{assignmentId}")
    public ResponseEntity<List<AssignmentSubmissionDto>> getAssignmentSubmissions(
            @PathVariable Long assignmentId,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.getSubmissionsForAssignment(
                        userId,
                        assignmentId
                )
        );
    }

    @PutMapping("/{submissionId}/grade")
    public ResponseEntity<AssignmentSubmissionDto> gradeSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody GradeAssignmentSubmissionRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                submissionService.gradeSubmission(
                        userId,
                        submissionId,
                        request
                )
        );
    }
}
