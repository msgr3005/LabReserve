package com.mauricio.labreserve.laboratory.controller;

import com.mauricio.labreserve.laboratory.dto.CreateLaboratoryRequest;
import com.mauricio.labreserve.laboratory.dto.LaboratoryResponse;
import com.mauricio.labreserve.laboratory.dto.UpdateLaboratoryRequest;
import com.mauricio.labreserve.laboratory.service.LaboratoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/laboratories")
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    @PostMapping
    public ResponseEntity<LaboratoryResponse> create(
            @Valid @RequestBody CreateLaboratoryRequest request
    ) {
        LaboratoryResponse response = laboratoryService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<LaboratoryResponse> findAll(
            @RequestParam(required = false) Long buildingId
    ) {
        return laboratoryService.findAll(buildingId);
    }

    @GetMapping("/{id}")
    public LaboratoryResponse findById(@PathVariable Long id) {
        return laboratoryService.findById(id);
    }

    @PutMapping("/{id}")
    public LaboratoryResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLaboratoryRequest request
    ) {
        return laboratoryService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        laboratoryService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
