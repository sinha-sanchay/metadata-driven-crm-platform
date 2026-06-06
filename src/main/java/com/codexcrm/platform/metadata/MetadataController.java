package com.codexcrm.platform.metadata;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/metadata")
public class MetadataController {
    private final MetadataService metadataService;

    public MetadataController(MetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @PostMapping("/objects")
    @ResponseStatus(HttpStatus.CREATED)
    MetadataDtos.ObjectDefinition createObject(@Valid @RequestBody MetadataDtos.ObjectRequest request) {
        return metadataService.createObject(request);
    }

    @GetMapping("/objects")
    List<MetadataDtos.ObjectDefinition> listObjects() {
        return metadataService.listObjects();
    }

    @GetMapping("/objects/{objectName}")
    MetadataDtos.ObjectDefinition getObject(@PathVariable String objectName) {
        return metadataService.getActiveDefinition(objectName);
    }

    @PostMapping("/objects/{objectName}/fields")
    MetadataDtos.ObjectDefinition addField(@PathVariable String objectName, @Valid @RequestBody MetadataDtos.FieldRequest request) {
        return metadataService.addField(objectName, request);
    }

    @PostMapping("/objects/{objectName}/validation-rules")
    @ResponseStatus(HttpStatus.CREATED)
    MetadataDtos.ValidationRuleDefinition addValidationRule(
            @PathVariable String objectName,
            @Valid @RequestBody MetadataDtos.ValidationRuleRequest request
    ) {
        return metadataService.addValidationRule(objectName, request);
    }
}
