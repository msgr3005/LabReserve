package com.mauricio.labreserve.campus.entity;

import com.mauricio.labreserve.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "campuses")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Campus extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 200)
    private String address;

    @Column(nullable = false)
    private boolean active;

    public Campus(String name, String address) {
        update(name, address);
        active = true;
    }

    public void update(String name, String address) {
        this.name = name.trim();
        this.address = address == null || address.isBlank() ? null : address.trim();
    }

    public void deactivate() {
        active = false;
    }
}
