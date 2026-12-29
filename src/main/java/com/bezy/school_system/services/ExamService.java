
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.RegisterExamRequest;
import com.bezy.school_system.entities.Exam;
import com.bezy.school_system.entities.Subject;
import com.bezy.school_system.mappers.ExamMapper;
import com.bezy.school_system.repositories.ExamRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class ExamService {

    private final ExamMapper examMapper;
    private final ExamRepository examRepository;
    private final ActivityLogService activityLogService;

    public ExamService(
            ExamMapper examMapper,
            ExamRepository examRepository,
            ActivityLogService activityLogService
    ) {
        this.examMapper = examMapper;
        this.examRepository = examRepository;
        this.activityLogService = activityLogService;
    }

    public ResponseEntity<?> createExam(
            RegisterExamRequest request,
            Subject subject
    ) {
        Exam exam = new Exam();

        exam.setExamDate(request.getExamDate());
        exam.setStartTime(request.getStartTime());
        exam.setEndTime(request.getEndTime());
        exam.setPostpone(request.getPostPone());
        exam.setAcademicYear(request.getAcademicYear().trim());
        exam.setSubject(subject);
        exam.setSubjectName(subject.getSubjectName());

        Exam savedExam = examRepository.save(exam);

        activityLogService.logActivity(
                "CREATE",
                "EXAM",
                savedExam.getId(),
                "Created examination for "
                        + savedExam.getSubjectName()
                        + " in academic year "
                        + savedExam.getAcademicYear()
                        + " scheduled for "
                        + savedExam.getExamDate()
        );

        return ResponseEntity.ok(examMapper.toDto(savedExam));
    }

    public Iterable<?> getAllBySubjectName(
            RegisterExamRequest request
    ) {
        return examRepository
                .findExamBySubjectName(request.getSubjectName())
                .stream()
                .map(examMapper::toDto)
                .toList();
    }

    public Iterable<?> getAllExams() {
        return examRepository.findAll()
                .stream()
                .map(examMapper::toDto)
                .toList();
    }
}
