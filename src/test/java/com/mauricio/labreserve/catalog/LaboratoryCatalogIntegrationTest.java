package com.mauricio.labreserve.catalog;

import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.building.repository.BuildingRepository;
import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.campus.repository.CampusRepository;
import com.mauricio.labreserve.laboratory.entity.Laboratory;
import com.mauricio.labreserve.laboratory.repository.LaboratoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LaboratoryCatalogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CampusRepository campusRepository;

    @Autowired
    private BuildingRepository buildingRepository;

    @Autowired
    private LaboratoryRepository laboratoryRepository;

    @Test
    void shouldManageCompleteLaboratoryCatalogFlow() throws Exception {
        mockMvc.perform(post("/api/v1/campuses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Sede Principal",
                                  "address": "Lima"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Sede Principal"))
                .andExpect(jsonPath("$.active").value(true));

        Campus campus = campusRepository.findAll().getFirst();

        mockMvc.perform(post("/api/v1/buildings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "campusId": %d,
                                  "name": "Pabellon Academico",
                                  "code": "pa"
                                }
                                """.formatted(campus.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("PA"))
                .andExpect(jsonPath("$.campusId").value(campus.getId()));

        Building building = buildingRepository.findAll().getFirst();

        String laboratoryJson = """
                {
                  "buildingId": %d,
                  "code": "lab-301",
                  "name": "Laboratorio de Desarrollo",
                  "description": "Cursos de programacion",
                  "floorNumber": 3,
                  "capacity": 30,
                  "status": "AVAILABLE"
                }
                """.formatted(building.getId());

        mockMvc.perform(post("/api/v1/laboratories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(laboratoryJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("LAB-301"))
                .andExpect(jsonPath("$.capacity").value(30))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        Laboratory laboratory = laboratoryRepository.findAll().getFirst();

        mockMvc.perform(get("/api/v1/laboratories/{id}", laboratory.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buildingCode").value("PA"))
                .andExpect(jsonPath("$.campusId").value(campus.getId()));

        mockMvc.perform(put("/api/v1/laboratories/{id}", laboratory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "buildingId": %d,
                                  "code": "LAB-301",
                                  "name": "Laboratorio de Software",
                                  "description": "Laboratorio actualizado",
                                  "floorNumber": 3,
                                  "capacity": 32,
                                  "status": "MAINTENANCE"
                                }
                                """.formatted(building.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laboratorio de Software"))
                .andExpect(jsonPath("$.capacity").value(32))
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        mockMvc.perform(post("/api/v1/laboratories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(laboratoryJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));

        mockMvc.perform(post("/api/v1/laboratories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "buildingId": %d,
                                  "code": "LAB-302",
                                  "name": "Laboratorio invalido",
                                  "capacity": 0,
                                  "status": "AVAILABLE"
                                }
                                """.formatted(building.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.capacity").exists());

        mockMvc.perform(delete("/api/v1/buildings/{id}", building.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"));

        assertThat(laboratoryRepository.count()).isEqualTo(1);

        mockMvc.perform(delete("/api/v1/laboratories/{id}", laboratory.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/buildings/{id}", building.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/campuses/{id}", campus.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/laboratories/{id}", laboratory.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }
}
