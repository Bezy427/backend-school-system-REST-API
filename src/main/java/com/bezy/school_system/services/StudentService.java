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

        // Create authentication account
        User user = new User();

        user.setUsername(request.getUsername());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        // Save user first to generate its ID
        User savedUser = userRepository.save(user);

        // Create student profile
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

        // Set owning side of relationship
        student.setUser(savedUser);

        // Set inverse side
        savedUser.setStudent(student);

        // Save student explicitly
        return studentRepository.save(student);
    }

    public ResponseEntity<?> updateStudentAccount(
            UpdateStudentRequest request,
            Long id
    ) {
        var student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        studentMapper.update(request, student);
        studentRepository.save(student);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<StudentDto> getStudentById(Long id) {

        var student = studentRepository.findById(id).orElse(null);

        if (student == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(studentMapper.toDto(student));
    }

    public Iterable<StudentDto> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toDto)
                .toList();
    }
}