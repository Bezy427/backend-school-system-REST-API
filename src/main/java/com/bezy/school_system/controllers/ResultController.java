
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.ResultDto;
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
public class ResultController {

    private final ResultService resultService;
    private final ExamMapper examMapper;

    public ResultController(
            ResultService resultService,
            ExamMapper examMapper
    ) {
        this.resultService = resultService;
        this.examMapper = examMapper;
    }

    @GetMapping("/exams")
    public ResponseEntity<?> getMyExams(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );
        System.out.println("========== TEACHER RESULTS DEBUG ==========");
        System.out.println("Authenticated principal: " + authentication.getPrincipal());
        System.out.println("Authenticated name: " + authentication.getName());
        System.out.println("Extracted user ID: " + userId);
        System.out.println("Authorities: " + authentication.getAuthorities());
        System.out.println("===========================================");

        return ResponseEntity.ok(
                resultService.getMyExams(userId)
                        .stream()
                        .map(examMapper::toDto)
                        .toList()
        );

    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<ResultDto>> getExamResults(
            @PathVariable Long examId,
            Authentication authentication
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
            @Valid @RequestBody RegisterResultRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resultService.createResult(userId, request));
    }

    @PutMapping("/{resultId}")
    public ResponseEntity<ResultDto> updateResult(
            @PathVariable Long resultId,
            @Valid @RequestBody UpdateResultRequest request,
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                resultService.updateResult(userId, resultId, request)
        );
    }
}
