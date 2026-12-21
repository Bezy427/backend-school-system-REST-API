
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.CreateFeeStructureRequest;
import com.bezy.school_system.dtos.FeeStructureDto;
import com.bezy.school_system.services.FeeStructureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fee-structures")
@PreAuthorize("hasRole('PRINCIPAL')")
public class FeeStructureController {

    private final FeeStructureService feeStructureService;

    public FeeStructureController(
            FeeStructureService feeStructureService
    ) {
        this.feeStructureService = feeStructureService;
    }

    @PostMapping
    public ResponseEntity<FeeStructureDto> createFeeStructure(
            @RequestBody CreateFeeStructureRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feeStructureService.createFeeStructure(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeeStructureDto> updateFeeStructure(
            @PathVariable Long id,
            @RequestBody CreateFeeStructureRequest request
    ) {
        return ResponseEntity.ok(
                feeStructureService.updateFeeStructure(id, request)
        );
    }

    @GetMapping
    public ResponseEntity<List<FeeStructureDto>> getAllFeeStructures() {
        return ResponseEntity.ok(
                feeStructureService.getAllFeeStructures()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeeStructureDto> getFeeStructure(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                feeStructureService.getFeeStructure(id)
        );
    }

    @GetMapping("/academic-year/{academicYear}")
    public ResponseEntity<List<FeeStructureDto>> getByAcademicYear(
            @PathVariable String academicYear
    ) {
        return ResponseEntity.ok(
                feeStructureService.getFeeStructuresByAcademicYear(academicYear)
        );
    }

    @GetMapping("/grade/{grade}")
    public ResponseEntity<List<FeeStructureDto>> getByGrade(
            @PathVariable String grade
    ) {
        return ResponseEntity.ok(
                feeStructureService.getFeeStructuresByGrade(grade)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<FeeStructureDto> changeActiveStatus(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return ResponseEntity.ok(
                feeStructureService.changeActiveStatus(id, active)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeeStructure(
            @PathVariable Long id
    ) {
        feeStructureService.deleteFeeStructure(id);
        return ResponseEntity.noContent().build();
    }
}
