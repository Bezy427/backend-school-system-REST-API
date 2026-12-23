
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.ReceiptDto;
import com.bezy.school_system.entities.*;
import com.bezy.school_system.repositories.ReceiptRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReceiptService {

    private final ReceiptRepository receiptRepository;

    public ReceiptService(ReceiptRepository receiptRepository) {
        this.receiptRepository = receiptRepository;
    }

    public ReceiptDto generateReceipt(
            Payment payment,
            BigDecimal previousBalance,
            BigDecimal remainingBalance
    ) {
        if (payment == null || payment.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A saved payment is required to generate a receipt."
            );
        }

        if (receiptRepository.existsByPayment_Id(payment.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A receipt already exists for this payment."
            );
        }

        if (previousBalance == null || remainingBalance == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Previous and remaining balances are required."
            );
        }

        Receipt receipt = new Receipt();
        receipt.setReceiptNumber(generateReceiptNumber());
        receipt.setPayment(payment);
        receipt.setPreviousBalance(previousBalance);
        receipt.setRemainingBalance(remainingBalance);

        Receipt savedReceipt = receiptRepository.save(receipt);

// Keep the bidirectional relationship synchronized
        payment.setReceipt(savedReceipt);

        return toDto(savedReceipt);
    }

    public ReceiptDto getReceiptById(Long id) {
        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receipt not found."
                ));

        return toDto(receipt);
    }

    public ReceiptDto getReceiptByNumber(String receiptNumber) {
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receipt not found."
                ));

        return toDto(receipt);
    }

    public ReceiptDto getReceiptByPaymentId(Long paymentId) {
        Receipt receipt = receiptRepository.findByPayment_Id(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receipt not found for this payment."
                ));

        return toDto(receipt);
    }

    public List<ReceiptDto> getStudentReceipts(Long studentId) {
        return receiptRepository
                .findByPayment_Invoice_Student_IdOrderByIssuedAtDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<ReceiptDto> getStudentReceiptsByUserId(Long userId) {
        return receiptRepository
                .findByPayment_Invoice_Student_User_IdOrderByIssuedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private String generateReceiptNumber() {
        String receiptNumber;

        do {
            receiptNumber = "RCP-" +
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 12)
                            .toUpperCase();
        } while (receiptRepository.existsByReceiptNumber(receiptNumber));

        return receiptNumber;
    }

    private ReceiptDto toDto(Receipt receipt) {
        Payment payment = receipt.getPayment();
        StudentInvoice invoice = payment.getInvoice();
        Student student = invoice.getStudent();

        ReceiptDto dto = new ReceiptDto();

        dto.setId(receipt.getId());
        dto.setReceiptNumber(receipt.getReceiptNumber());

        dto.setPaymentId(payment.getId());
        dto.setPaymentReference(payment.getPaymentReference());

        dto.setInvoiceId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());

        dto.setStudentId(student.getId());
        dto.setStudentName(
                student.getFirstName() + " " + student.getLastName()
        );
        dto.setRegistrationNumber(student.getRegistrationNumber());
        dto.setGrade(student.getGrade());

        dto.setAcademicYear(invoice.getAcademicYear());
        dto.setTerm(invoice.getTerm().name());

        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentDate(payment.getPaymentDate());

        dto.setPreviousBalance(receipt.getPreviousBalance());
        dto.setRemainingBalance(receipt.getRemainingBalance());

        dto.setIssuedAt(receipt.getIssuedAt());
        dto.setReceivedBy(payment.getReceivedBy());
        dto.setDescription(payment.getDescription());

        return dto;
    }
}
