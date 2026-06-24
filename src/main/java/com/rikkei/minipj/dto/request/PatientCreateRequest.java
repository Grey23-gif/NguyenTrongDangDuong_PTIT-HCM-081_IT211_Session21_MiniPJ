package com.rikkei.minipj.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatientCreateRequest(
        Long userId,

        @NotBlank(message = "Họ tên bệnh nhân không được để trống")
        @Size(max = 120, message = "Họ tên tối đa 120 ký tự")
        String fullName,

        LocalDate dateOfBirth,

        @Size(max = 20, message = "Giới tính tối đa 20 ký tự")
        String gender,

        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phone,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 120, message = "Email tối đa 120 ký tự")
        String email,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @Size(max = 1000, message = "Tiền sử bệnh tối đa 1000 ký tự")
        String medicalHistory,

        Boolean active
) {
}
