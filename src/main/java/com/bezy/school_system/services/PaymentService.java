
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.InvoicePaymentSummaryDto;
import com.bezy.school_system.dtos.PaymentDto;
import com.bezy.school_system.dtos.ReceiptDto;
import com.bezy.school_system.dtos.RecordPaymentRequest;
import com.bezy.school_system.entities.*;
import com.bezy.school_system.repositories.PaymentRepository;
import com.bezy.school_system.repositories.StudentInvoiceRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final StudentInvoiceRepository invoiceRepository;
    private final ReceiptService receiptService;
    private final ActivityLogService activityLogService;

    public PaymentService(
            PaymentRepository paymentRepository,
            StudentInvoiceRepository invoiceRepository,
            ReceiptService receiptService,
            ActivityLogService activityLogService
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.receiptService = receiptService;
        this.activityLogService = activityLogService;
    }

    public PaymentDto recordPayment(
            RecordPaymentRequest request,
            String receivedBy
    ) {
        if (request == null || request.getInvoiceId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invoice ID is required."
            );
        }

        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount must be greater than zero."
            );
        }

        if (request.getAmount().scale() > 2
                || request.getAmount().precision() > 19) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount must have no more than two decimal places."
            );
        }

        if (request.getPaymentMethod() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment method is required."
            );
        }

        if (request.getPaymentDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment date is required."
            );
        }

        if (request.getPaymentDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment date cannot be in the future."
            );
        }

        String reference = request.getPaymentReference() == null
                ? ""
                : request.getPaymentReference().trim();

        if (reference.isBlank() || reference.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A payment reference of 1 to 100 characters is required."
            );
        }

        if (request.getDescription() != null
                && request.getDescription().length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment description cannot exceed 500 characters."
            );
        }

        if (paymentRepository.existsByPaymentReference(reference)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment reference already exists."
            );
        }

        StudentInvoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found."
                ));

        BigDecimal balance = invoice.getBalance();

        if (balance == null || balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This invoice has no outstanding balance."
            );
        }

        if (request.getAmount().compareTo(balance) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds the outstanding invoice balance."
            );
        }

        InvoiceStatus previousStatus = invoice.getStatus();

        Payment payment = new Payment();
        payment.setPaymentReference(reference);
        payment.setInvoice(invoice);
        payment.setAmount(request.getAmount());
        payment.setCurrency(invoice.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setDescription(request.getDescription());
        payment.setReceivedBy(receivedBy);

        payment = paymentRepository.save(payment);

        BigDecimal newAmountPaid = invoice.getAmountPaid()
                .add(request.getAmount());

        BigDecimal newBalance = invoice.getTotalAmount()
                .subtract(newAmountPaid);

        invoice.setAmountPaid(newAmountPaid);
        invoice.setBalance(newBalance);

        if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (invoice.getDueDate() != null
                && invoice.getDueDate().isBefore(LocalDate.now())) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
        } else if (newAmountPaid.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        } else {
            invoice.setStatus(InvoiceStatus.UNPAID);
        }

        invoiceRepository.save(invoice);

        // Automatically generate a receipt for this payment.
        ReceiptDto receipt = receiptService.generateReceipt(
                payment,
                balance,
                newBalance
        );

        // Record the completed payment in the activity log.
        Student student = invoice.getStudent();

        activityLogService.logActivity(
                "CREATE",
                "PAYMENT",
                payment.getId(),
                "Recorded payment "
                        + payment.getPaymentReference()
                        + " for invoice "
                        + invoice.getInvoiceNumber()
                        + " belonging to "
                        + student.getFirstName()
                        + " "
                        + student.getLastName()
                        + ". Payment method: "
                        + payment.getPaymentMethod()
                        + ". Invoice status changed from "
                        + previousStatus
                        + " to "
                        + invoice.getStatus()
        );

        // Include the receipt number in the payment response.
        PaymentDto paymentDto = toPaymentDto(payment);
        paymentDto.setReceiptNumber(receipt.getReceiptNumber());

        return paymentDto;
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PaymentDto> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::toPaymentDto)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public PaymentDto getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found."
                ));

        return toPaymentDto(payment);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PaymentDto> getPaymentsByInvoiceId(Long invoiceId) {
        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Invoice not found."
            );
        }

        return paymentRepository.findByInvoice_IdOrderByPaymentDateDesc(invoiceId)
                .stream()
                .map(this::toPaymentDto)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PaymentDto> getStudentPaymentsByUserId(Long userId) {
        return paymentRepository
                .findByInvoice_Student_User_IdOrderByPaymentDateDesc(userId)
                .stream()
                .map(this::toPaymentDto)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public InvoicePaymentSummaryDto getInvoicePaymentSummary(Long invoiceId) {
        StudentInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invoice not found."
                ));

        InvoicePaymentSummaryDto dto = new InvoicePaymentSummaryDto();
        dto.setInvoiceId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setStudentName(
                invoice.getStudent().getFirstName() + " "
                        + invoice.getStudent().getLastName()
        );
        dto.setRegistrationNumber(
                invoice.getStudent().getRegistrationNumber()
        );
        dto.setCurrency(invoice.getCurrency());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setAmountPaid(invoice.getAmountPaid());
        dto.setBalance(invoice.getBalance());
        dto.setStatus(invoice.getStatus());

        return dto;
    }

    private PaymentDto toPaymentDto(Payment payment) {
        StudentInvoice invoice = payment.getInvoice();
        Student student = invoice.getStudent();

        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setPaymentReference(payment.getPaymentReference());
        dto.setInvoiceId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setStudentId(student.getId());
        dto.setStudentName(
                student.getFirstName() + " " + student.getLastName()
        );
        dto.setRegistrationNumber(student.getRegistrationNumber());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setRecordedAt(payment.getRecordedAt());
        dto.setDescription(payment.getDescription());
        dto.setReceivedBy(payment.getReceivedBy());

        if (payment.getReceipt() != null) {
            dto.setReceiptNumber(
                    payment.getReceipt().getReceiptNumber()
            );
        }

        return dto;
    }
}
