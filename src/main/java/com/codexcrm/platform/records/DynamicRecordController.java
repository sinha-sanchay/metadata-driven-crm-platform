package com.codexcrm.platform.records;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/objects/{objectName}/records")
public class DynamicRecordController {
    private final DynamicRecordService dynamicRecordService;

    public DynamicRecordController(DynamicRecordService dynamicRecordService) {
        this.dynamicRecordService = dynamicRecordService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RecordDtos.RecordResponse create(@PathVariable String objectName, @Valid @RequestBody RecordDtos.RecordRequest request) {
        return dynamicRecordService.create(objectName, request);
    }

    @GetMapping
    Page<RecordDtos.RecordResponse> list(@PathVariable String objectName, @ParameterObject Pageable pageable) {
        return dynamicRecordService.list(objectName, pageable);
    }

    @PutMapping("/{id}")
    RecordDtos.RecordResponse update(
            @PathVariable String objectName,
            @PathVariable UUID id,
            @Valid @RequestBody RecordDtos.RecordRequest request
    ) {
        return dynamicRecordService.update(objectName, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String objectName, @PathVariable UUID id) {
        dynamicRecordService.delete(objectName, id);
    }
}
