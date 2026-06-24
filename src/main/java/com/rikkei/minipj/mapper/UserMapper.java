package com.rikkei.minipj.mapper;

import com.rikkei.minipj.dto.response.UserResponse;
import com.rikkei.minipj.entity.UserAccount;

public final class UserMapper {
    private UserMapper() {
    }

    public static UserResponse toResponse(UserAccount user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
