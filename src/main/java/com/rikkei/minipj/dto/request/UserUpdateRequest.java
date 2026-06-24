package com.rikkei.minipj.dto.request;

import com.rikkei.minipj.entity.Role;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự")
        String password,

        Role role,
        Boolean enabled
) {
}
