
package com.bezy.school_system.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @NotNull
    @Column(name = "due_date", nullable = false)
    private LocalDateTime dueDate;

    @NotNull
    @Size(max = 255)
    @Column(name = "actions", nullable = false)
    private String actions;

    // Academic year associated with this assignment.
    @Column(name = "academic_year", length = 20)
    private String academicYear;

    public Assignment() {
    }

    public Assignment(
            Long id,
            Subject subject,
            Teacher teacher,
            LocalDateTime dueDate,
            String actions
    ) {
        this.id = id;
        this.subject = subject;
        this.teacher = teacher;
        this.dueDate = dueDate;
        this.actions = actions;
    }
}
