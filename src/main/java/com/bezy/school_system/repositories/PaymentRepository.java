
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReference(String paymentReference);

    List<Payment> findByInvoice_IdOrderByPaymentDateDesc(Long invoiceId);

    List<Payment> findByInvoice_Student_IdOrderByPaymentDateDesc(
            Long studentId
    );

    List<Payment> findByInvoice_Student_User_IdOrderByPaymentDateDesc(
            Long userId
    );

    boolean existsByPaymentReference(String paymentReference);
}
