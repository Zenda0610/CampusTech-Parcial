package com.campus.CampusTechHub.dto;

import java.time.Instant;

public record EnrollmentResponse(
        Long id,
        Long workshopId,
        String workshopTitle,
        Instant enrolledAt,
        Boolean attended
) {
}
