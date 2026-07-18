package com.mauricio.labreserve.building.controller;

import com.mauricio.labreserve.building.dto.BuildingResponse;
import com.mauricio.labreserve.building.dto.CreateBuildingRequest;
import com.mauricio.labreserve.building.dto.UpdateBuildingRequest;
import com.mauricio.labreserve.building.service.BuildingService;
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
@RequestMapping("/api/v1/buildings")
public class BuildingController {

    private final BuildingService buildingService;

    @PostMapping
    public ResponseEntity<BuildingResponse> create(
            @Valid @RequestBody CreateBuildingRequest request
    ) {
        BuildingResponse response = buildingService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<BuildingResponse> findAll(
            @RequestParam(required = false) Long campusId
    ) {
        return buildingService.findAll(campusId);
    }

    @GetMapping("/{id}")
    public BuildingResponse findById(@PathVariable Long id) {
        return buildingService.findById(id);
    }

    @PutMapping("/{id}")
    public BuildingResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBuildingRequest request
    ) {
        return buildingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        buildingService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
