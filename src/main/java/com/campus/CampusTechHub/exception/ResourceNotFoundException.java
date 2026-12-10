package com.campus.CampusTechHub.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(Long id) {
        super("No se encontró el taller con ID " + id);
    }
}
