package com.campus.CampusTechHub.repository;


import com.campus.CampusTechHub.entity.WorkshopResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface WorkshopResourceRepository extends JpaRepository<WorkshopResource, Long> {

    // Spring Data interpreta WorkshopId como el identificador de la relación workshop.
    List<WorkshopResource> findByWorkshopId(Long workshopId);
}
