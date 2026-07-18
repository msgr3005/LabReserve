package com.mauricio.labreserve.laboratory.dto;

import com.mauricio.labreserve.laboratory.entity.LaboratoryStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateLaboratoryRequest(
        @NotNull(message = "El pabellon es obligatorio")
        Long buildingId,

        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 30, message = "El codigo no puede superar los 30 caracteres")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String name,

        @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
        String description,

        Integer floorNumber,

        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser mayor que cero")
        Integer capacity,

        @NotNull(message = "El estado es obligatorio")
        LaboratoryStatus status
) {
}
