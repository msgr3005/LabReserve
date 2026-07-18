package com.mauricio.labreserve.laboratory.entity;

import com.mauricio.labreserve.building.entity.Building;
import com.mauricio.labreserve.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Getter
@Entity
@Table(name = "laboratories")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Laboratory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LaboratoryStatus status;

    @Column(nullable = false)
    private boolean active;

    public Laboratory(
            Building building,
            String code,
            String name,
            String description,
            Integer floorNumber,
            int capacity,
            LaboratoryStatus status
    ) {
        update(building, code, name, description, floorNumber, capacity, status);
    }

    public void update(
            Building building,
            String code,
            String name,
            String description,
            Integer floorNumber,
            int capacity,
            LaboratoryStatus status
    ) {
        this.building = building;
        this.code = code.trim().toUpperCase(Locale.ROOT);
        this.name = name.trim();
        this.description = description == null || description.isBlank()
                ? null
                : description.trim();
        this.floorNumber = floorNumber;
        this.capacity = capacity;
        this.status = status;
        this.active = status != LaboratoryStatus.INACTIVE;
    }

    public void deactivate() {
        active = false;
        status = LaboratoryStatus.INACTIVE;
    }
}
