
package com.bezy.school_system.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(
        name = "fee_structures",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_fee_structure",
                        columnNames = {
                                "grade",
                                "academic_year",
                                "term",
                                "currency"
                        }
                )
        }
)
public class FeeStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String grade;

    @Column(name = "academic_year", nullable = false, length = 4)
    private String academicYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SchoolTerm term;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FeeCurrency currency;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(
            mappedBy = "feeStructure",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<FeeItem> feeItems = new ArrayList<>();

    public FeeStructure() {
    }
}
