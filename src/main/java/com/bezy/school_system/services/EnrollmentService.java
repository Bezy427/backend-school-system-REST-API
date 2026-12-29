
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.EnrollmentDto;
import com.bezy.school_system.dtos.EnrollmentRequest;
import com.bezy.school_system.entities.Enrollment;
import com.bezy.school_system.entities.Student;
import com.bezy.school_system.entities.Subject;
import com.bezy.school_system.mappers.EnrollmentMapper;
import com.bezy.school_system.repositories.EnrollmentRepository;
import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.SubjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final EnrollmentMapper enrollmentMapper;
    private final ActivityLogService activityLogService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            EnrollmentMapper enrollmentMapper,
            ActivityLogService activityLogService
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.enrollmentMapper = enrollmentMapper;
        this.activityLogService = activityLogService;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getAllEnrollments() {
        return enrollmentRepository.findAll()
                .stream()
                .map(enrollmentMapper::toDto)
                .toList();
    }

    // Returns enrollments belonging only to the authenticated student.
    @Transactional(readOnly = true)
    public List<EnrollmentDto> getMyEnrollments(Long userId) {

        Student student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found."
                ));

        return enrollmentRepository.findAllByStudent_Id(student.getId())
                .stream()
                .map(enrollmentMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentDto getEnrollmentById(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enrollment not found."
                ));

        return enrollmentMapper.toDto(enrollment);
    }

    @Transactional
    public EnrollmentDto createEnrollment(EnrollmentRequest request) {

        Student student = findStudent(request.getStudentId());
        Subject subject = findSubject(request.getSubjectId());

        validateDuplicate(
                request.getStudentId(),
                request.getSubjectId(),
                request.getAcademicYear(),
                null
        );

        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setSubject(subject);
        enrollment.setAcademicYear(request.getAcademicYear().trim());
        enrollment.setForm(request.getForm().trim());

        enrollment.setDateIssued(
                request.getDateIssued() != null
                        ? request.getDateIssued()
                        : LocalDate.now()
        );

        enrollment.setPrevSchool(request.getPrevSchool());
        enrollment.setPrevResults(request.getPrevResults());

        Enrollment savedEnrollment =
                enrollmentRepository.save(enrollment);

        activityLogService.logActivity(
                "CREATE",
                "ENROLLMENT",
                savedEnrollment.getId(),
                "Created enrollment for "
                        + getStudentName(student)
                        + " in "
                        + subject.getSubjectName()
                        + " for academic year "
                        + savedEnrollment.getAcademicYear()
        );

        return enrollmentMapper.toDto(savedEnrollment);
    }

    @Transactional
    public EnrollmentDto updateEnrollment(
            Long id,
            EnrollmentRequest request
    ) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enrollment not found."
                ));

        Student student = findStudent(request.getStudentId());
        Subject subject = findSubject(request.getSubjectId());

        validateDuplicate(
                request.getStudentId(),
                request.getSubjectId(),
                request.getAcademicYear(),
                id
        );

        enrollment.setStudent(student);
        enrollment.setSubject(subject);
        enrollment.setAcademicYear(request.getAcademicYear().trim());
        enrollment.setForm(request.getForm().trim());

        if (request.getDateIssued() != null) {
            enrollment.setDateIssued(request.getDateIssued());
        }

        enrollment.setPrevSchool(request.getPrevSchool());
        enrollment.setPrevResults(request.getPrevResults());

        Enrollment updatedEnrollment =
                enrollmentRepository.save(enrollment);

        activityLogService.logActivity(
                "UPDATE",
                "ENROLLMENT",
                updatedEnrollment.getId(),
                "Updated enrollment for "
                        + getStudentName(student)
                        + " in "
                        + subject.getSubjectName()
                        + " for academic year "
                        + updatedEnrollment.getAcademicYear()
        );

        return enrollmentMapper.toDto(updatedEnrollment);
    }

    @Transactional
    public void deleteEnrollment(Long id) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enrollment not found."
                ));

        activityLogService.logActivity(
                "DELETE",
                "ENROLLMENT",
                enrollment.getId(),
                "Deleted enrollment for "
                        + getStudentName(enrollment.getStudent())
                        + " in "
                        + enrollment.getSubject().getSubjectName()
                        + " for academic year "
                        + enrollment.getAcademicYear()
        );

        enrollmentRepository.delete(enrollment);
    }

    private String getStudentName(Student student) {
        String firstName = student.getFirstName() != null
                ? student.getFirstName()
                : "";

        String lastName = student.getLastName() != null
                ? student.getLastName()
                : "";

        return (firstName + " " + lastName).trim();
    }

    private Student findStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found."
                ));
    }

    private Subject findSubject(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subject not found."
                ));
    }

    private void validateDuplicate(
            Long studentId,
            Long subjectId,
            String academicYear,
            Long enrollmentId
    ) {
        boolean duplicate;

        if (enrollmentId == null) {
            duplicate =
                    enrollmentRepository
                            .existsByStudent_IdAndSubject_IdAndAcademicYear(
                                    studentId,
                                    subjectId,
                                    academicYear.trim()
                            );
        } else {
            duplicate =
                    enrollmentRepository
                            .existsByStudent_IdAndSubject_IdAndAcademicYearAndIdNot(
                                    studentId,
                                    subjectId,
                                    academicYear.trim(),
                                    enrollmentId
                            );
        }

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This student is already enrolled in this subject for the selected academic year."
            );
        }
    }
}
