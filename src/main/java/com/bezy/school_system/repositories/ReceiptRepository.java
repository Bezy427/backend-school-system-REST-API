
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReceiptRepository extends JpaRepository<Receipt, Long> {

    Optional<Receipt> findByReceiptNumber(String receiptNumber);

    Optional<Receipt> findByPayment_Id(Long paymentId);

    List<Receipt> findByPayment_Invoice_Student_IdOrderByIssuedAtDesc(
            Long studentId
    );

    List<Receipt> findByPayment_Invoice_Student_User_IdOrderByIssuedAtDesc(
            Long userId
    );

    boolean existsByReceiptNumber(String receiptNumber);

    boolean existsByPayment_Id(Long paymentId);
}
