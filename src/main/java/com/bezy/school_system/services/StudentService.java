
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

    public StudentService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            StudentMapper studentMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.passwordEncoder = passwordEncoder;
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

        return studentRepository.save(student);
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

        // Update student profile fields.
        studentMapper.update(request, student);

        // Synchronize authentication account details.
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

        // Update password only when a new password is supplied.
        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        userRepository.save(user);
        studentRepository.save(student);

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

        return ResponseEntity.ok(
                "Student account activated successfully."
        );
    }
}


