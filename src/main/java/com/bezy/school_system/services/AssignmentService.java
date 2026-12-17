
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.AssignmentDto;
import com.bezy.school_system.dtos.RegisterAssignmentRequest;
import com.bezy.school_system.dtos.TeacherAssignmentRequest;
import com.bezy.school_system.dtos.UpdateAssignmentRequest;
import com.bezy.school_system.entities.Assignment;
import com.bezy.school_system.mappers.AssignmentMapper;
import com.bezy.school_system.repositories.AssignmentRepository;
import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.SubjectRepository;
import com.bezy.school_system.repositories.TeacherRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            AssignmentMapper assignmentMapper,
            SubjectRepository subjectRepository,
            TeacherRepository teacherRepository,
            StudentRepository studentRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.assignmentMapper = assignmentMapper;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
    }

    // =====================================================
    // PRINCIPAL: CREATE ASSIGNMENT
    // =====================================================

    @Transactional
    public AssignmentDto createAssignment(RegisterAssignmentRequest request) {

        var subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"
                ));

        var teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Teacher not found"
                ));

        Assignment assignment = new Assignment();
        assignment.setSubject(subject);
        assignment.setTeacher(teacher);
        assignment.setDueDate(request.getDueDate());
        assignment.setActions(request.getActions());
        assignment.setAcademicYear(request.getAcademicYear());

        return assignmentMapper.toDto(
                assignmentRepository.save(assignment)
        );
    }

    // =====================================================
    // PRINCIPAL: UPDATE ASSIGNMENT
    // =====================================================

    @Transactional
    public AssignmentDto updateAssignment(UpdateAssignmentRequest request) {

        Assignment assignment = assignmentRepository.findById(request.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"
                ));

        var subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"
                ));

        var teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Teacher not found"
                ));

        assignment.setSubject(subject);
        assignment.setTeacher(teacher);
        assignment.setDueDate(request.getDueDate());
        assignment.setActions(request.getActions());
        assignment.setAcademicYear(request.getAcademicYear());

        return assignmentMapper.toDto(
                assignmentRepository.save(assignment)
        );
    }

    // =====================================================
    // TEACHER: CREATE ASSIGNMENT
    // =====================================================

    @Transactional
    public AssignmentDto createTeacherAssignment(
            Long userId,
            TeacherAssignmentRequest request
    ) {

        var teacher = teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Teacher profile not found"
                ));

        var subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"
                ));

        Assignment assignment = new Assignment();
        assignment.setSubject(subject);
        assignment.setTeacher(teacher);
        assignment.setDueDate(request.dueDate());
        assignment.setActions(request.actions());
        assignment.setAcademicYear(request.academicYear());

        return assignmentMapper.toDto(
                assignmentRepository.save(assignment)
        );
    }

    // =====================================================
    // TEACHER: GET OWN ASSIGNMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentDto> getTeacherAssignments(Long userId) {

        return assignmentRepository
                .findByTeacher_User_IdOrderByDueDateAsc(userId)
                .stream()
                .map(assignmentMapper::toDto)
                .toList();
    }

    // =====================================================
    // TEACHER: UPDATE OWN ASSIGNMENT
    // =====================================================

    @Transactional
    public AssignmentDto updateTeacherAssignment(
            Long userId,
            Long assignmentId,
            TeacherAssignmentRequest request
    ) {

        Assignment assignment = assignmentRepository
                .findByIdAndTeacher_User_Id(assignmentId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"
                ));

        var subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Subject not found"
                ));

        assignment.setSubject(subject);
        assignment.setDueDate(request.dueDate());
        assignment.setActions(request.actions());
        assignment.setAcademicYear(request.academicYear());

        return assignmentMapper.toDto(
                assignmentRepository.save(assignment)
        );
    }

    // =====================================================
    // TEACHER: DELETE OWN ASSIGNMENT
    // =====================================================

    @Transactional
    public void deleteTeacherAssignment(
            Long userId,
            Long assignmentId
    ) {

        Assignment assignment = assignmentRepository
                .findByIdAndTeacher_User_Id(assignmentId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"
                ));

        assignmentRepository.delete(assignment);
    }

    // =====================================================
    // PRINCIPAL: GET ALL ASSIGNMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentDto> getAllAssignments() {

        return assignmentRepository.findAll()
                .stream()
                .map(assignmentMapper::toDto)
                .toList();
    }

    // =====================================================
    // GET ASSIGNMENT BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public AssignmentDto getAssignmentById(Long id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"
                ));

        return assignmentMapper.toDto(assignment);
    }

    // =====================================================
    // PRINCIPAL: DELETE ASSIGNMENT
    // =====================================================

    @Transactional
    public void deleteAssignment(Long id) {

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"
                ));

        assignmentRepository.delete(assignment);
    }

    // =====================================================
    // STUDENT: GET ASSIGNMENTS
    // =====================================================

    @Transactional(readOnly = true)
    public List<AssignmentDto> getStudentAssignments(Long userId) {

        var student = studentRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student profile not found"
                ));

        return assignmentRepository
                .findAssignmentsForStudentByEnrollment(student.getId())
                .stream()
                .map(assignmentMapper::toDto)
                .toList();
    }
}
