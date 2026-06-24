package com.rikkei.minipj.dto.response;

import com.rikkei.minipj.dto.response.UserResponse;
import java.time.Instant;

public record AuthResponse(
        String tokenType,
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        UserResponse user
) {
}
