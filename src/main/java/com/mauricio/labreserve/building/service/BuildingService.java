package com.mauricio.labreserve.building.service;

import com.mauricio.labreserve.building.dto.BuildingResponse;
import com.mauricio.labreserve.building.dto.CreateBuildingRequest;
import com.mauricio.labreserve.building.dto.UpdateBuildingRequest;
import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.campus.repository.CampusRepository;
import com.mauricio.labreserve.laboratory.repository.LaboratoryRepository;
import com.mauricio.labreserve.shared.exception.BusinessRuleException;
import com.mauricio.labreserve.shared.exception.DuplicateResourceException;
import com.mauricio.labreserve.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BuildingService {

    private final BuildingRepository buildingRepository;
    private final CampusRepository campusRepository;
    private final LaboratoryRepository laboratoryRepository;

    @Transactional
    public BuildingResponse create(CreateBuildingRequest request) {
        Campus campus = getActiveCampus(request.campusId());
        String code = normalizeCode(request.code());
        ensureUniqueCode(request.campusId(), code, null);
        return toResponse(buildingRepository.save(new Building(campus, request.name(), code)));
    }

    public List<BuildingResponse> findAll(Long campusId) {
        List<Building> buildings = campusId == null
                ? buildingRepository.findAll(Sort.by(Sort.Direction.ASC, "code"))
                : buildingRepository.findAllByCampusIdOrderByCodeAsc(campusId);
        return buildings.stream().map(this::toResponse).toList();
    }

    public BuildingResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public BuildingResponse update(Long id, UpdateBuildingRequest request) {
        Building building = getEntity(id);
        Campus campus = getActiveCampus(request.campusId());
        String code = normalizeCode(request.code());
        ensureUniqueCode(request.campusId(), code, id);
        building.update(campus, request.name(), code);
        return toResponse(building);
    }

    @Transactional
    public void deactivate(Long id) {
        Building building = getEntity(id);
        if (laboratoryRepository.existsByBuildingIdAndActiveTrue(id)) {
            throw new BusinessRuleException(
                    "No se puede desactivar un pabellon que contiene laboratorios activos"
            );
        }
        building.deactivate();
    }

    private Building getEntity(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pabellon", id));
    }

    private Campus getActiveCampus(Long id) {
        Campus campus = campusRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sede", id));
        if (!campus.isActive()) {
            throw new BusinessRuleException("No se puede utilizar una sede inactiva");
        }
        return campus;
    }

    private void ensureUniqueCode(Long campusId, String code, Long currentId) {
        boolean duplicate = currentId == null
                ? buildingRepository.existsByCampusIdAndCodeIgnoreCase(campusId, code)
                : buildingRepository.existsByCampusIdAndCodeIgnoreCaseAndIdNot(
                        campusId, code, currentId
                );
        if (duplicate) {
            throw new DuplicateResourceException(
                    "Ya existe un pabellon con el codigo indicado en la sede"
            );
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private BuildingResponse toResponse(Building building) {
        return new BuildingResponse(
                building.getId(),
                building.getCampus().getId(),
                building.getCampus().getName(),
                building.getName(),
                building.getCode(),
                building.isActive(),
                building.getCreatedAt(),
                building.getUpdatedAt()
        );
    }
}
