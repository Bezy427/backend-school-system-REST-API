
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.dtos.UpdateResultRequest;
import com.bezy.school_system.entities.Exam;
import com.bezy.school_system.entities.Result;
import com.bezy.school_system.entities.Status;
import com.bezy.school_system.entities.Student;
import com.bezy.school_system.entities.Teacher;
import com.bezy.school_system.mappers.ResultMapper;
import com.bezy.school_system.repositories.EnrollmentRepository;
import com.bezy.school_system.repositories.ExamRepository;
import com.bezy.school_system.repositories.LectureRepository;
import com.bezy.school_system.repositories.ResultRepository;
import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.TeacherRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LectureRepository lectureRepository;
    private final TeacherRepository teacherRepository;
    private final ResultMapper resultMapper;
    private final ActivityLogService activityLogService;
    private final SchoolSettingsService schoolSettingsService;

    public ResultService(
            ResultRepository resultRepository,
            ExamRepository examRepository,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            LectureRepository lectureRepository,
            TeacherRepository teacherRepository,
            ResultMapper resultMapper,
            ActivityLogService activityLogService,
            SchoolSettingsService schoolSettingsService
    ) {
        this.resultRepository = resultRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lectureRepository = lectureRepository;
        this.teacherRepository = teacherRepository;
        this.resultMapper = resultMapper;
        this.activityLogService = activityLogService;
        this.schoolSettingsService = schoolSettingsService;
    }

    // =====================================================
    // TEACHER: GET EXAMS FOR THEIR SUBJECTS
    // =====================================================

    public List<Exam> getMyExams(Long userId) {

        verifyTeacher(userId);

        List<String> teacherSubjects =
                lectureRepository.findDistinctSubjectsByTeacherUserId(userId);

        if (teacherSubjects.isEmpty()) {
            return List.of();
        }

        return examRepository.findAll()
                .stream()
                .filter(exam ->
                        exam.getSubject() != null
                                && teacherSubjects.stream().anyMatch(subject ->
                                subject.equalsIgnoreCase(
                                        exam.getSubject().getSubjectName()
                                )
                        )
                )
                .toList();
    }

    // =====================================================
    // TEACHER: GET STUDENTS FOR AN EXAM
    // =====================================================

    public List<ResultDto> getExamResults(Long userId, Long examId) {

        Exam exam = getAuthorizedExam(userId, examId);

        if (exam.getAcademicYear() == null
                || exam.getAcademicYear().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This exam has no academic year assigned."
            );
        }

        List<Student> students =
                enrollmentRepository.findDistinctStudentsBySubjectIdAndAcademicYear(
                        exam.getSubject().getId(),
                        exam.getAcademicYear()
                );

        return students.stream()
                .map(student -> {

                    Result result = resultRepository
                            .findByExam_IdAndStudent_Id(
                                    examId,
                                    student.getId()
                            )
                            .orElse(null);

                    if (result != null) {
                        return resultMapper.toDto(result);
                    }

                    ResultDto dto = new ResultDto();

                    dto.setExamId(examId);
                    dto.setStudentId(student.getId());

                    dto.setStudentName(
                            student.getFirstName() + " " +
                                    student.getLastName()
                    );

                    dto.setRegistrationNumber(
                            student.getRegistrationNumber()
                    );

                    return dto;
                })
                .toList();
    }

    // =====================================================
    // TEACHER: CREATE RESULT
    // =====================================================

    @Transactional
    public ResultDto createResult(
            Long userId,
            RegisterResultRequest request
    ) {

        Exam exam = getAuthorizedExam(
                userId,
                request.getExamId()
        );

        if (exam.getAcademicYear() == null
                || exam.getAcademicYear().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This exam has no academic year assigned."
            );
        }

        Student student = studentRepository.findById(
                request.getStudentId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Student not found."
        ));

        boolean enrolled = enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndAcademicYear(
                        student.getId(),
                        exam.getSubject().getId(),
                        exam.getAcademicYear()
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is not enrolled in this subject for the exam's academic year."
            );
        }

        if (resultRepository.findByExam_IdAndStudent_Id(
                exam.getId(),
                student.getId()
        ).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A result already exists for this student and exam."
            );
        }

        String marks = validateMarks(request.getMarks());

        // Automatically calculate grade using school settings.
        String grade = schoolSettingsService.calculateGrade(
                new BigDecimal(marks)
        );

        Result result = new Result();

        result.setExam(exam);
        result.setStudent(student);
        result.setMarks(marks);
        result.setGrade(grade);

        result.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : Status.PRESENT
        );

        Result savedResult = resultRepository.save(result);

        activityLogService.logActivity(
                "CREATE",
                "RESULT",
                savedResult.getId(),
                "Recorded examination result for "
                        + student.getFirstName()
                        + " "
                        + student.getLastName()
                        + " in "
                        + exam.getSubjectName()
                        + ", grade "
                        + grade
                        + ", academic year "
                        + exam.getAcademicYear()
        );

        return resultMapper.toDto(savedResult);
    }

    // =====================================================
    // TEACHER: UPDATE RESULT
    // =====================================================

    @Transactional
    public ResultDto updateResult(
            Long userId,
            Long resultId,
            UpdateResultRequest request
    ) {

        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Result not found."
                ));

        Exam exam = getAuthorizedExam(
                userId,
                result.getExam().getId()
        );

        if (exam.getAcademicYear() == null
                || exam.getAcademicYear().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This exam has no academic year assigned."
            );
        }

        boolean enrolled = enrollmentRepository
                .existsByStudent_IdAndSubject_IdAndAcademicYear(
                        result.getStudent().getId(),
                        exam.getSubject().getId(),
                        exam.getAcademicYear()
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is not enrolled in this subject for the exam's academic year."
            );
        }

        String marks = validateMarks(request.getMarks());

        // Recalculate grade whenever marks are updated.
        String grade = schoolSettingsService.calculateGrade(
                new BigDecimal(marks)
        );

        result.setMarks(marks);
        result.setGrade(grade);

        if (request.getStatus() != null) {
            result.setStatus(request.getStatus());
        }

        Result updatedResult = resultRepository.save(result);

        activityLogService.logActivity(
                "UPDATE",
                "RESULT",
                updatedResult.getId(),
                "Updated examination result for "
                        + updatedResult.getStudent().getFirstName()
                        + " "
                        + updatedResult.getStudent().getLastName()
                        + " in "
                        + exam.getSubjectName()
                        + ", new grade "
                        + grade
                        + ", academic year "
                        + exam.getAcademicYear()
        );

        return resultMapper.toDto(updatedResult);
    }

    // =====================================================
    // STUDENT: GET OWN RESULTS
    // =====================================================

    public List<ResultDto> getMyResults(Long userId) {

        Student student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found."
                ));

        List<Result> results =
                resultRepository.findByStudent_IdOrderByExam_ExamDateDesc(
                        student.getId()
                );

        return results.stream()
                .filter(result -> {

                    Exam exam = result.getExam();

                    if (exam == null
                            || exam.getSubject() == null
                            || exam.getAcademicYear() == null) {
                        return false;
                    }

                    return enrollmentRepository
                            .existsByStudent_IdAndSubject_IdAndAcademicYear(
                                    student.getId(),
                                    exam.getSubject().getId(),
                                    exam.getAcademicYear()
                            );
                })
                .map(resultMapper::toDto)
                .toList();
    }

    // =====================================================
    // MARKS VALIDATION
    // =====================================================

    private String validateMarks(String rawMarks) {

        if (rawMarks == null || rawMarks.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks are required."
            );
        }

        try {
            BigDecimal marks = new BigDecimal(rawMarks.trim());

            if (marks.compareTo(BigDecimal.ZERO) < 0
                    || marks.compareTo(new BigDecimal("100")) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Marks must be between 0 and 100."
                );
            }

            return marks.stripTrailingZeros().toPlainString();

        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks must be a valid number."
            );
        }
    }

    // =====================================================
    // AUTHORIZATION HELPERS
    // =====================================================

    private Exam getAuthorizedExam(
            Long userId,
            Long examId
    ) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found."
                ));

        verifyTeacher(userId);

        List<String> teacherSubjects =
                lectureRepository.findDistinctSubjectsByTeacherUserId(userId);

        boolean authorized = teacherSubjects.stream()
                .anyMatch(subject ->
                        exam.getSubject() != null
                                && subject.equalsIgnoreCase(
                                exam.getSubject().getSubjectName()
                        )
                );

        if (!authorized) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to manage results for this subject."
            );
        }

        return exam;
    }

    private Teacher verifyTeacher(Long userId) {

        return teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher profile not found."
                ));
    }
}
