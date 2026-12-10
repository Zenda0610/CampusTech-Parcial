package com.campus.CampusTechHub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que valida el controlador antes de crear el recurso.
public record ResourceRequest(
        @NotBlank (message = "El título es obligatorio")
        @Size(max = 100)
        String title,
        @NotBlank (message = "La URL es obligatoria")
        @Size(max = 255)
        String resourceUrl


) {
}
