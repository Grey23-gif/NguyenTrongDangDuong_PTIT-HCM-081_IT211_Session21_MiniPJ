package com.rikkei.minipj.dto.response;

import java.time.Instant;
import java.time.LocalDate;

public record PatientResponse(
        Long id,
        Long userId,
        String username,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String phone,
        String email,
        String address,
        String medicalHistory,
        boolean active,
        Instant createdAt
) {
}
