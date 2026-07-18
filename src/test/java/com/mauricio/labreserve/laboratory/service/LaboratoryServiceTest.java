package com.mauricio.labreserve.laboratory.service;

import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.laboratory.dto.CreateLaboratoryRequest;
import com.mauricio.labreserve.laboratory.entity.Laboratory;
import com.mauricio.labreserve.laboratory.entity.LaboratoryStatus;
import com.mauricio.labreserve.laboratory.repository.LaboratoryRepository;
import com.mauricio.labreserve.shared.exception.BusinessRuleException;
import com.mauricio.labreserve.shared.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LaboratoryServiceTest {

    @Mock
    private LaboratoryRepository laboratoryRepository;

    @Mock
    private BuildingRepository buildingRepository;

    @InjectMocks
    private LaboratoryService laboratoryService;

    @Test
    void shouldCreateLaboratoryAndNormalizeCode() {
        Campus campus = new Campus("Sede Principal", null);
        Building building = new Building(campus, "Pabellon Academico", "PA");
        when(buildingRepository.findById(2L)).thenReturn(Optional.of(building));
        when(laboratoryRepository.existsByCodeIgnoreCase("LAB-301")).thenReturn(false);
        when(laboratoryRepository.save(any(Laboratory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = laboratoryService.create(new CreateLaboratoryRequest(
                2L,
                " lab-301 ",
                "Laboratorio de Desarrollo",
                "Cursos de programacion",
                3,
                30,
                LaboratoryStatus.AVAILABLE
        ));

        assertThat(response.code()).isEqualTo("LAB-301");
        assertThat(response.capacity()).isEqualTo(30);
        assertThat(response.status()).isEqualTo(LaboratoryStatus.AVAILABLE);
        assertThat(response.active()).isTrue();
    }

    @Test
    void shouldRejectDuplicateLaboratoryCode() {
        Campus campus = new Campus("Sede Principal", null);
        Building building = new Building(campus, "Pabellon Academico", "PA");
        when(buildingRepository.findById(2L)).thenReturn(Optional.of(building));
        when(laboratoryRepository.existsByCodeIgnoreCase("LAB-301")).thenReturn(true);

        assertThatThrownBy(() -> laboratoryService.create(new CreateLaboratoryRequest(
                2L,
                "LAB-301",
                "Laboratorio",
                null,
                3,
                30,
                LaboratoryStatus.AVAILABLE
        ))).isInstanceOf(DuplicateResourceException.class);

        verify(laboratoryRepository, never()).save(any());
    }

    @Test
    void shouldRejectInactiveBuilding() {
        Campus campus = new Campus("Sede Principal", null);
        Building building = new Building(campus, "Pabellon Academico", "PA");
        building.deactivate();
        when(buildingRepository.findById(2L)).thenReturn(Optional.of(building));

        assertThatThrownBy(() -> laboratoryService.create(new CreateLaboratoryRequest(
                2L,
                "LAB-301",
                "Laboratorio",
                null,
                3,
                30,
                LaboratoryStatus.AVAILABLE
        ))).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("inactivos");
    }
}
