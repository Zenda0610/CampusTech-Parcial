package com.campus.CampusTechHub.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkshopResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String resourceUrl;


    // Cada recurso pertenece a un taller mediante la columna workshop_id.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workshop_id", nullable = false)
    private WorkShop workshop;


    public WorkshopResource(String title, String resourceUrl, WorkShop workshop) {
        this.title = title;
        this.resourceUrl = resourceUrl;
        this.workshop = workshop;
    }
}
