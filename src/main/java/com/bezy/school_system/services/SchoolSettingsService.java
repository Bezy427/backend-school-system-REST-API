
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.GradeBoundaryDto;
import com.bezy.school_system.dtos.SchoolSettingsDto;
import com.bezy.school_system.dtos.UpdateSchoolSettingsRequest;
import com.bezy.school_system.entities.GradeBoundary;
import com.bezy.school_system.entities.SchoolSettings;
import com.bezy.school_system.repositories.SchoolSettingsRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class SchoolSettingsService {

    private static final BigDecimal MIN_MARK = BigDecimal.ZERO;
    private static final BigDecimal MAX_MARK = new BigDecimal("100");

    private final SchoolSettingsRepository schoolSettingsRepository;
    private final ActivityLogService activityLogService;

    public SchoolSettingsService(
            SchoolSettingsRepository schoolSettingsRepository,
            ActivityLogService activityLogService
    ) {
        this.schoolSettingsRepository = schoolSettingsRepository;
        this.activityLogService = activityLogService;
    }

    // GET SCHOOL SETTINGS
    @Transactional(readOnly = true)
    public SchoolSettingsDto getSettings() {

        SchoolSettings settings = schoolSettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "School settings have not been configured yet."
                ));

        return toDto(settings);
    }

    // CREATE OR UPDATE SCHOOL SETTINGS
    @Transactional
    public SchoolSettingsDto saveSettings(
            UpdateSchoolSettingsRequest request
    ) {

        validateGradeBoundaries(request.getGradeBoundaries());

        SchoolSettings settings = schoolSettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseGet(SchoolSettings::new);

        boolean creating = settings.getId() == null;

        settings.setSchoolName(request.getSchoolName().trim());
        settings.setAddress(request.getAddress());
        settings.setPhone(request.getPhone());
        settings.setEmail(request.getEmail());
        settings.setWebsite(request.getWebsite());
        settings.setLogoUrl(request.getLogoUrl());
        settings.setAcademicYear(request.getAcademicYear().trim());
        settings.setCurrentTerm(request.getCurrentTerm());

        List<GradeBoundary> boundaries = new ArrayList<>();

        if (request.getGradeBoundaries() != null) {

            for (GradeBoundaryDto dto : request.getGradeBoundaries()) {

                GradeBoundary boundary = new GradeBoundary();

                boundary.setMinimumMark(dto.getMinimumMark());
                boundary.setMaximumMark(dto.getMaximumMark());
                boundary.setGrade(dto.getGrade().trim());
                boundary.setDescription(dto.getDescription());
                boundary.setSchoolSettings(settings);

                boundaries.add(boundary);
            }
        }

        settings.getGradeBoundaries().clear();
        settings.getGradeBoundaries().addAll(boundaries);

        SchoolSettings savedSettings =
                schoolSettingsRepository.save(settings);

        activityLogService.logActivity(
                creating ? "CREATE" : "UPDATE",
                "SCHOOL_SETTINGS",
                savedSettings.getId(),
                creating
                        ? "Initial school system settings configured."
                        : "School system settings updated."
        );

        return toDto(savedSettings);
    }

    // CALCULATE GRADE FROM MARKS
    @Transactional(readOnly = true)
    public String calculateGrade(BigDecimal marks) {

        if (marks == null
                || marks.compareTo(MIN_MARK) < 0
                || marks.compareTo(MAX_MARK) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Marks must be between 0 and 100."
            );
        }

        SchoolSettings settings = schoolSettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "School grading settings have not been configured."
                ));

        return settings.getGradeBoundaries()
                .stream()
                .filter(boundary ->
                        marks.compareTo(boundary.getMinimumMark()) >= 0
                                && marks.compareTo(boundary.getMaximumMark()) <= 0
                )
                .map(GradeBoundary::getGrade)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No grade boundary matches the supplied marks."
                ));
    }

    // VALIDATE GRADING RANGES
    private void validateGradeBoundaries(
            List<GradeBoundaryDto> boundaries
    ) {

        if (boundaries == null || boundaries.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one grade boundary is required."
            );
        }

        List<GradeBoundaryDto> sorted = boundaries.stream()
                .sorted(Comparator.comparing(
                        GradeBoundaryDto::getMinimumMark,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .toList();

        if (sorted.get(0).getMinimumMark() == null
                || sorted.get(0).getMinimumMark().compareTo(MIN_MARK) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Grading boundaries must start at 0."
            );
        }

        GradeBoundaryDto previous = null;

        for (GradeBoundaryDto boundary : sorted) {

            if (boundary.getMinimumMark() == null
                    || boundary.getMaximumMark() == null
                    || boundary.getGrade() == null
                    || boundary.getGrade().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Every grading boundary requires minimum, maximum and grade."
                );
            }

            BigDecimal minimum = boundary.getMinimumMark();
            BigDecimal maximum = boundary.getMaximumMark();

            if (minimum.compareTo(MIN_MARK) < 0
                    || maximum.compareTo(MAX_MARK) > 0
                    || minimum.compareTo(maximum) > 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid grading range. Marks must be between 0 and 100."
                );
            }

            if (previous != null) {

                BigDecimal expectedMinimum =
                        previous.getMaximumMark().add(new BigDecimal("0.01"));

                if (minimum.compareTo(expectedMinimum) != 0) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Grading boundaries must not overlap or contain gaps."
                    );
                }
            }

            previous = boundary;
        }

        if (sorted.get(sorted.size() - 1)
                .getMaximumMark()
                .compareTo(MAX_MARK) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Grading boundaries must end at 100."
            );
        }
    }

    // CONVERT ENTITY TO DTO
    private SchoolSettingsDto toDto(SchoolSettings settings) {

        SchoolSettingsDto dto = new SchoolSettingsDto();

        dto.setId(settings.getId());
        dto.setSchoolName(settings.getSchoolName());
        dto.setAddress(settings.getAddress());
        dto.setPhone(settings.getPhone());
        dto.setEmail(settings.getEmail());
        dto.setWebsite(settings.getWebsite());
        dto.setLogoUrl(settings.getLogoUrl());
        dto.setAcademicYear(settings.getAcademicYear());
        dto.setCurrentTerm(settings.getCurrentTerm());

        dto.setGradeBoundaries(
                settings.getGradeBoundaries()
                        .stream()
                        .map(this::toGradeBoundaryDto)
                        .toList()
        );

        return dto;
    }

    private GradeBoundaryDto toGradeBoundaryDto(
            GradeBoundary boundary
    ) {

        GradeBoundaryDto dto = new GradeBoundaryDto();

        dto.setId(boundary.getId());
        dto.setMinimumMark(boundary.getMinimumMark());
        dto.setMaximumMark(boundary.getMaximumMark());
        dto.setGrade(boundary.getGrade());
        dto.setDescription(boundary.getDescription());

        return dto;
    }
}
