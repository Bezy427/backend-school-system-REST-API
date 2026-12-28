
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AttendanceDto;
import com.bezy.school_system.dtos.AttendanceStudentDto;
import com.bezy.school_system.dtos.AttendanceSummaryDto;
import com.bezy.school_system.dtos.RegisterAttendanceRequest;
import com.bezy.school_system.services.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // TEACHER: Mark attendance
    @PostMapping("/teacher")
    public ResponseEntity<AttendanceDto> markAttendance(
            Authentication authentication,
            @Valid @RequestBody RegisterAttendanceRequest request
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        AttendanceDto attendance =
                attendanceService.markAttendance(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(attendance);
    }

    // TEACHER: Update attendance
    @PutMapping("/teacher/{attendanceId}")
    public ResponseEntity<AttendanceDto> updateAttendance(
            Authentication authentication,
            @PathVariable Long attendanceId,
            @Valid @RequestBody RegisterAttendanceRequest request
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        AttendanceDto attendance =
                attendanceService.updateAttendance(
                        userId,
                        attendanceId,
                        request
                );

        return ResponseEntity.ok(attendance);
    }

    // TEACHER: View attendance for a subject and academic year
    @GetMapping("/teacher/subject/{subjectId}")
    public ResponseEntity<List<AttendanceDto>> getSubjectAttendance(
            Authentication authentication,
            @PathVariable Long subjectId,
            @RequestParam String academicYear
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        return ResponseEntity.ok(
                attendanceService.getSubjectAttendance(
                        userId,
                        subjectId,
                        academicYear
                )
        );
    }

    // STUDENT: View personal attendance
    @GetMapping("/student/my-attendance")
    public ResponseEntity<List<AttendanceDto>> getMyAttendance(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        return ResponseEntity.ok(
                attendanceService.getStudentAttendance(userId)
        );
    }

    // TEACHER: View attendance summary for a subject
    @GetMapping("/teacher/subject/{subjectId}/summary")
    public ResponseEntity<List<AttendanceSummaryDto>> getSubjectAttendanceSummary(
            Authentication authentication,
            @PathVariable Long subjectId,
            @RequestParam String academicYear
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        return ResponseEntity.ok(
                attendanceService.getSubjectAttendanceSummary(
                        userId,
                        subjectId,
                        academicYear
                )
        );
    }

    // STUDENT: View attendance summary by subject and academic year
    @GetMapping("/student/my-attendance/summary")
    public ResponseEntity<List<AttendanceSummaryDto>> getMyAttendanceSummary(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(authentication.getPrincipal().toString());

        return ResponseEntity.ok(
                attendanceService.getStudentAttendanceSummary(userId)
        );
    }

    @GetMapping("/teacher/subject/{subjectId}/students")
    public ResponseEntity<List<AttendanceStudentDto>> getEnrolledStudents(
            Authentication authentication,
            @PathVariable Long subjectId,
            @RequestParam String academicYear
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                attendanceService.getEnrolledStudents(
                        userId,
                        subjectId,
                        academicYear
                )
        );
    }


    // PRINCIPAL: View all school attendance
    @GetMapping("/admin/all")
    public ResponseEntity<List<AttendanceDto>> getAllAttendance() {
        return ResponseEntity.ok(
                attendanceService.getAllAttendance()
        );
    }

    // PRINCIPAL: View attendance by academic year
    @GetMapping("/admin/year")
    public ResponseEntity<List<AttendanceDto>> getAttendanceByAcademicYear(
            @RequestParam String academicYear
    ) {
        return ResponseEntity.ok(
                attendanceService.getAttendanceByAcademicYear(
                        academicYear
                )
        );
    }

    // PRINCIPAL: View attendance by date
    @GetMapping("/admin/date")
    public ResponseEntity<List<AttendanceDto>> getAttendanceByDate(
            @RequestParam LocalDate date
    ) {
        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(date)
        );
    }

}
