package com.rikkei.minipj.dto.response;

import com.rikkei.minipj.entity.AppointmentStatus;
import java.time.Instant;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientName,
        Long doctorId,
        String doctorName,
        String doctorSpecialty,
        LocalDateTime appointmentTime,
        AppointmentStatus status,
        String reason,
        Instant createdAt
) {
}
