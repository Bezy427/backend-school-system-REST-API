
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.RegisterResultRequest;
import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.dtos.UpdateResultRequest;
import com.bezy.school_system.entities.Result;
import com.bezy.school_system.mappers.ResultMapper;
import com.bezy.school_system.repositories.ResultRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

@Service
public class ResultSlipService {

    private final ResultRepository resultRepository;
    private final ResultMapper resultMapper;
    private final SchoolSettingsService schoolSettingsService;

    public ResultSlipService(
            ResultRepository resultRepository,
            ResultMapper resultMapper,
            SchoolSettingsService schoolSettingsService
    ) {
        this.resultRepository = resultRepository;
        this.resultMapper = resultMapper;
        this.schoolSettingsService = schoolSettingsService;
    }

    @Transactional
    public ResponseEntity<?> createResultSlip(
            RegisterResultRequest request
    ) {
        Result result = new Result();

        result.setMarks(request.getMarks());
        result.setGrade(
                schoolSettingsService.calculateGrade( new BigDecimal(request.getMarks()))
        );
        result.setStatus(request.getStatus());

        Result savedResult = resultRepository.save(result);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resultMapper.toDto(savedResult));
    }

    @Transactional(readOnly = true)
    public Iterable<ResultDto> getAllResults() {

        return resultRepository.findAll()
                .stream()
                .map(resultMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResultDto> getResultById(Long id) {

        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Result not found"
                ));

        return ResponseEntity.ok(resultMapper.toDto(result));
    }

    @Transactional
    public ResponseEntity<ResultDto> updateResultById(
            Long id,
            UpdateResultRequest request
    ) {

        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Result not found"
                ));

        result.setMarks(request.getMarks());
        result.setGrade(
                schoolSettingsService.calculateGrade( new BigDecimal(request.getMarks()))
        );

        if (request.getStatus() != null) {
            result.setStatus(request.getStatus());
        }

        Result updatedResult = resultRepository.save(result);

        return ResponseEntity.ok(resultMapper.toDto(updatedResult));
    }

    @Transactional
    public ResponseEntity<Void> deleteResultById(Long id) {

        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Result not found"
                ));

        resultRepository.delete(result);

        return ResponseEntity.noContent().build();
    }
}
