package com.campus.CampusTechHub.controller;

import com.campus.CampusTechHub.dto.ResourceRequest;
import com.campus.CampusTechHub.dto.ResourceResponse;
import com.campus.CampusTechHub.service.WorkshopResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshops/{workshopId}/resources")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopResourceController {

    private final WorkshopResourceService resourceService;

    public WorkshopResourceController(WorkshopResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    @Operation(summary = "Agregar material de apoyo a un taller")
    public ResponseEntity<ResourceResponse> addResource(
            @PathVariable("workshopId") Long workshopId,
            @Valid @RequestBody ResourceRequest request
    ) {
        // Spring valida el JSON antes de llamar al servicio.
        ResourceResponse resource = resourceService.addResource(workshopId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }

    @GetMapping
    @Operation(summary = "Listar materiales de un taller")
    public ResponseEntity<List<ResourceResponse>> getResources(
            @PathVariable("workshopId") Long workshopId
    ) {
        return ResponseEntity.ok(resourceService.getResourcesByWorkshop(workshopId));
    }
}
