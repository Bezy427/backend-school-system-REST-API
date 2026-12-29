
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.CreateInvoiceRequest;
import com.bezy.school_system.dtos.InvoiceItemDto;
import com.bezy.school_system.dtos.StudentInvoiceDto;
import com.bezy.school_system.entities.*;
import com.bezy.school_system.repositories.FeeStructureRepository;
import com.bezy.school_system.repositories.StudentInvoiceRepository;
import com.bezy.school_system.repositories.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class StudentInvoiceService {

    private final StudentInvoiceRepository invoiceRepository;
    private final StudentRepository studentRepository;
    private final FeeStructureRepository feeStructureRepository;
    private final ActivityLogService activityLogService;

    public StudentInvoiceService(
            StudentInvoiceRepository invoiceRepository,
            StudentRepository studentRepository,
            FeeStructureRepository feeStructureRepository,
            ActivityLogService activityLogService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.studentRepository = studentRepository;
        this.feeStructureRepository = feeStructureRepository;
        this.activityLogService = activityLogService;
    }

    public StudentInvoiceDto createInvoice(CreateInvoiceRequest request) {

        validateRequest(request);

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found."
                ));

        FeeStructure structure =
                feeStructureRepository.findById(request.getFeeStructureId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fee structure not found."
                        ));

        if (!structure.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot generate an invoice from an inactive fee structure."
            );
        }

        if (student.getGrade() == null
                || !student.getGrade().trim().equalsIgnoreCase(
                structure.getGrade().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The student's grade does not match the fee structure."
            );
        }

        if (invoiceRepository.existsByStudent_IdAndFeeStructure_Id(
                student.getId(),
                structure.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An invoice already exists for this student and fee structure."
            );
        }

        if (structure.getFeeItems() == null
                || structure.getFeeItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The fee structure has no fee items."
            );
        }

        StudentInvoice invoice = new StudentInvoice();

        invoice.setInvoiceNumber(generateInvoiceNumber());

        invoice.setStudent(student);
        invoice.setFeeStructure(structure);

        invoice.setAcademicYear(structure.getAcademicYear());
        invoice.setTerm(structure.getTerm());
        invoice.setCurrency(structure.getCurrency());

        invoice.setIssueDate(LocalDate.now());
        invoice.setDueDate(request.getDueDate());

        BigDecimal total = BigDecimal.ZERO;

        for (FeeItem feeItem : structure.getFeeItems()) {

            InvoiceItem item = new InvoiceItem();

            item.setName(feeItem.getName());
            item.setDescription(feeItem.getDescription());
            item.setAmount(feeItem.getAmount());
            item.setInvoice(invoice);

            invoice.getInvoiceItems().add(item);

            total = total.add(feeItem.getAmount());
        }

        invoice.setTotalAmount(total);
        invoice.setAmountPaid(BigDecimal.ZERO);
        invoice.setBalance(total);
        invoice.setStatus(InvoiceStatus.UNPAID);

        StudentInvoice savedInvoice =
                invoiceRepository.save(invoice);

        activityLogService.logActivity(
                "CREATE",
                "INVOICE",
                savedInvoice.getId(),
                "Generated invoice "
                        + savedInvoice.getInvoiceNumber()
                        + " for student "
                        + student.getFirstName()
                        + " "
                        + student.getLastName()
        );

        return toDto(savedInvoice);
    }

    public StudentInvoiceDto getInvoice(Long id) {

        StudentInvoice invoice = findInvoice(id);

        return toDto(invoice);
    }

    public List<StudentInvoiceDto> getAllInvoices() {

        return invoiceRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<StudentInvoiceDto> getStudentInvoices(Long studentId) {

        return invoiceRepository
                .findByStudent_IdOrderByIssueDateDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<StudentInvoiceDto> getStudentInvoicesByUserId(Long userId) {

        return invoiceRepository
                .findByStudent_User_IdOrderByIssueDateDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private void validateRequest(CreateInvoiceRequest request) {

        if (request == null
                || request.getStudentId() == null
                || request.getFeeStructureId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Student ID and fee structure ID are required."
            );
        }

        if (request.getDueDate() != null
                && request.getDueDate().isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invoice due date cannot be in the past."
            );
        }
    }

    private String generateInvoiceNumber() {

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        return "INV-" + date + "-"
                + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);
    }

    private StudentInvoice findInvoice(Long id) {

        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found."
                ));
    }

    private StudentInvoiceDto toDto(StudentInvoice invoice) {

        StudentInvoiceDto dto = new StudentInvoiceDto();

        dto.setId(invoice.getId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());

        Student student = invoice.getStudent();

        dto.setStudentId(student.getId());
        dto.setStudentName(
                student.getFirstName() + " " + student.getLastName()
        );
        dto.setRegistrationNumber(student.getRegistrationNumber());
        dto.setGrade(student.getGrade());

        dto.setFeeStructureId(invoice.getFeeStructure().getId());

        dto.setAcademicYear(invoice.getAcademicYear());
        dto.setTerm(invoice.getTerm());
        dto.setCurrency(invoice.getCurrency());

        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setAmountPaid(invoice.getAmountPaid());
        dto.setBalance(invoice.getBalance());

        dto.setStatus(invoice.getStatus());

        dto.setIssueDate(invoice.getIssueDate());
        dto.setDueDate(invoice.getDueDate());

        List<InvoiceItemDto> items = invoice.getInvoiceItems()
                .stream()
                .map(item -> {

                    InvoiceItemDto itemDto = new InvoiceItemDto();

                    itemDto.setId(item.getId());
                    itemDto.setName(item.getName());
                    itemDto.setDescription(item.getDescription());
                    itemDto.setAmount(item.getAmount());

                    return itemDto;
                })
                .toList();

        dto.setInvoiceItems(items);

        return dto;
    }
}
