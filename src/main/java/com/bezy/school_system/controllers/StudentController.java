
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.*;
import com.bezy.school_system.entities.Exam;
import com.bezy.school_system.entities.Student;
import com.bezy.school_system.mappers.*;
import com.bezy.school_system.repositories.*;
import com.bezy.school_system.services.LectureService;
import com.bezy.school_system.services.PrincipalService;
import com.bezy.school_system.services.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final StudentMapper studentMapper;
    private final SchoolFeeRepository schoolFeeRepository;
    private final SchoolFeeMapper schoolFeeMapper;
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final ExamRepository examRepository;
    private final ExamMapper examMapper;
    private final LectureService lectureService;
    private final PrincipalService principalService;

    public StudentController(
            StudentRepository studentRepository,
            StudentService studentService,
            StudentMapper studentMapper,
            SchoolFeeRepository schoolFeeRepository,
            SchoolFeeMapper schoolFeeMapper,
            EventRepository eventRepository,
            EventMapper eventMapper,
            ExamRepository examRepository,
            ExamMapper examMapper,
            LectureService lectureService,
            PrincipalService principalService
    ) {
        this.studentRepository = studentRepository;
        this.studentService = studentService;
        this.studentMapper = studentMapper;
        this.schoolFeeRepository = schoolFeeRepository;
        this.schoolFeeMapper = schoolFeeMapper;
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
        this.examRepository = examRepository;
        this.examMapper = examMapper;
        this.lectureService = lectureService;
        this.principalService = principalService;
    }

    // Register a student
    @PostMapping
    public ResponseEntity<StudentDto> createStudent(
            @Valid @RequestBody RegisterStudentRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        Student student = studentService.createStudentAccount(request);

        var location = uriBuilder
                .path("/students/{id}")
                .buildAndExpand(student.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(studentMapper.toDto(student));
    }

    // Get all students
    @GetMapping
    public Iterable<StudentDto> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toDto)
                .toList();
    }

    // Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudentById(
            @PathVariable Long id
    ) {
        var student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentMapper.toDto(student));
    }

    // Get currently authenticated student
    @GetMapping("/me")
    public ResponseEntity<StudentDto> getCurrentStudent(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        var student = studentRepository.findByUser_Id(userId);

        if (student.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentMapper.toDto(student.get()));
    }

    // Get all school fees
    @GetMapping("/school-fees")
    public Iterable<SchoolFeeDto> getAllSchoolFee() {
        return schoolFeeRepository.findAll()
                .stream()
                .map(schoolFeeMapper::toDto)
                .toList();
    }

    // Get school fees by balance
    @GetMapping("/school-fees/balance/{balance}")
    public ResponseEntity<?> getSchoolFeeByBalance(
            @PathVariable Double balance
    ) {
        var fees = schoolFeeRepository.findSchoolFeesByBalance(balance);

        if (fees == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(fees);
    }

    // Get school fees by payment date
    @GetMapping("/school-fees/paymentDate/{paymentDate}")
    public ResponseEntity<?> getSchoolFeeByPaymentDate(
            @PathVariable LocalDateTime paymentDate
    ) {
        var date = schoolFeeRepository.findSchoolFeesByPaymentDate(paymentDate);

        if (date == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(date);
    }

    // Get all events
    @GetMapping("/events")
    public Iterable<EventDto> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .map(eventMapper::toDto)
                .toList();
    }

    // Get event by ID
    @GetMapping("/events/{id}")
    public ResponseEntity<EventDto> getEventById(
            @PathVariable Long id
    ) {
        var event = eventRepository.findById(id).orElse(null);

        if (event == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(eventMapper.toDto(event));
    }

    // Get all exams
    @GetMapping("/exams")
    public Iterable<ExamDto> getAllExams() {
        return examRepository.findAll()
                .stream()
                .map(examMapper::toDto)
                .toList();
    }

    // Get exam by ID
    @GetMapping("/exams/{id}")
    public ResponseEntity<?> getExamById(
            @PathVariable Long id
    ) {
        var exam = examRepository.findById(id).orElse(null);

        if (exam == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(exam);
    }

    @GetMapping("/lectures")
    public ResponseEntity<?> getLecturesById(Authentication authentication) {

        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        return ResponseEntity.ok(
                lectureService.getStudentLectures(student.getId())
        );
    }
}
