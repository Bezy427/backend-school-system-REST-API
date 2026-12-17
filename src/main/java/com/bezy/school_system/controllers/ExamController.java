
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.CreateExamRequest;
import com.bezy.school_system.entities.Exam;
import com.bezy.school_system.entities.Subject;
import com.bezy.school_system.mappers.ExamMapper;
import com.bezy.school_system.repositories.ExamRepository;
import com.bezy.school_system.repositories.SubjectRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/exams")
public class ExamController {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final ExamMapper examMapper;

    public ExamController(
            ExamRepository examRepository,
            SubjectRepository subjectRepository,
            ExamMapper examMapper
    ) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
        this.examMapper = examMapper;
    }

    @GetMapping
    public ResponseEntity<?> findAll() {
        return ResponseEntity.ok(
                examRepository.findAll()
                        .stream()
                        .map(examMapper::toDto)
                        .toList()
        );
    }

    @PostMapping
    public ResponseEntity<?> createExam(
            @Valid @RequestBody CreateExamRequest request
    ) {

        if (request.getEndTime().isBefore(request.getStartTime())
                || request.getEndTime().equals(request.getStartTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exam end time must be after start time."
            );
        }

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found."
                ));

        Exam exam = new Exam();

        exam.setSubject(subject);
        exam.setSubjectName(subject.getSubjectName());
        exam.setAcademicYear(request.getAcademicYear().trim());
        exam.setExamDate(request.getExamDate());
        exam.setStartTime(request.getStartTime());
        exam.setEndTime(request.getEndTime());
        exam.setPostpone(request.getPostpone());

        Exam savedExam = examRepository.save(exam);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(examMapper.toDto(savedExam));
    }
}
