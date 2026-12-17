
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.AssignmentSubmissionDto;
import com.bezy.school_system.dtos.RegisterAssignmentSubmissionRequest;
import com.bezy.school_system.dtos.UpdateAssignmentSubmissionRequest;
import com.bezy.school_system.dtos.GradeAssignmentSubmissionRequest;
import com.bezy.school_system.entities.AssignmentSubmission;
import com.bezy.school_system.entities.SubmissionStatus;
import com.bezy.school_system.mappers.AssignmentSubmissionMapper;
import com.bezy.school_system.repositories.AssignmentRepository;
import com.bezy.school_system.repositories.AssignmentSubmissionRepository;
import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.TeacherRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentSubmissionService {

    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final AssignmentSubmissionMapper submissionMapper;
    private final TeacherRepository teacherRepository;

    public AssignmentSubmissionService(
            AssignmentSubmissionRepository submissionRepository,
            AssignmentRepository assignmentRepository,
            StudentRepository studentRepository,
            AssignmentSubmissionMapper submissionMapper,
            TeacherRepository teacherRepository
    ) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.submissionMapper = submissionMapper;
        this.teacherRepository = teacherRepository;
    }

    // =====================================================
    // STUDENT: SUBMIT ASSIGNMENT
    // =====================================================

    @Transactional
    public AssignmentSubmissionDto submitAssignment(
            Long userId,
            RegisterAssignmentSubmissionRequest request
    ) {

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));

        var assignment = assignmentRepository.findById(
                request.getAssignmentId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Assignment not found"
        ));

        validateStudentEnrollment(
                assignment.getId(),
                student.getId()
        );

        validateSubmissionContent(
                request.getSubmissionText(),
                request.getFileUrl()
        );

        AssignmentSubmission submission = submissionRepository
                .findByAssignment_IdAndStudent_Id(
                        assignment.getId(),
                        student.getId()
                )
                .orElseGet(AssignmentSubmission::new);

        if (submission.getId() != null
                && submission.getStatus() == SubmissionStatus.GRADED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission has already been graded"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmissionText(request.getSubmissionText());
        submission.setFileUrl(request.getFileUrl());
        submission.setSubmittedAt(now);

        submission.setStatus(
                now.isAfter(assignment.getDueDate())
                        ? SubmissionStatus.LATE
                        : SubmissionStatus.SUBMITTED
        );

        return submissionMapper.toDto(
                submissionRepository.save(submission)
        );
    }

    // =====================================================
    // STUDENT: UPDATE SUBMISSION
    // =====================================================

    @Transactional
    public AssignmentSubmissionDto updateSubmission(
            Long userId,
            Long submissionId,
            UpdateAssignmentSubmissionRequest request
    ) {

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));

        AssignmentSubmission submission = submissionRepository
                .findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found"
                ));

        if (!submission.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another student's submission"
            );
        }

        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission has already been graded"
            );
        }

        validateStudentEnrollment(
                submission.getAssignment().getId(),
                student.getId()
        );

        validateSubmissionContent(
                request.getSubmissionText(),
                request.getFileUrl()
        );

        submission.setSubmissionText(request.getSubmissionText());
        submission.setFileUrl(request.getFileUrl());

        LocalDateTime now = LocalDateTime.now();
        submission.setSubmittedAt(now);

        submission.setStatus(
                now.isAfter(submission.getAssignment().getDueDate())
                        ? SubmissionStatus.LATE
                        : SubmissionStatus.SUBMITTED
        );

        return submissionMapper.toDto(
                submissionRepository.save(submission)
        );
    }

    // =====================================================
    // STUDENT: GET OWN SUBMISSIONS
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentSubmissionDto> getMySubmissions(Long userId) {

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));

        return submissionRepository
                .findByStudent_IdOrderBySubmittedAtDesc(student.getId())
                .stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    // =====================================================
    // STUDENT: GET SUBMISSION FOR ASSIGNMENT
    // =====================================================

    @Transactional(readOnly = true)
    public AssignmentSubmissionDto getMySubmission(
            Long userId,
            Long assignmentId
    ) {

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));

        AssignmentSubmission submission = submissionRepository
                .findByAssignment_IdAndStudent_Id(
                        assignmentId,
                        student.getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "You have not submitted this assignment"
                ));

        return submissionMapper.toDto(submission);
    }

    // =====================================================
    // VALIDATE STUDENT ENROLLMENT
    // =====================================================

    private void validateStudentEnrollment(
            Long assignmentId,
            Long studentId
    ) {

        boolean enrolled = assignmentRepository
                .existsForStudentAndAcademicYear(
                        assignmentId,
                        studentId
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not enrolled in this assignment's subject for its academic year"
            );
        }
    }

    // =====================================================
    // VALIDATE SUBMISSION CONTENT
    // =====================================================

    private void validateSubmissionContent(
            String submissionText,
            String fileUrl
    ) {

        boolean hasText = submissionText != null
                && !submissionText.isBlank();

        boolean hasFile = fileUrl != null
                && !fileUrl.isBlank();

        if (!hasText && !hasFile) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide submission text or attach a file"
            );
        }
    }

    // =====================================================
    // TEACHER: GET ALL OWN SUBMISSIONS
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentSubmissionDto> getTeacherSubmissions(Long userId) {

        teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher profile not found"
                ));

        return submissionRepository
                .findByAssignment_Teacher_User_IdOrderBySubmittedAtDesc(userId)
                .stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    // =====================================================
    // TEACHER: GET SUBMISSIONS FOR ASSIGNMENT
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentSubmissionDto> getSubmissionsForAssignment(
            Long userId,
            Long assignmentId
    ) {

        teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher profile not found"
                ));

        return submissionRepository
                .findByAssignment_IdAndAssignment_Teacher_User_IdOrderBySubmittedAtDesc(
                        assignmentId,
                        userId
                )
                .stream()
                .map(submissionMapper::toDto)
                .toList();
    }

    // =====================================================
    // TEACHER: GRADE SUBMISSION
    // =====================================================

    @Transactional
    public AssignmentSubmissionDto gradeSubmission(
            Long userId,
            Long submissionId,
            GradeAssignmentSubmissionRequest request
    ) {

        teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher profile not found"
                ));

        AssignmentSubmission submission = submissionRepository
                .findByIdAndAssignment_Teacher_User_Id(
                        submissionId,
                        userId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Submission not found for your assignments"
                ));

        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This submission has already been graded"
            );
        }

        submission.setMarks(request.getMarks());
        submission.setTeacherFeedback(request.getTeacherFeedback());
        submission.setGradedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.GRADED);

        return submissionMapper.toDto(
                submissionRepository.save(submission)
        );
    }
}
