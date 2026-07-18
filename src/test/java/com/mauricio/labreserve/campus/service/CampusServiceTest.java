package com.mauricio.labreserve.campus.service;

import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.dto.CreateCampusRequest;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.campus.repository.CampusRepository;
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
class CampusServiceTest {

    @Mock
    private CampusRepository campusRepository;

    @Mock
    private BuildingRepository buildingRepository;

    @InjectMocks
    private CampusService campusService;

    @Test
    void shouldCreateCampusWithNormalizedValues() {
        when(campusRepository.existsByNameIgnoreCase("Sede Norte")).thenReturn(false);
        when(campusRepository.save(any(Campus.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = campusService.create(
                new CreateCampusRequest("  Sede Norte  ", "  Lima  ")
        );

        assertThat(response.name()).isEqualTo("Sede Norte");
        assertThat(response.address()).isEqualTo("Lima");
        assertThat(response.active()).isTrue();
    }

    @Test
    void shouldRejectDuplicateCampusName() {
        when(campusRepository.existsByNameIgnoreCase("Sede Norte")).thenReturn(true);

        assertThatThrownBy(() -> campusService.create(
                new CreateCampusRequest("Sede Norte", null)
        )).isInstanceOf(DuplicateResourceException.class);

        verify(campusRepository, never()).save(any());
    }

    @Test
    void shouldNotDeactivateCampusWithActiveBuildings() {
        Campus campus = new Campus("Sede Norte", null);
        when(campusRepository.findById(1L)).thenReturn(Optional.of(campus));
        when(buildingRepository.existsByCampusIdAndActiveTrue(1L)).thenReturn(true);

        assertThatThrownBy(() -> campusService.deactivate(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("pabellones activos");

        assertThat(campus.isActive()).isTrue();
    }
}
