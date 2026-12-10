package com.campus.CampusTechHub.service;

import com.campus.CampusTechHub.dto.EnrollmentResponse;
import com.campus.CampusTechHub.dto.UserResponse;
import com.campus.CampusTechHub.entity.Enrollment;
import com.campus.CampusTechHub.entity.User;
import com.campus.CampusTechHub.entity.WorkShop;
import com.campus.CampusTechHub.entity.WorkShopStatus;
import com.campus.CampusTechHub.exception.WorkShopNotFoundException;
import com.campus.CampusTechHub.repository.EnrollmentRepository;
import com.campus.CampusTechHub.repository.UserRepository;
import com.campus.CampusTechHub.repository.WorkShopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final WorkShopRepository workShopRepository;
    private final UserRepository userRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            WorkShopRepository workShopRepository,
            UserRepository userRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.workShopRepository = workShopRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public EnrollmentResponse enroll(Long workshopId, String email) {
        User user = findAuthenticatedUser(email);
        WorkShop workshop = findWorkshopForUpdate(workshopId);

        if (workshop.getStatus() != WorkShopStatus.PROGRAMADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo puedes inscribirte en un taller programado"
            );
        }

        if (enrollmentRepository.existsByUser_IdAndWorkshop_Id(user.getId(), workshopId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya estás inscrito en este taller"
            );
        }

        long occupiedSpots = enrollmentRepository.countByWorkshop_Id(workshopId);


        if (occupiedSpots >= workshop.getMaxCapacity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El taller no tiene cupos disponibles"
            );
        }

        Enrollment enrollment = new Enrollment(null, user, workshop, Instant.now());
        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional
    public void cancel(Long workshopId, String email) {
        User user = findAuthenticatedUser(email);
        WorkShop workshop = findWorkshopForUpdate(workshopId);

        if (workshop.getStatus() != WorkShopStatus.PROGRAMADO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo puedes cancelar tu inscripción en un taller programado"
            );
        }

        Enrollment enrollment = enrollmentRepository
                .findByUser_IdAndWorkshop_Id(user.getId(), workshopId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No tienes una inscripción en este taller"
                ));

        enrollmentRepository.delete(enrollment);
    }

    public List<EnrollmentResponse> findMyEnrollments(String email) {
        User user = findAuthenticatedUser(email);

        return enrollmentRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<UserResponse> findAttendees(Long workshopId) {
        if (!workShopRepository.existsById(workshopId)) {
            throw new WorkShopNotFoundException(workshopId);
        }

        return enrollmentRepository.findAllByWorkshop_Id(workshopId)
                .stream()
                .map(Enrollment::getUser)
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole()
                ))
                .toList();
    }

    private User findAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "La cuenta autenticada no está disponible"
                ));
    }

    private WorkShop findWorkshopForUpdate(Long workshopId) {
        return workShopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new WorkShopNotFoundException(workshopId));
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        WorkShop workshop = enrollment.getWorkshop();

        return new EnrollmentResponse(
                enrollment.getId(),
                workshop.getId(),
                workshop.getTitle(),
                enrollment.getEnrolledAt()
        );
    }
}