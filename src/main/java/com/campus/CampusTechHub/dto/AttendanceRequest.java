package com.campus.CampusTechHub.dto;

import jakarta.validation.constraints.NotNull;

public record AttendanceRequest {
    @NotNull Boolean attended
}
