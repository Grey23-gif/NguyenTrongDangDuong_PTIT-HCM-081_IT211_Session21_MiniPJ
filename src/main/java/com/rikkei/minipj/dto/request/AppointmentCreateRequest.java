package com.rikkei.minipj.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record AppointmentCreateRequest(
        @NotNull(message = "Bác sĩ không được để trống")
        Long doctorId,

        @NotNull(message = "Thời gian khám không được để trống")
        @Future(message = "Thời gian khám phải nằm trong tương lai")
        LocalDateTime appointmentTime,

        @Size(max = 500, message = "Lý do khám tối đa 500 ký tự")
        String reason
) {
}
