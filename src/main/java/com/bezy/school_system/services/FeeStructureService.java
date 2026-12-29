
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.CreateFeeStructureRequest;
import com.bezy.school_system.dtos.FeeItemDto;
import com.bezy.school_system.dtos.FeeItemRequest;
import com.bezy.school_system.dtos.FeeStructureDto;
import com.bezy.school_system.entities.FeeItem;
import com.bezy.school_system.entities.FeeStructure;
import com.bezy.school_system.repositories.FeeItemRepository;
import com.bezy.school_system.repositories.FeeStructureRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class FeeStructureService {

    private final FeeStructureRepository feeStructureRepository;
    private final FeeItemRepository feeItemRepository;
    private final ActivityLogService activityLogService;

    public FeeStructureService(
            FeeStructureRepository feeStructureRepository,
            FeeItemRepository feeItemRepository,
            ActivityLogService activityLogService
    ) {
        this.feeStructureRepository = feeStructureRepository;
        this.feeItemRepository = feeItemRepository;
        this.activityLogService = activityLogService;
    }

    public FeeStructureDto createFeeStructure(
            CreateFeeStructureRequest request
    ) {

        validateRequest(request);

        if (feeStructureRepository
                .existsByGradeAndAcademicYearAndTermAndCurrency(
                        request.getGrade().trim(),
                        request.getAcademicYear().trim(),
                        request.getTerm(),
                        request.getCurrency()
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A fee structure already exists for this grade, year, term and currency."
            );
        }

        FeeStructure structure = new FeeStructure();

        structure.setGrade(request.getGrade().trim());
        structure.setAcademicYear(request.getAcademicYear().trim());
        structure.setTerm(request.getTerm());
        structure.setCurrency(request.getCurrency());
        structure.setDescription(request.getDescription());
        structure.setActive(true);

        addFeeItems(structure, request.getFeeItems());

        FeeStructure savedStructure =
                feeStructureRepository.save(structure);

        activityLogService.logActivity(
                "CREATE",
                "FEE_STRUCTURE",
                savedStructure.getId(),
                "Created fee structure for "
                        + savedStructure.getGrade()
                        + ", academic year "
                        + savedStructure.getAcademicYear()
                        + ", term "
                        + savedStructure.getTerm()
        );

        return toDto(savedStructure);
    }

    public FeeStructureDto updateFeeStructure(
            Long id,
            CreateFeeStructureRequest request
    ) {

        validateRequest(request);

        FeeStructure structure = feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure not found."
                ));

        boolean duplicate =
                feeStructureRepository
                        .existsByGradeAndAcademicYearAndTermAndCurrency(
                                request.getGrade().trim(),
                                request.getAcademicYear().trim(),
                                request.getTerm(),
                                request.getCurrency()
                        )
                        && !isSameStructure(structure, request);

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another fee structure already exists with these details."
            );
        }

        structure.setGrade(request.getGrade().trim());
        structure.setAcademicYear(request.getAcademicYear().trim());
        structure.setTerm(request.getTerm());
        structure.setCurrency(request.getCurrency());
        structure.setDescription(request.getDescription());

        structure.getFeeItems().clear();

        addFeeItems(structure, request.getFeeItems());

        FeeStructure updatedStructure =
                feeStructureRepository.save(structure);

        activityLogService.logActivity(
                "UPDATE",
                "FEE_STRUCTURE",
                updatedStructure.getId(),
                "Updated fee structure for "
                        + updatedStructure.getGrade()
                        + ", academic year "
                        + updatedStructure.getAcademicYear()
                        + ", term "
                        + updatedStructure.getTerm()
        );

        return toDto(updatedStructure);
    }

    public FeeStructureDto getFeeStructure(Long id) {

        FeeStructure structure = findStructure(id);

        return toDto(structure);
    }

    public List<FeeStructureDto> getAllFeeStructures() {

        return feeStructureRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<FeeStructureDto> getFeeStructuresByAcademicYear(
            String academicYear
    ) {

        return feeStructureRepository.findByAcademicYear(academicYear)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<FeeStructureDto> getFeeStructuresByGrade(
            String grade
    ) {

        return feeStructureRepository.findByGrade(grade)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public void deleteFeeStructure(Long id) {

        FeeStructure structure = findStructure(id);

        activityLogService.logActivity(
                "DELETE",
                "FEE_STRUCTURE",
                structure.getId(),
                "Deleted fee structure for "
                        + structure.getGrade()
                        + ", academic year "
                        + structure.getAcademicYear()
                        + ", term "
                        + structure.getTerm()
        );

        feeStructureRepository.delete(structure);
    }

    public FeeStructureDto changeActiveStatus(
            Long id,
            boolean active
    ) {

        FeeStructure structure = findStructure(id);

        structure.setActive(active);

        FeeStructure updatedStructure =
                feeStructureRepository.save(structure);

        activityLogService.logActivity(
                "UPDATE",
                "FEE_STRUCTURE",
                updatedStructure.getId(),
                (active ? "Activated" : "Deactivated")
                        + " fee structure for "
                        + updatedStructure.getGrade()
                        + ", academic year "
                        + updatedStructure.getAcademicYear()
        );

        return toDto(updatedStructure);
    }

    private void addFeeItems(
            FeeStructure structure,
            List<FeeItemRequest> requests
    ) {

        if (requests == null || requests.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one fee item is required."
            );
        }

        Set<String> names = new HashSet<>();

        for (FeeItemRequest request : requests) {

            validateFeeItem(request);

            String normalizedName =
                    request.getName().trim().toLowerCase(Locale.ROOT);

            if (!names.add(normalizedName)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate fee item name: " + request.getName()
                );
            }

            FeeItem item = new FeeItem();

            item.setName(request.getName().trim());
            item.setDescription(request.getDescription());

            item.setAmount(
                    request.getAmount().setScale(2)
            );

            item.setFeeStructure(structure);

            structure.getFeeItems().add(item);
        }
    }

    private void validateRequest(CreateFeeStructureRequest request) {

        if (request == null
                || request.getGrade() == null
                || request.getGrade().isBlank()
                || request.getAcademicYear() == null
                || !request.getAcademicYear().matches("\\d{4}")
                || request.getTerm() == null
                || request.getCurrency() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Grade, valid academic year, term and currency are required."
            );
        }
    }

    private void validateFeeItem(FeeItemRequest request) {

        if (request == null
                || request.getName() == null
                || request.getName().isBlank()
                || request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0
                || request.getAmount().scale() > 2
                || request.getAmount().precision() > 19) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Each fee item requires a name and a positive amount with at most two decimal places."
            );
        }
    }

    private boolean isSameStructure(
            FeeStructure structure,
            CreateFeeStructureRequest request
    ) {

        return structure.getId() != null
                && structure.getGrade().equalsIgnoreCase(
                request.getGrade().trim())
                && structure.getAcademicYear().equals(
                request.getAcademicYear().trim())
                && structure.getTerm() == request.getTerm()
                && structure.getCurrency() == request.getCurrency();
    }

    private FeeStructure findStructure(Long id) {

        return feeStructureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fee structure not found."
                ));
    }

    private FeeStructureDto toDto(FeeStructure structure) {

        FeeStructureDto dto = new FeeStructureDto();

        dto.setId(structure.getId());
        dto.setGrade(structure.getGrade());
        dto.setAcademicYear(structure.getAcademicYear());
        dto.setTerm(structure.getTerm());
        dto.setCurrency(structure.getCurrency());
        dto.setDescription(structure.getDescription());
        dto.setActive(structure.isActive());

        List<FeeItemDto> items = structure.getFeeItems()
                .stream()
                .map(item -> {

                    FeeItemDto itemDto = new FeeItemDto();

                    itemDto.setId(item.getId());
                    itemDto.setName(item.getName());
                    itemDto.setDescription(item.getDescription());
                    itemDto.setAmount(item.getAmount());

                    return itemDto;
                })
                .toList();

        dto.setFeeItems(items);

        BigDecimal total = items.stream()
                .map(FeeItemDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setTotalAmount(total);

        return dto;
    }
}
