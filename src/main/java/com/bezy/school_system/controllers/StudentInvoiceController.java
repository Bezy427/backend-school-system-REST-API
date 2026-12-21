
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.CreateInvoiceRequest;
import com.bezy.school_system.dtos.StudentInvoiceDto;
import com.bezy.school_system.services.StudentInvoiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/invoices")
public class StudentInvoiceController {

    private final StudentInvoiceService invoiceService;

    public StudentInvoiceController(
            StudentInvoiceService invoiceService
    ) {
        this.invoiceService = invoiceService;
    }

    // PRINCIPAL: Create an invoice
    @PostMapping
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<StudentInvoiceDto> createInvoice(
            @RequestBody CreateInvoiceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(invoiceService.createInvoice(request));
    }

    // PRINCIPAL: View all invoices
    @GetMapping
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<List<StudentInvoiceDto>> getAllInvoices() {

        return ResponseEntity.ok(
                invoiceService.getAllInvoices()
        );
    }

    // PRINCIPAL: View an individual invoice
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<StudentInvoiceDto> getInvoice(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                invoiceService.getInvoice(id)
        );
    }

    // PRINCIPAL: View invoices belonging to a student
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('PRINCIPAL')")
    public ResponseEntity<List<StudentInvoiceDto>> getStudentInvoices(
            @PathVariable Long studentId
    ) {
        return ResponseEntity.ok(
                invoiceService.getStudentInvoices(studentId)
        );
    }

    // STUDENT: View only their own invoices
    @GetMapping("/my-invoices")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<StudentInvoiceDto>> getMyInvoices(
            Authentication authentication
    ) {

        Long userId = Long.valueOf(
                authentication.getPrincipal().toString()
        );

        return ResponseEntity.ok(
                invoiceService.getStudentInvoicesByUserId(userId)
        );
    }
}
