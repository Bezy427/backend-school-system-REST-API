
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.dtos.UpdateResultRequest;
import com.bezy.school_system.services.ResultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/student/my-results")
    public ResponseEntity<List<ResultDto>> getMyResults(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                resultService.getMyResults(userId)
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

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(resultService.createResult(userId, request));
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
