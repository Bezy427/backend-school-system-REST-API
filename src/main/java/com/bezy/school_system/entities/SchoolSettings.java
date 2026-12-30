
package com.bezy.school_system.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "school_settings")
public class SchoolSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "school_name", nullable = false)
    private String schoolName;

    @Column(name = "school_address")
    private String address;

    @Column(name = "school_phone")
    private String phone;

    @Column(name = "school_email")
    private String email;

    @Column(name = "school_website")
    private String website;

    @Column(name = "school_logo_url")
    private String logoUrl;

    @Column(name = "academic_year", length = 20)
    private String academicYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_term")
    private SchoolTerm currentTerm;

    @OneToMany(
            mappedBy = "schoolSettings",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("minimumMark DESC")
    private List<GradeBoundary> gradeBoundaries = new ArrayList<>();
}
