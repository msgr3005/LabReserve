package com.mauricio.labreserve.building.repository;

import com.mauricio.labreserve.building.entity.Building;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    boolean existsByCampusIdAndCodeIgnoreCase(Long campusId, String code);

    boolean existsByCampusIdAndCodeIgnoreCaseAndIdNot(Long campusId, String code, Long id);

    boolean existsByCampusIdAndActiveTrue(Long campusId);

    List<Building> findAllByCampusIdOrderByCodeAsc(Long campusId);
}
