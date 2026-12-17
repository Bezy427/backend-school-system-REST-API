
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.ExamDto;
import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.UpdateResultRequest;
import com.bezy.school_system.mappers.ExamMapper;
import com.bezy.school_system.services.ResultService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/results/teacher")
public class TeacherResultController {

    private final ResultService resultService;
    private final ExamMapper examMapper;

    public TeacherResultController(
            ResultService resultService,
            ExamMapper examMapper
    ) {
        this.resultService = resultService;
        this.examMapper = examMapper;
    }

    @GetMapping("/exams")
    public ResponseEntity<List<ExamDto>> getMyExams(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        List<ExamDto> exams = resultService.getMyExams(userId)
                .stream()
                .map(examMapper::toDto)
                .toList();

        return ResponseEntity.ok(exams);
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<ResultDto>> getExamResults(
            Authentication authentication,
            @PathVariable Long examId
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                resultService.getExamResults(userId, examId)
        );
    }

    @PostMapping
    public ResponseEntity<ResultDto> createResult(
            Authentication authentication,
            @Valid @RequestBody RegisterResultRequest request
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        ResultDto result = resultService.createResult(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/{resultId}")
    public ResponseEntity<ResultDto> updateResult(
            Authentication authentication,
            @PathVariable Long resultId,
            @Valid @RequestBody UpdateResultRequest request
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                resultService.updateResult(userId, resultId, request)
        );
    }
}
