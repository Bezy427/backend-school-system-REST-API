
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.ReceiptDto;
import com.bezy.school_system.services.ReceiptService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/receipts")
public class ReceiptController {

    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    // PRINCIPAL: Retrieve a receipt by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<ReceiptDto> getReceiptById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                receiptService.getReceiptById(id)
        );
    }

    // PRINCIPAL: Retrieve a receipt by receipt number
    @GetMapping("/number/{receiptNumber}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<ReceiptDto> getReceiptByNumber(
            @PathVariable String receiptNumber
    ) {
        return ResponseEntity.ok(
                receiptService.getReceiptByNumber(receiptNumber)
        );
    }

    // PRINCIPAL: Retrieve a receipt by payment ID
    @GetMapping("/payment/{paymentId}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<ReceiptDto> getReceiptByPaymentId(
            @PathVariable Long paymentId
    ) {
        return ResponseEntity.ok(
                receiptService.getReceiptByPaymentId(paymentId)
        );
    }

    // PRINCIPAL: Retrieve all receipts belonging to a student
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<List<ReceiptDto>> getStudentReceipts(
            @PathVariable Long studentId
    ) {
        return ResponseEntity.ok(
                receiptService.getStudentReceipts(studentId)
        );
    }

    // STUDENT: Retrieve only their own receipts
    @GetMapping("/my-receipts")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ReceiptDto>> getMyReceipts(
            Authentication authentication
    ) {
        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                receiptService.getStudentReceiptsByUserId(userId)
        );
    }
}
