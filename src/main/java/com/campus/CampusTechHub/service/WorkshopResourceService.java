package com.campus.CampusTechHub.service;

import com.campus.CampusTechHub.dto.ResourceRequest;
import com.campus.CampusTechHub.dto.ResourceResponse;
import com.campus.CampusTechHub.entity.WorkShop;
import com.campus.CampusTechHub.entity.WorkShopStatus;
import com.campus.CampusTechHub.entity.WorkshopResource;
import com.campus.CampusTechHub.exception.BusinessRuleException;
import com.campus.CampusTechHub.exception.ResourceNotFoundException;
import com.campus.CampusTechHub.repository.WorkShopRepository;
import com.campus.CampusTechHub.repository.WorkshopResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class WorkshopResourceService {

    private final WorkshopResourceRepository workshopResourceRepository;
    private final WorkShopRepository workShopRepository;

    public WorkshopResourceService(
            WorkshopResourceRepository workshopResourceRepository,
            WorkShopRepository workShopRepository
    ) {
        this.workshopResourceRepository = workshopResourceRepository;
        this.workShopRepository = workShopRepository;
    }

    // La escritura y la comprobación del estado forman una sola transacción.
    @Transactional
    public ResourceResponse addResource(Long workshopId, ResourceRequest request) {
        // Usamos el mismo bloqueo que el cambio de estado para evitar operaciones simultáneas sobre el taller.
        WorkShop workshop = workShopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException(workshopId));

        if (workshop.getStatus() == WorkShopStatus.CANCELADO) {
            throw new BusinessRuleException(workshop.getStatus());
        }

        WorkshopResource resource = new WorkshopResource(request.title(), request.resourceUrl(), workshop);
        return toResponse(workshopResourceRepository.save(resource));
    }

    public List<ResourceResponse> getResourcesByWorkshop(Long workshopId) {
        // Un taller existente sin recursos devuelve una lista vacía. Un taller inexistente genera un 404.
        if (!workShopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException(workshopId);
        }

        return workshopResourceRepository.findByWorkshopId(workshopId).stream()
                .map(this::toResponse)
                .toList();
    }

    // El DTO devuelve el identificador del taller sin serializar toda la entidad.
    private ResourceResponse toResponse(WorkshopResource resource) {
        return new ResourceResponse(
                resource.getId(), resource.getTitle(), resource.getResourceUrl(), resource.getWorkshop().getId()
        );
    }
}
