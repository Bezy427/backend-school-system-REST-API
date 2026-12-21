
package com.bezy.school_system.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "receipts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_receipt_number",
                        columnNames = "receipt_number"
                ),
                @UniqueConstraint(
                        name = "uk_receipt_payment",
                        columnNames = "payment_id"
                )
        }
)
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "receipt_number",
            nullable = false,
            unique = true,
            length = 50
    )
    private String receiptNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "payment_id",
            nullable = false,
            unique = true
    )
    private Payment payment;

    @Column(
            name = "previous_balance",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal previousBalance;

    @Column(
            name = "remaining_balance",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal remainingBalance;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    public Receipt() {
    }

    @PrePersist
    public void onCreate() {
        if (issuedAt == null) {
            issuedAt = LocalDateTime.now();
        }
    }
}
