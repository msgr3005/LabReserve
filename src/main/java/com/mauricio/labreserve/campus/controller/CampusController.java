package com.mauricio.labreserve.campus.controller;

import com.mauricio.labreserve.campus.dto.CampusResponse;
import com.mauricio.labreserve.campus.dto.CreateCampusRequest;
import com.mauricio.labreserve.campus.dto.UpdateCampusRequest;
import com.mauricio.labreserve.campus.service.CampusService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/campuses")
public class CampusController {

    private final CampusService campusService;

    @PostMapping
    public ResponseEntity<CampusResponse> create(
            @Valid @RequestBody CreateCampusRequest request
    ) {
        CampusResponse response = campusService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<CampusResponse> findAll() {
        return campusService.findAll();
    }

    @GetMapping("/{id}")
    public CampusResponse findById(@PathVariable Long id) {
        return campusService.findById(id);
    }

    @PutMapping("/{id}")
    public CampusResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCampusRequest request
    ) {
        return campusService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        campusService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
