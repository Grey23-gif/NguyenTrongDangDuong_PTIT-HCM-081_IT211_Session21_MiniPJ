package com.rikkei.minipj.dto.request;

import com.rikkei.minipj.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank(message = "Tên đăng nhập không được để trống")
        @Size(max = 60, message = "Tên đăng nhập tối đa 60 ký tự")
        String username,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự")
        String password,

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotNull(message = "Vai trò không được để trống")
        Role role,

        Boolean enabled
) {
}
