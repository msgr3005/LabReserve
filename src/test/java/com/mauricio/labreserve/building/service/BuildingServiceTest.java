package com.mauricio.labreserve.building.service;

import com.mauricio.labreserve.building.dto.CreateBuildingRequest;
import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.campus.repository.CampusRepository;
import com.mauricio.labreserve.laboratory.repository.LaboratoryRepository;
import com.mauricio.labreserve.shared.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BuildingServiceTest {

    @Mock
    private BuildingRepository buildingRepository;

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private LaboratoryRepository laboratoryRepository;

    @InjectMocks
    private BuildingService buildingService;

    @Test
    void shouldCreateBuildingAndNormalizeCode() {
        Campus campus = new Campus("Sede Principal", null);
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(buildingRepository.existsByCampusIdAndCodeIgnoreCase(1L, "PA"))
                .thenReturn(false);
        when(buildingRepository.save(any(Building.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = buildingService.create(
                new CreateBuildingRequest(1L, "Pabellon Academico", " pa ")
        );

        assertThat(response.code()).isEqualTo("PA");
        assertThat(response.name()).isEqualTo("Pabellon Academico");
        assertThat(response.active()).isTrue();
    }

    @Test
    void shouldRejectInactiveCampus() {
        Campus campus = new Campus("Sede Principal", null);
        campus.deactivate();
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));

        assertThatThrownBy(() -> buildingService.create(
                new CreateBuildingRequest(1L, "Pabellon Academico", "PA")
        )).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("sede inactiva");
    }

    @Test
    void shouldNotDeactivateBuildingWithActiveLaboratories() {
        Campus campus = new Campus("Sede Principal", null);
        Building building = new Building(campus, "Pabellon Academico", "PA");
        when(buildingRepository.findById(2L)).thenReturn(Optional.of(building));
        when(laboratoryRepository.existsByBuildingIdAndActiveTrue(2L)).thenReturn(true);

        assertThatThrownBy(() -> buildingService.deactivate(2L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("laboratorios activos");

        assertThat(building.isActive()).isTrue();
    }
}
