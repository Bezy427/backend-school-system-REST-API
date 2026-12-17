
package com.bezy.school_system.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "attendances")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "status")
    private String status;

    @Column(name = "academic_year", length = 20)
    private String academicYear;

    public Attendance() {
    }

    // Preserve the original constructor
    public Attendance(
            Long id,
            Student student,
            Subject subject,
            LocalDate date,
            String status
    ) {
        this.id = id;
        this.student = student;
        this.subject = subject;
        this.date = date;
        this.status = status;
    }

    // Constructor including academic year
    public Attendance(
            Long id,
            Student student,
            Subject subject,
            LocalDate date,
            String status,
            String academicYear
    ) {
        this.id = id;
        this.student = student;
        this.subject = subject;
        this.date = date;
        this.status = status;
        this.academicYear = academicYear;
    }
}
