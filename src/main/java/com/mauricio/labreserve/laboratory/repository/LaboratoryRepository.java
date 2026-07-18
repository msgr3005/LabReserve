package com.mauricio.labreserve.laboratory.repository;

import com.mauricio.labreserve.laboratory.entity.Laboratory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LaboratoryRepository extends JpaRepository<Laboratory, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    boolean existsByBuildingIdAndActiveTrue(Long buildingId);

    List<Laboratory> findAllByBuildingIdOrderByCodeAsc(Long buildingId);
}
