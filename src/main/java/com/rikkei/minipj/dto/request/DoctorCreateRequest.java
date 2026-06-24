package com.rikkei.minipj.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoctorCreateRequest(
        Long userId,

        @NotBlank(message = "Họ tên bác sĩ không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        @NotBlank(message = "Chuyên khoa không được để trống")
        @Size(max = 120, message = "Chuyên khoa tối đa 120 ký tự")
        String specialty,

        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phone,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 120, message = "Email tối đa 120 ký tự")
        String email,

        Boolean active
) {
}
