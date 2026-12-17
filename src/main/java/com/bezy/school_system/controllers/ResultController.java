
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.services.ResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/results/student")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/my-results")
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
}
