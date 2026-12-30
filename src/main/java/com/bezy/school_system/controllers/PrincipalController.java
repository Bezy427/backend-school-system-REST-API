
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.PrincipalDto;
import com.bezy.school_system.dtos.RegisterPrincipalRequest;
import com.bezy.school_system.dtos.RegisterLectureRequest;
import com.bezy.school_system.dtos.UpdateLectureRequest;
import com.bezy.school_system.dtos.UpdatePrincipalRequest;

import com.bezy.school_system.entities.Lecture;

import com.bezy.school_system.repositories.PrincipalRepository;
import com.bezy.school_system.mappers.PrincipalMapper;
import com.bezy.school_system.services.PrincipalService;
import com.bezy.school_system.services.LectureService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/principal")
public class PrincipalController {

    private final PrincipalService principalService;
    private final LectureService lectureService;

    public PrincipalController(
            PrincipalService principalService,
            LectureService lectureService
    ) {
        this.principalService = principalService;
        this.lectureService = lectureService;
    }

    // ==============================
    // PRINCIPAL MANAGEMENT
    // ==============================

    // CREATE PRINCIPAL ACCOUNT
    @PostMapping
    public ResponseEntity<PrincipalDto> createPrincipal(
            @Valid @RequestBody RegisterPrincipalRequest request
    ) {
        PrincipalDto principal =
                principalService.createPrincipal(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(principal);
    }

    // GET ALL PRINCIPALS
    @GetMapping
    public ResponseEntity<List<PrincipalDto>> getAllPrincipals() {
        return ResponseEntity.ok(principalService.getPrincipal());
    }

    // UPDATE PRINCIPAL
    @PutMapping("/{id}")
    public ResponseEntity<PrincipalDto> updatePrincipal(
            @PathVariable Long id,
            @RequestBody UpdatePrincipalRequest request
    ) {
        return principalService.updatePrincipal(request, id);
    }

    // ==============================
    // LECTURE MANAGEMENT
    // ==============================

    @PostMapping("/lectures")
    public ResponseEntity<Lecture> createLecture(
            @Valid @RequestBody RegisterLectureRequest request
    ) {
        Lecture lecture = lectureService.createLecture(request);

        return ResponseEntity.ok(lecture);
    }

    @GetMapping("/lectures")
    public ResponseEntity<?> getAllLectures() {
        return ResponseEntity.ok(lectureService.getAllLecture());
    }

    @GetMapping("/lectures/{id}")
    public ResponseEntity<?> getLectureById(
            @PathVariable Long id
    ) {
        var lecture = lectureService.getLectureById(id);

        if (lecture == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(lecture);
    }

    @PutMapping("/lectures/{id}")
    public ResponseEntity<?> updateLecture(
            @PathVariable Long id,
            @RequestBody UpdateLectureRequest request
    ) {
        return lectureService.updateLectureById(id, request);
    }

    @DeleteMapping("/lectures/{id}")
    public ResponseEntity<?> deleteLecture(
            @PathVariable Long id
    ) {
        return lectureService.deleteLectureById(id);
    }

    // GET CURRENTLY LOGGED-IN PRINCIPAL
    @GetMapping("/me")
    public ResponseEntity<PrincipalDto> getCurrentPrincipal() {
        return ResponseEntity.ok(
                principalService.getCurrentPrincipal()
        );
    }

    // UPDATE CURRENTLY LOGGED-IN PRINCIPAL
    @PutMapping("/me")
    public ResponseEntity<PrincipalDto> updateCurrentPrincipal(
            @RequestBody UpdatePrincipalRequest request
    ) {
        return ResponseEntity.ok(
                principalService.updateCurrentPrincipal(request)
        );
    }
}
