package com.mauricio.labreserve.building.dto;

import java.time.LocalDateTime;

public record BuildingResponse(
        Long id,
        Long campusId,
        String campusName,
        String name,
        String code,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
