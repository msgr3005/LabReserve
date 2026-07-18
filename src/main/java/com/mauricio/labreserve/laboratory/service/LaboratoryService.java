package com.mauricio.labreserve.laboratory.service;

import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.laboratory.dto.CreateLaboratoryRequest;
import com.mauricio.labreserve.laboratory.dto.LaboratoryResponse;
import com.mauricio.labreserve.laboratory.dto.UpdateLaboratoryRequest;
import com.mauricio.labreserve.laboratory.entity.Laboratory;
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
public class LaboratoryService {

    private final LaboratoryRepository laboratoryRepository;
    private final BuildingRepository buildingRepository;

    @Transactional
    public LaboratoryResponse create(CreateLaboratoryRequest request) {
        Building building = getActiveBuilding(request.buildingId());
        String code = normalizeCode(request.code());
        ensureUniqueCode(code, null);
        Laboratory laboratory = new Laboratory(
                building,
                code,
                request.name(),
                request.description(),
                request.floorNumber(),
                request.capacity(),
                request.status()
        );
        return toResponse(laboratoryRepository.save(laboratory));
    }

    public List<LaboratoryResponse> findAll(Long buildingId) {
        List<Laboratory> laboratories = buildingId == null
                ? laboratoryRepository.findAll(Sort.by(Sort.Direction.ASC, "code"))
                : laboratoryRepository.findAllByBuildingIdOrderByCodeAsc(buildingId);
        return laboratories.stream().map(this::toResponse).toList();
    }

    public LaboratoryResponse findById(Long id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public LaboratoryResponse update(Long id, UpdateLaboratoryRequest request) {
        Laboratory laboratory = getEntity(id);
        Building building = getActiveBuilding(request.buildingId());
        String code = normalizeCode(request.code());
        ensureUniqueCode(code, id);
        laboratory.update(
                building,
                code,
                request.name(),
                request.description(),
                request.floorNumber(),
                request.capacity(),
                request.status()
        );
        return toResponse(laboratory);
    }

    @Transactional
    public void deactivate(Long id) {
        getEntity(id).deactivate();
    }

    private Laboratory getEntity(Long id) {
        return laboratoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratorio", id));
    }

    private Building getActiveBuilding(Long id) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pabellon", id));
        if (!building.isActive() || !building.getCampus().isActive()) {
            throw new BusinessRuleException(
                    "No se puede utilizar un pabellon o una sede inactivos"
            );
        }
        return building;
    }

    private void ensureUniqueCode(String code, Long currentId) {
        boolean duplicate = currentId == null
                ? laboratoryRepository.existsByCodeIgnoreCase(code)
                : laboratoryRepository.existsByCodeIgnoreCaseAndIdNot(code, currentId);
        if (duplicate) {
            throw new DuplicateResourceException(
                    "Ya existe un laboratorio con el codigo indicado"
            );
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private LaboratoryResponse toResponse(Laboratory laboratory) {
        return new LaboratoryResponse(
                laboratory.getId(),
                laboratory.getBuilding().getId(),
                laboratory.getBuilding().getCode(),
                laboratory.getBuilding().getCampus().getId(),
                laboratory.getCode(),
                laboratory.getName(),
                laboratory.getDescription(),
                laboratory.getFloorNumber(),
                laboratory.getCapacity(),
                laboratory.getStatus(),
                laboratory.isActive(),
                laboratory.getCreatedAt(),
                laboratory.getUpdatedAt()
        );
    }
}
