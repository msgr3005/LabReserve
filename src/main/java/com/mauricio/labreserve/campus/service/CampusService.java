package com.mauricio.labreserve.campus.service;

import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.dto.CampusResponse;
import com.mauricio.labreserve.campus.dto.CreateCampusRequest;
import com.mauricio.labreserve.campus.dto.UpdateCampusRequest;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.campus.repository.CampusRepository;
import com.mauricio.labreserve.shared.exception.BusinessRuleException;
import com.mauricio.labreserve.shared.exception.DuplicateResourceException;
import com.mauricio.labreserve.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CampusService {

    private final CampusRepository campusRepository;
    private final BuildingRepository buildingRepository;

    @Transactional
    public CampusResponse create(CreateCampusRequest request) {
        String name = request.name().trim();
        ensureUniqueName(name, null);
        return toResponse(campusRepository.save(new Campus(name, request.address())));
    }

    public List<CampusResponse> findAll() {
        return campusRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CampusResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public CampusResponse update(Long id, UpdateCampusRequest request) {
        Campus campus = getEntity(id);
        String name = request.name().trim();
        ensureUniqueName(name, id);
        campus.update(name, request.address());
        return toResponse(campus);
    }

    @Transactional
    public void deactivate(Long id) {
        Campus campus = getEntity(id);
        if (buildingRepository.existsByCampusIdAndActiveTrue(id)) {
            throw new BusinessRuleException(
                    "No se puede desactivar una sede que contiene pabellones activos"
            );
        }
        campus.deactivate();
    }

    private Campus getEntity(Long id) {
        return campusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede", id));
    }

    private void ensureUniqueName(String name, Long currentId) {
        boolean duplicate = currentId == null
                ? campusRepository.existsByNameIgnoreCase(name)
                : campusRepository.existsByNameIgnoreCaseAndIdNot(name, currentId);
        if (duplicate) {
            throw new DuplicateResourceException("Ya existe una sede con el nombre indicado");
        }
    }

    private CampusResponse toResponse(Campus campus) {
        return new CampusResponse(
                campus.getId(),
                campus.getName(),
                campus.getAddress(),
                campus.isActive(),
                campus.getCreatedAt(),
                campus.getUpdatedAt()
        );
    }
}
