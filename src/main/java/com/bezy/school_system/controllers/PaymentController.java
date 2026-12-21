
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.InvoicePaymentSummaryDto;
import com.bezy.school_system.dtos.PaymentDto;
import com.bezy.school_system.dtos.RecordPaymentRequest;
import com.bezy.school_system.services.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // PRINCIPAL: Record a payment
    @PostMapping
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<PaymentDto> recordPayment(
            @RequestBody RecordPaymentRequest request,
            Authentication authentication
    ) {
        String receivedBy = authentication.getPrincipal().toString();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.recordPayment(request, receivedBy));
    }

    // PRINCIPAL: View all payments
    @GetMapping
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<List<PaymentDto>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments()
        );
    }

    // PRINCIPAL: View an individual payment
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<PaymentDto> getPayment(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                paymentService.getPaymentById(id)
        );
    }

    // PRINCIPAL: View payments for an invoice
    @GetMapping("/invoice/{invoiceId}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<List<PaymentDto>> getInvoicePayments(
            @PathVariable Long invoiceId
    ) {
        return ResponseEntity.ok(
                paymentService.getPaymentsByInvoiceId(invoiceId)
        );
    }

    // PRINCIPAL: View invoice payment summary
    @GetMapping("/invoice/{invoiceId}/summary")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<InvoicePaymentSummaryDto> getInvoicePaymentSummary(
            @PathVariable Long invoiceId
    ) {
        return ResponseEntity.ok(
                paymentService.getInvoicePaymentSummary(invoiceId)
        );
    }

    // STUDENT: View only their own payments
    @GetMapping("/my-payments")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PaymentDto>> getMyPayments(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                paymentService.getStudentPaymentsByUserId(userId)
        );
    }
}
