package com.mauricio.labreserve.laboratory.dto;

import com.mauricio.labreserve.laboratory.entity.LaboratoryStatus;

import java.time.LocalDateTime;

public record LaboratoryResponse(
        Long id,
        Long buildingId,
        String buildingCode,
        Long campusId,
        String code,
        String name,
        String description,
        Integer floorNumber,
        int capacity,
        LaboratoryStatus status,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
