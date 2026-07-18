package com.mauricio.labreserve.building.entity;

import com.mauricio.labreserve.campus.entity.Campus;
import com.mauricio.labreserve.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "buildings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Building extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campus_id", nullable = false)
    private Campus campus;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false)
    private boolean active;

    public Building(Campus campus, String name, String code) {
        update(campus, name, code);
        active = true;
    }

    public void update(Campus campus, String name, String code) {
        this.campus = campus;
        this.name = name.trim();
        this.code = code.trim().toUpperCase(Locale.ROOT);
    }

    public void deactivate() {
        active = false;
    }
}
