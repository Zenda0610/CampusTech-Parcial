package com.campus.CampusTechHub.repository;

import com.campus.CampusTechHub.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {

    // para encontrar la inscripcion del usuario autenticado y cancelarlo
    Optional<Enrollment> findByUser_IdAndWorkshop_Id(Long userId, Long workshopId);

    // para comprobar si el usuario ya esta inscrito
    boolean existsByUser_IdAndWorkshop_Id(Long userId, Long workshopId);

    // para que cuente cuantos cupos estan ocupados y calcular cuantos quedan libres
    long countByWorkshop_Id(Long workshopId);

    // para mostar mis inscripciones y para que el admin pueda consultar el listado de asistentes
    List<Enrollment> findAllByUser_Id(Long userId);
    List<Enrollment> findAllByWorkshop_Id( Long workshopId);

}
