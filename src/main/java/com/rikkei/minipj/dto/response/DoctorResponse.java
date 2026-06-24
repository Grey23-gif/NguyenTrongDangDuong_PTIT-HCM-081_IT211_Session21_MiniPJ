package com.rikkei.minipj.dto.response;

import java.time.Instant;

public record DoctorResponse(
        Long id,
        Long userId,
        String username,
        String fullName,
        String specialty,
        String phone,
        String email,
        boolean active,
        Instant createdAt
) {
}
