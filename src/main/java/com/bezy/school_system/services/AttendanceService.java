
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.AttendanceDto;
import com.bezy.school_system.dtos.AttendanceStudentDto;
import com.bezy.school_system.dtos.AttendanceSummaryDto;
import com.bezy.school_system.dtos.RegisterAttendanceRequest;
import com.bezy.school_system.entities.Attendance;
import com.bezy.school_system.entities.Student;
import com.bezy.school_system.entities.Subject;
import com.bezy.school_system.entities.Teacher;
import com.bezy.school_system.mappers.AttendanceMapper;
import com.bezy.school_system.repositories.AttendanceRepository;
import com.bezy.school_system.repositories.EnrollmentRepository;
import com.bezy.school_system.repositories.LectureRepository;
import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.SubjectRepository;
import com.bezy.school_system.repositories.TeacherRepository;

import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TeacherRepository teacherRepository;
    private final LectureRepository lectureRepository;
    private final AttendanceMapper attendanceMapper;
    private final ActivityLogService activityLogService;
    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PRESENT", "ABSENT", "LATE", "EXCUSED");


    public AttendanceService(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            EnrollmentRepository enrollmentRepository,
            TeacherRepository teacherRepository,
            LectureRepository lectureRepository,
            AttendanceMapper attendanceMapper, ActivityLogService activityLogService
    ) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.teacherRepository = teacherRepository;
        this.lectureRepository = lectureRepository;
        this.attendanceMapper = attendanceMapper;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public AttendanceDto markAttendance(
            Long userId,
            RegisterAttendanceRequest request
    ) {
        verifyTeacher(userId);

        Subject subject = getSubject(request.getSubjectId());

        verifyTeacherSubject(userId, subject);

        Student student = getStudent(request.getStudentId());

        verifyEnrollment(
                student.getId(),
                subject.getId(),
                request.getAcademicYear()
        );

        validateStatus(request.getStatus());

        boolean exists =
                attendanceRepository
                        .existsByStudent_IdAndSubject_IdAndDateAndAcademicYear(
                                student.getId(),
                                subject.getId(),
                                request.getDate(),
                                request.getAcademicYear()
                        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Attendance has already been recorded for this student, subject, date and academic year"
            );
        }

        Attendance attendance = new Attendance();

        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setDate(request.getDate());
        attendance.setStatus(request.getStatus().toUpperCase().trim());
        attendance.setAcademicYear(request.getAcademicYear().trim());

        Attendance saved = attendanceRepository.save(attendance);

        activityLogService.logActivity(
                "CREATE",
                "ATTENDANCE",
                saved.getId(),
                "Marked " + saved.getStatus()
                        + " attendance for "
                        + student.getFirstName() + " "
                        + student.getLastName()
                        + " in " + subject.getSubjectName()
                        + " on " + saved.getDate()
        );

        return attendanceMapper.toDto(saved);
    }

    @Transactional
    public AttendanceDto updateAttendance(
            Long userId,
            Long attendanceId,
            RegisterAttendanceRequest request
    ) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance record not found"
                ));

        verifyTeacher(userId);

        verifyTeacherSubject(userId, attendance.getSubject());

        validateStatus(request.getStatus());

        if (!attendance.getStudent().getId().equals(request.getStudentId())
                || !attendance.getSubject().getId().equals(request.getSubjectId())
                || !Objects.equals(
                attendance.getAcademicYear(),
                request.getAcademicYear().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student, subject and academic year cannot be changed when updating attendance"
            );
        }

        attendance.setDate(request.getDate());
        attendance.setStatus(request.getStatus().toUpperCase().trim());

        Attendance updated = attendanceRepository.save(attendance);

        activityLogService.logActivity(
                "UPDATE",
                "ATTENDANCE",
                updated.getId(),
                "Updated attendance to " + updated.getStatus()
                        + " for "
                        + updated.getStudent().getFirstName() + " "
                        + updated.getStudent().getLastName()
                        + " in " + updated.getSubject().getSubjectName()
                        + " on " + updated.getDate()
        );

        return attendanceMapper.toDto(updated);
    }

    public List<AttendanceDto> getSubjectAttendance(
            Long userId,
            Long subjectId,
            String academicYear
    ) {
        Subject subject = getSubject(subjectId);

        verifyTeacherSubject(userId, subject);

        return attendanceRepository
                .findBySubject_IdAndAcademicYearOrderByDateDesc(
                        subjectId,
                        academicYear
                )
                .stream()
                .map(attendanceMapper::toDto)
                .toList();
    }

    public List<AttendanceDto> getStudentAttendance(
            Long userId
    ) {
        Student student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"
                ));

        return attendanceRepository
                .findByStudent_IdOrderByDateDesc(student.getId())
                .stream()
                .map(attendanceMapper::toDto)
                .toList();
    }

    private Teacher verifyTeacher(Long userId) {
        return teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher account not found"
                ));
    }

    private Student getStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));
    }

    private Subject getSubject(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found"
                ));
    }

    private void verifyTeacherSubject(
            Long userId,
            Subject subject
    ) {
        boolean authorized =
                lectureRepository.existsByTeacher_User_IdAndSubjectNameIgnoreCase(
                        userId,
                        subject.getSubjectName()
                );

        if (!authorized) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to manage attendance for this subject"
            );
        }
    }

    private void verifyEnrollment(
            Long studentId,
            Long subjectId,
            String academicYear
    ) {
        boolean enrolled =
                enrollmentRepository
                        .existsByStudent_IdAndSubject_IdAndAcademicYear(
                                studentId,
                                subjectId,
                                academicYear
                        );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is not enrolled in this subject for the specified academic year"
            );
        }
    }

    private void validateStatus(String status) {
        if (status == null
                || !ALLOWED_STATUSES.contains(status.trim().toUpperCase())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Attendance status must be PRESENT, ABSENT, LATE or EXCUSED"
            );
        }
    }


    // TEACHER: Attendance summary for each student in a subject and academic year
    public List<AttendanceSummaryDto> getSubjectAttendanceSummary(
            Long userId,
            Long subjectId,
            String academicYear
    ) {
        verifyTeacher(userId);

        Subject subject = getSubject(subjectId);
        verifyTeacherSubject(userId, subject);

        List<Attendance> records =
                attendanceRepository
                        .findBySubject_IdAndAcademicYearOrderByDateDesc(
                                subjectId,
                                academicYear
                        );

        Map<Long, List<Attendance>> grouped = new LinkedHashMap<>();

        for (Attendance attendance : records) {
            grouped.computeIfAbsent(
                    attendance.getStudent().getId(),
                    key -> new ArrayList<>()
            ).add(attendance);
        }

        List<AttendanceSummaryDto> summaries = new ArrayList<>();

        for (List<Attendance> studentRecords : grouped.values()) {
            Attendance first = studentRecords.get(0);

            summaries.add(buildSummary(
                    studentRecords,
                    first.getStudent(),
                    subject,
                    academicYear
            ));
        }

        return summaries;
    }

    // STUDENT: Attendance summary grouped by subject and academic year
    public List<AttendanceSummaryDto> getStudentAttendanceSummary(
            Long userId
    ) {
        Student student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"
                ));

        List<Attendance> records =
                attendanceRepository
                        .findByStudent_IdOrderByDateDesc(student.getId());

        Map<String, List<Attendance>> grouped = new LinkedHashMap<>();

        for (Attendance attendance : records) {
            String key = attendance.getSubject().getId()
                    + "-" + attendance.getAcademicYear();

            grouped.computeIfAbsent(
                    key,
                    value -> new ArrayList<>()
            ).add(attendance);
        }

        List<AttendanceSummaryDto> summaries = new ArrayList<>();

        for (List<Attendance> studentRecords : grouped.values()) {
            Attendance first = studentRecords.get(0);

            summaries.add(buildSummary(
                    studentRecords,
                    student,
                    first.getSubject(),
                    first.getAcademicYear()
            ));
        }

        return summaries;
    }

    // Shared attendance summary calculation
    private AttendanceSummaryDto buildSummary(
            List<Attendance> records,
            Student student,
            Subject subject,
            String academicYear
    ) {
        long present = 0;
        long absent = 0;
        long late = 0;
        long excused = 0;

        for (Attendance attendance : records) {
            String status = attendance.getStatus().toUpperCase().trim();

            switch (status) {
                case "PRESENT" -> present++;
                case "ABSENT" -> absent++;
                case "LATE" -> late++;
                case "EXCUSED" -> excused++;
            }
        }

        long total = records.size();

        double percentage = total == 0
                ? 0.0
                : ((double) (present + late) / total) * 100.0;

        return new AttendanceSummaryDto(
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getRegistrationNumber(),
                subject.getId(),
                subject.getSubjectName(),
                academicYear,
                total,
                present,
                absent,
                late,
                excused,
                Math.round(percentage * 100.0) / 100.0
        );
    }

    // TEACHER: Get students enrolled in a subject for an academic year
    public List<AttendanceStudentDto> getEnrolledStudents(
            Long userId,
            Long subjectId,
            String academicYear
    ) {
        verifyTeacher(userId);

        Subject subject = getSubject(subjectId);

        verifyTeacherSubject(userId, subject);

        if (academicYear == null || !academicYear.trim().matches("\\d{4}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid four-digit academic year is required"
            );
        }

        return enrollmentRepository
                .findDistinctStudentsBySubjectIdAndAcademicYear(
                        subjectId,
                        academicYear.trim()
                )
                .stream()
                .map(student -> new AttendanceStudentDto(
                        student.getId(),
                        student.getFirstName() + " " + student.getLastName(),
                        student.getRegistrationNumber()
                ))
                .toList();
    }

    // PRINCIPAL: View all school attendance records
    public List<AttendanceDto> getAllAttendance() {
        return attendanceRepository
                .findAllByOrderByDateDesc()
                .stream()
                .map(attendanceMapper::toDto)
                .toList();
    }

    // PRINCIPAL: View attendance by academic year
    public List<AttendanceDto> getAttendanceByAcademicYear(
            String academicYear
    ) {
        if (academicYear == null
                || !academicYear.trim().matches("\\d{4}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid four-digit academic year is required"
            );
        }

        return attendanceRepository
                .findByAcademicYearOrderByDateDesc(
                        academicYear.trim()
                )
                .stream()
                .map(attendanceMapper::toDto)
                .toList();
    }

    // PRINCIPAL: View attendance by date
    public List<AttendanceDto> getAttendanceByDate(
            java.time.LocalDate date
    ) {
        if (date == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid attendance date is required"
            );
        }

        return attendanceRepository
                .findByDateOrderByDateDesc(date)
                .stream()
                .map(attendanceMapper::toDto)
                .toList();
    }

}

