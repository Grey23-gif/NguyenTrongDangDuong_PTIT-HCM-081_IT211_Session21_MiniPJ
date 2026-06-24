package com.rikkei.minipj.dto.response;

import com.rikkei.minipj.entity.Role;
import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        Role role,
        boolean enabled,
        Instant createdAt
) {
}
