
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AssignmentDto;
import com.bezy.school_system.dtos.RegisterAssignmentRequest;
import com.bezy.school_system.dtos.TeacherAssignmentRequest;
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

    public AssignmentController(
            AssignmentService assignmentService,
            AssignmentRepository assignmentRepository
    ) {
        this.assignmentService = assignmentService;
        this.assignmentRepository = assignmentRepository;
    }

    // =====================================================
    // PRINCIPAL: CREATE ASSIGNMENT
    // =====================================================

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

    // =====================================================
    // PRINCIPAL: GET ALL ASSIGNMENTS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<AssignmentDto>> getAllAssignments() {

        return ResponseEntity.ok(
                assignmentService.getAllAssignments()
        );
    }

    // =====================================================
    // STUDENT: GET MY ASSIGNMENTS
    // =====================================================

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

    // =====================================================
    // TEACHER: GET MY ASSIGNMENTS
    // =====================================================

    @GetMapping("/teacher/my-assignments")
    public ResponseEntity<List<AssignmentDto>> getTeacherAssignments(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                assignmentService.getTeacherAssignments(userId)
        );
    }

    // =====================================================
    // TEACHER: CREATE ASSIGNMENT
    // =====================================================

    @PostMapping("/teacher")
    public ResponseEntity<AssignmentDto> createTeacherAssignment(
            @Valid @RequestBody TeacherAssignmentRequest request,
            Authentication authentication,
            UriComponentsBuilder uriBuilder
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        AssignmentDto assignment =
                assignmentService.createTeacherAssignment(userId, request);

        var location = uriBuilder
                .path("/assignments/{id}")
                .buildAndExpand(assignment.id())
                .toUri();

        return ResponseEntity.created(location).body(assignment);
    }

    // =====================================================
    // TEACHER: UPDATE OWN ASSIGNMENT
    // =====================================================

    @PutMapping("/teacher/{id}")
    public ResponseEntity<AssignmentDto> updateTeacherAssignment(
            @PathVariable Long id,
            @Valid @RequestBody TeacherAssignmentRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                assignmentService.updateTeacherAssignment(
                        userId,
                        id,
                        request
                )
        );
    }

    // =====================================================
    // TEACHER: DELETE OWN ASSIGNMENT
    // =====================================================

    @DeleteMapping("/teacher/{id}")
    public ResponseEntity<Void> deleteTeacherAssignment(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        assignmentService.deleteTeacherAssignment(userId, id);

        return ResponseEntity.noContent().build();
    }

    // =====================================================
    // GET ASSIGNMENT BY ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<AssignmentDto> getAssignmentById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentById(id)
        );
    }

    // =====================================================
    // PRINCIPAL: UPDATE ASSIGNMENT
    // =====================================================

    @PutMapping
    public ResponseEntity<AssignmentDto> updateAssignment(
            @Valid @RequestBody UpdateAssignmentRequest request
    ) {
        return ResponseEntity.ok(
                assignmentService.updateAssignment(request)
        );
    }

    // =====================================================
    // PRINCIPAL: DELETE ASSIGNMENT
    // =====================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssignment(
            @PathVariable Long id
    ) {
        assignmentService.deleteAssignment(id);

        return ResponseEntity.noContent().build();
    }

    // =====================================================
    // TEACHER: GET SUBJECTS ALREADY ASSIGNED TO ME
    // =====================================================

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
