
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.RegisterStudentRequest;
import com.bezy.school_system.dtos.StudentDto;
import com.bezy.school_system.dtos.UpdateStudentRequest;

import com.bezy.school_system.entities.AccountStatus;
import com.bezy.school_system.entities.Role;
import com.bezy.school_system.entities.Student;
import com.bezy.school_system.entities.User;

import com.bezy.school_system.mappers.StudentMapper;

import com.bezy.school_system.repositories.StudentRepository;
import com.bezy.school_system.repositories.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public StudentService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            StudentMapper studentMapper,
            PasswordEncoder passwordEncoder,
            ActivityLogService activityLogService
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.passwordEncoder = passwordEncoder;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public Student createStudentAccount(RegisterStudentRequest request) {

        User user = new User();

        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        Student student = new Student();

        student.setUsername(request.getUsername());
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setRole(Role.STUDENT);
        student.setGender(request.getGender());
        student.setRegistrationNumber(request.getRegistrationNumber());
        student.setParentContact(request.getParentContact());
        student.setGrade(request.getGrade());
        student.setDateOfBirth(request.getDateOfBirth());

        student.setUser(savedUser);
        savedUser.setStudent(student);

        Student savedStudent = studentRepository.save(student);

        activityLogService.logActivity(
                "CREATE",
                "STUDENT",
                savedStudent.getId(),
                "Registered student: "
                        + savedStudent.getFirstName() + " "
                        + savedStudent.getLastName()
                        + " (" + savedStudent.getRegistrationNumber() + ")"
        );

        return savedStudent;
    }

    @Transactional
    public ResponseEntity<StudentDto> updateStudentAccount(
            UpdateStudentRequest request,
            Long id
    ) {

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        User user = student.getUser();

        studentMapper.update(request, student);

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }

        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        userRepository.save(user);
        studentRepository.save(student);

        activityLogService.logActivity(
                "UPDATE",
                "STUDENT",
                student.getId(),
                "Updated student profile: "
                        + student.getFirstName() + " "
                        + student.getLastName()
                        + " (" + student.getRegistrationNumber() + ")"
        );

        return ResponseEntity.ok(studentMapper.toDto(student));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<StudentDto> getStudentById(Long id) {

        Student student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentMapper.toDto(student));
    }

    @Transactional(readOnly = true)
    public Iterable<StudentDto> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toDto)
                .toList();
    }

    @Transactional
    public ResponseEntity<?> deactivateStudent(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        User user = student.getUser();

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("Student has no linked user account.");
        }

        if (user.getAccountStatus() == AccountStatus.INACTIVE) {
            return ResponseEntity.badRequest()
                    .body("Student account is already inactive.");
        }

        user.setAccountStatus(AccountStatus.INACTIVE);
        userRepository.save(user);

        activityLogService.logActivity(
                "DEACTIVATE",
                "STUDENT",
                student.getId(),
                "Deactivated student account: "
                        + student.getFirstName() + " "
                        + student.getLastName()
        );

        return ResponseEntity.ok(
                "Student account deactivated successfully."
        );
    }

    @Transactional
    public ResponseEntity<?> activateStudent(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        User user = student.getUser();

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("Student has no linked user account.");
        }

        if (user.getAccountStatus() == AccountStatus.ACTIVE) {
            return ResponseEntity.badRequest()
                    .body("Student account is already active.");
        }

        user.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        activityLogService.logActivity(
                "ACTIVATE",
                "STUDENT",
                student.getId(),
                "Activated student account: "
                        + student.getFirstName() + " "
                        + student.getLastName()
        );

        return ResponseEntity.ok(
                "Student account activated successfully."
        );
    }
}
