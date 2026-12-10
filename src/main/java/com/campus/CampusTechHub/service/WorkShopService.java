package com.campus.CampusTechHub.service;

import com.campus.CampusTechHub.dto.WorkShopRequest;
import com.campus.CampusTechHub.dto.WorkShopResponse;
import com.campus.CampusTechHub.entity.Enrollment;
import com.campus.CampusTechHub.entity.WorkShop;
import com.campus.CampusTechHub.entity.WorkShopStatus;
import com.campus.CampusTechHub.repository.EnrollmentRepository;
import com.campus.CampusTechHub.repository.WorkShopRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Validated
@Transactional(readOnly = true)
public class WorkShopService {

    private final WorkShopRepository workShopRepository;
    private final EnrollmentRepository enrollmentRepository;


    public WorkShopService(WorkShopRepository workShopRepository, EnrollmentRepository enrollmentRepository) {
        this.workShopRepository = workShopRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<WorkShopResponse> findAll(WorkShopStatus status, String category){
        List<WorkShop> workShops;

        if (status != null && category != null && !category.isBlank()){
            workShops = workShopRepository.findByStatusAndCategoryIgnoreCase(status,category);
        } else if (status != null) {
            workShops = workShopRepository.findByStatus(status);

        } else if (category != null && !category.isBlank()) {
            workShops = workShopRepository.findByCategoryIgnoreCase(category);

        }else {
            workShops = workShopRepository.findAll();
        }

        return workShops.stream().map(this::toResponse).toList();

    }

    public WorkShopResponse getById(Long id){
        WorkShop workShop = workShopRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No se Encontro el Taller Con ese Id "+ id));

        return toResponse(workShop);
    }

    public WorkShopResponse updateAttendance(Enrollment enrollment, Long id){
        Enrollment enrollment1 = enrollmentRepository.findAllByUser_Id(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No se encontro al usuario con id "+ id));

        

        enrollment1.changeAttendance(true);
        return toResponse(enrollment1);
    }



    @Transactional
    public WorkShopResponse create(WorkShopRequest request){
        requireFutureDate(request.scheduledAt());

        WorkShop workShop = new WorkShop(
                request.title(),
                request.description(),
                request.mentorName(),
                request.category(),
                request.scheduledAt(),
                request.maxCapacity()
        );

        return toResponse(workShopRepository.save(workShop),0L);
    }

    @Transactional
    public WorkShopResponse update(Long id, WorkShopRequest request){
        WorkShop workShop = workShopRepository.findByIdForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No se Encontro el Taller Con ese Id "+ id));

        if (!workShop.getScheduledAt().equals(request.scheduledAt())){
            requireFutureDate(request.scheduledAt());
        }

        long occupiedSpots = enrollmentRepository.countByWorkshop_Id(id);

        if (request.maxCapacity() < occupiedSpots){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La capacidad no puede ser menor que el numero de inscritos");
        }

        workShop.updateDetails(
                request.title(),
                request.description(),
                request.mentorName(),
                request.category(),
                request.scheduledAt(),
                request.maxCapacity()
        );

        return toResponse(workShop, occupiedSpots);
    }

    @Transactional
    public WorkShopResponse updateStatus (Long id, WorkShopStatus status){
        WorkShop workShop = workShopRepository.findByIdForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "No se Encontro el Taller Con ese Id "+ id));

        workShop.changeStatus(status);

        return toResponse(workShop);

    }

    private void requireFutureDate(Instant scheduleAt){
        if (!scheduleAt.isAfter(Instant.now())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha y hora del taller deben ser futuras");
        }
    }

    private WorkShopResponse toResponse(WorkShop workShop){
        long occupiedSpots = enrollmentRepository.countByWorkshop_Id(workShop.getId());
        return toResponse(workShop, occupiedSpots);
    }

    private WorkShopResponse toResponse (Boolean attendance){
        return new WorkShopResponse(
                enroll

        );
    }

    private WorkShopResponse toResponse(WorkShop workShop, Long occupiedSpots){
        return new WorkShopResponse(
                workShop.getId(),
                workShop.getTitle(),
                workShop.getDescription(),
                workShop.getMentorName(),
                workShop.getCategory(),
                workShop.getScheduledAt(),
                workShop.getMaxCapacity(),
                workShop.getMaxCapacity() - occupiedSpots,
                workShop.getStatus()
        );
    }




}
