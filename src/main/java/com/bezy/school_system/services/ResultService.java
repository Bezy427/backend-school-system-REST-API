
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.dtos.UpdateResultRequest;
import com.bezy.school_system.entities.Exam;
import com.bezy.school_system.entities.Result;
import com.bezy.school_system.entities.Status;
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

import java.util.List;
import java.util.Locale;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LectureRepository lectureRepository;
    private final TeacherRepository teacherRepository;
    private final ResultMapper resultMapper;

    public ResultService(
            ResultRepository resultRepository,
            ExamRepository examRepository,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            LectureRepository lectureRepository,
            TeacherRepository teacherRepository,
            ResultMapper resultMapper
    ) {
        this.resultRepository = resultRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lectureRepository = lectureRepository;
        this.teacherRepository = teacherRepository;
        this.resultMapper = resultMapper;
    }


    @Transactional(readOnly = true)
    public List<Exam> getMyExams(Long userId) {
        verifyTeacher(userId);

        List<String> subjects =
                lectureRepository.findDistinctSubjectsByTeacherUserId(userId);

        System.out.println("========== RESULTS DEBUG ==========");
        System.out.println("Teacher user ID: " + userId);
        System.out.println("Subjects assigned to teacher: " + subjects);

        List<Exam> allExams = examRepository.findAll();

        System.out.println("All exams in database: " +
                allExams.stream()
                        .map(exam -> exam.getId() + " - " +
                                (exam.getSubject() != null
                                        ? exam.getSubject().getSubjectName()
                                        : "NO SUBJECT"))
                        .toList());

        System.out.println("====================================");

        if (subjects.isEmpty()) {
            return List.of();
        }

        return allExams.stream()
                .filter(exam -> exam.getSubject() != null
                        && exam.getSubject().getSubjectName() != null)
                .filter(exam -> subjects.stream().anyMatch(subject ->
                        subject.equalsIgnoreCase(
                                exam.getSubject().getSubjectName())))
                .toList();
    }


    @Transactional(readOnly = true)
    public List<ResultDto> getExamResults(
            Long userId,
            Long examId
    ) {

        Exam exam = getAuthorizedExam(userId, examId);

        var students = enrollmentRepository
                .findDistinctStudentsBySubjectId(
                        exam.getSubject().getId()
                );

        return students.stream()
                .map(student -> resultRepository
                        .findByExam_IdAndStudent_Id(
                                examId,
                                student.getId()
                        )
                        .map(resultMapper::toDto)
                        .orElseGet(() -> {
                            ResultDto dto = new ResultDto();
                            dto.setExamId(examId);
                            dto.setStudentId(student.getId());
                            dto.setStudentName(
                                    student.getFirstName() + " "
                                            + student.getLastName()
                            );
                            dto.setRegistrationNumber(
                                    student.getRegistrationNumber()
                            );
                            return dto;
                        }))
                .toList();
    }

    @Transactional
    public ResultDto createResult(
            Long userId,
            RegisterResultRequest request
    ) {

        Exam exam = getAuthorizedExam(userId, request.getExamId());

        var student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        boolean enrolled = enrollmentRepository
                .existsByStudent_IdAndSubject_Id(
                        student.getId(),
                        exam.getSubject().getId()
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student is not enrolled in this exam's subject"
            );
        }

        if (resultRepository.findByExam_IdAndStudent_Id(
                exam.getId(),
                student.getId()
        ).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A result already exists for this student and exam"
            );
        }

        Result result = new Result();
        result.setExam(exam);
        result.setStudent(student);
        result.setMarks(request.getMarks().trim());
        result.setGrade(request.getGrade().trim());

        result.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : Status.PRESENT
        );

        return resultMapper.toDto(resultRepository.save(result));
    }

    @Transactional
    public ResultDto updateResult(
            Long userId,
            Long resultId,
            UpdateResultRequest request
    ) {

        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Result not found"
                ));

        getAuthorizedExam(userId, result.getExam().getId());

        result.setMarks(request.getMarks().trim());
        result.setGrade(request.getGrade().trim());

        return resultMapper.toDto(resultRepository.save(result));
    }

    private Exam getAuthorizedExam(Long userId, Long examId) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found"
                ));

        verifyTeacher(userId);

        String examSubject = exam.getSubject().getSubjectName();

        boolean authorized = lectureRepository
                .findDistinctSubjectsByTeacherUserId(userId)
                .stream()
                .anyMatch(subject -> subject.equalsIgnoreCase(examSubject));

        if (!authorized) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this subject's results"
            );
        }

        return exam;
    }

    private void verifyTeacher(Long userId) {
        teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher profile not found"
                ));
    }
}
