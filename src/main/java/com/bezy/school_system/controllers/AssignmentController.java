
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AssignmentDto;
import com.bezy.school_system.dtos.RegisterAssignmentRequest;
import com.bezy.school_system.dtos.UpdateAssignmentRequest;
import com.bezy.school_system.repositories.AssignmentRepository;
import com.bezy.school_system.services.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentRepository assignmentRepository;

    public AssignmentController(AssignmentService assignmentService, AssignmentRepository assignmentRepository) {
        this.assignmentService = assignmentService;
        this.assignmentRepository = assignmentRepository;
    }

    @PostMapping
    public ResponseEntity<AssignmentDto> createAssignment(
            @Valid @RequestBody RegisterAssignmentRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        AssignmentDto assignment = assignmentService.createAssignment(request);

        var location = uriBuilder
                .path("/assignments/{id}")
                .buildAndExpand(assignment.id())
                .toUri();

        return ResponseEntity.created(location).body(assignment);
    }

    @GetMapping
    public ResponseEntity<List<AssignmentDto>> getAllAssignments() {
        return ResponseEntity.ok(assignmentService.getAllAssignments());
    }

    @GetMapping("/my-assignments")
    public ResponseEntity<List<AssignmentDto>> getMyAssignments(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                assignmentService.getStudentAssignments(userId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssignmentDto> getAssignmentById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(id));
    }

    @PutMapping
    public ResponseEntity<AssignmentDto> updateAssignment(
            @Valid @RequestBody UpdateAssignmentRequest request
    ) {
        return ResponseEntity.ok(assignmentService.updateAssignment(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable Long id
    ) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/me/subjects")
    public ResponseEntity<List<String>> getMySubjects(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        List<String> subjects =
                assignmentRepository.findDistinctSubjectsByTeacherUserId(userId);

        return ResponseEntity.ok(subjects);
    }
}
