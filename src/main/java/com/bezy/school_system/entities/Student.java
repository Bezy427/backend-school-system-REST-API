package com.bezy.school_system.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username")
    private String username;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email")
    private String email;

    @Column(name = "registration_number")
    private String registrationNumber;

    @Column(name = "grade")
    private String grade;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "gender")
    private String gender;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "parent_contact")
    private String parentContact;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;

    public Student() {
    }

    public Student(
            Long id,
            String username,
            String firstName,
            String lastName,
            String email,
            String registrationNumber,
            String grade,
            LocalDate dateOfBirth,
            String gender,
            User user,
            String parentContact,
            Role role
    ) {
        this.id = id;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.registrationNumber = registrationNumber;
        this.grade = grade;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.user = user;
        this.parentContact = parentContact;
        this.role = role;
    }

}