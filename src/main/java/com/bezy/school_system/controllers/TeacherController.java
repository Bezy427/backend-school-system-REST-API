
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.*;
import com.bezy.school_system.entities.*;
import com.bezy.school_system.mappers.ExamMapper;
import com.bezy.school_system.repositories.*;
import com.bezy.school_system.services.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@AllArgsConstructor
@RestController
@RequestMapping("/teachers")
public class TeacherController {

    private final ResultRepository resultRepository;
    private final ExamRepository examRepository;
    private final TeacherRepository teacherRepository;

    private final AssignmentService assignmentService;
    private final TeacherService teacherService;
    private final EventService eventService;
    private final ExamService examService;
    private final AssignmentRepository assignmentRepository;
    private final ResultSlipService resultSlipService;
    private final EventRepository eventRepository;
    private final PrincipalService principalService;
    private final ExamMapper examMapper;

    // ==============================
    // TEACHER MANAGEMENT
    // ==============================


    @PostMapping
    public ResponseEntity<TeacherDto> createTeacher(
            @Valid @RequestBody RegisterTeacherRequest request
    ) {
        TeacherDto teacher = teacherService.createTeacherAccount(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(teacher);
    }


    @GetMapping
    public ResponseEntity<?> getAllTeachers() {
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTeacherById(
            @PathVariable Long id
    ) {
        return teacherService.getTeacherById(id);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateTeacher(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTeacherRequest request
    ) {
        return teacherService.updateTeacherAccount(request, id);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTeacher(
            @PathVariable Long id
    ) {
        return teacherService.deleteTeacherById(id);
    }

    // ==============================
    // RESULTS MANAGEMENT
    // ==============================

    @PostMapping("/results")
    public ResponseEntity<?> createResultSlip(
            @RequestBody RegisterResultRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        resultSlipService.createResultSlip(request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/results")
    public Iterable<?> getAllResults(ResultDto resultDto) {
        resultSlipService.getAllResults();

        return resultRepository.findAll();
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<ResultDto> getResultSlipById(
            @PathVariable Long id
    ) {
        resultSlipService.getResultById(id);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/results/{id}")
    public ResponseEntity<?> updateResultSlip(
            @PathVariable(name = "id") Long id,
            @RequestBody UpdateResultRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        resultSlipService.updateResultById(id, request);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/results/{id}")
    public ResponseEntity<ResultDto> deleteResultSlipById(
            @PathVariable Long id
    ) {
        resultSlipService.deleteResultById(id);

        return ResponseEntity.ok().build();
    }

    // ==============================
    // EXAM MANAGEMENT
    // ==============================

    @PostMapping("/exams")
    public ResponseEntity<?> createExam(
            @RequestBody RegisterExamRequest request,
            Subject subject
    ) {
        examService.createExam(request, subject);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/exams")
    public Iterable<?> getAllExams() {
        return examRepository.findAll()
                .stream()
                .map(exam -> examMapper.toDto(exam))
                .toList();
    }

    @GetMapping("/exams/{id}")
    public ResponseEntity<?> getAllById(
            @PathVariable Long id
    ) {
        var exam = examRepository.findById(id).orElse(null);

        if (exam == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(exam);
    }


    // ==============================
    // ASSIGNMENT MANAGEMENT
    // ==============================

    @PostMapping("/assignments")
    public ResponseEntity<?> createAssignment(
            @Valid @RequestBody RegisterAssignmentRequest request
    ) {
        var assignment = assignmentService.createAssignment(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(assignment);
    }

    @PutMapping("/assignments/{id}")
    public ResponseEntity<?> updateAssignmentById(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAssignmentRequest request
    ) {
        // Ensure the ID in the URL is the ID being updated.
        request.setId(id);

        var assignment = assignmentService.updateAssignment(request);

        return ResponseEntity.ok(assignment);
    }

    @DeleteMapping("/assignments/{id}")
    public ResponseEntity<?> deleteAssignmentById(
            @PathVariable Long id
    ) {
        assignmentService.deleteAssignment(id);

        return ResponseEntity.noContent().build();
    }


    // ==============================
    // EVENTS MANAGEMENT
    // ==============================

    @GetMapping("/events")
    public Iterable<?> getAllEvents() {
        eventService.getAllEvents();

        return eventRepository.findAll();
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventDto> getEventById(
            @PathVariable Long id
    ) {
        eventService.getEventById(id);

        return ResponseEntity.ok().build();
    }

    // ==============================
    // PRINCIPAL
    // ==============================

    public ResponseEntity<PrincipalDto> getPrincipal() {
        principalService.getPrincipal();

        return ResponseEntity.ok().build();
    }

    // ==============================
// TEACHER SUBJECTS
// ==============================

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
