package com.mauricio.labreserve.campus.dto;

import java.time.LocalDateTime;

public record CampusResponse(
        Long id,
        String name,
        String address,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
