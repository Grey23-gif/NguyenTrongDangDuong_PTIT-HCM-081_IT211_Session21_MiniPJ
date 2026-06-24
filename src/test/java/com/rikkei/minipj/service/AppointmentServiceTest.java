package com.rikkei.minipj.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.rikkei.minipj.dto.request.AppointmentCreateRequest;
import com.rikkei.minipj.dto.response.AppointmentResponse;
import com.rikkei.minipj.entity.Appointment;
import com.rikkei.minipj.entity.AppointmentStatus;
import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.exception.BadRequestException;
import com.rikkei.minipj.repository.AppointmentRepository;
import com.rikkei.minipj.service.AppointmentService;
import com.rikkei.minipj.service.DoctorService;
import com.rikkei.minipj.service.PatientService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorService doctorService;

    @Mock
    private PatientService patientService;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    void book_shouldCreateAppointment_whenSlotIsAvailable() {
        Patient patient = new Patient();
        patient.setFullName("Bệnh nhân Test");
        Doctor doctor = new Doctor();
        doctor.setFullName("Bác sĩ Test");
        doctor.setSpecialty("Nội tổng quát");
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1);
        AppointmentCreateRequest request = new AppointmentCreateRequest(1L, appointmentTime, "Khám tổng quát");

        when(patientService.getCurrentPatient()).thenReturn(patient);
        when(doctorService.getDoctor(1L)).thenReturn(doctor);
        when(appointmentRepository.existsByDoctorAndAppointmentTimeAndStatusNot(doctor, appointmentTime, AppointmentStatus.CANCELLED))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response = appointmentService.book(request);

        assertThat(response.patientName()).isEqualTo("Bệnh nhân Test");
        assertThat(response.doctorName()).isEqualTo("Bác sĩ Test");
        assertThat(response.status()).isEqualTo(AppointmentStatus.BOOKED);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void book_shouldThrowBadRequest_whenSlotIsDuplicated() {
        Patient patient = new Patient();
        patient.setFullName("Bệnh nhân Test");
        Doctor doctor = new Doctor();
        doctor.setFullName("Bác sĩ Test");
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1);
        AppointmentCreateRequest request = new AppointmentCreateRequest(1L, appointmentTime, null);

        when(patientService.getCurrentPatient()).thenReturn(patient);
        when(doctorService.getDoctor(1L)).thenReturn(doctor);
        when(appointmentRepository.existsByDoctorAndAppointmentTimeAndStatusNot(doctor, appointmentTime, AppointmentStatus.CANCELLED))
                .thenReturn(true);

        assertThatThrownBy(() -> appointmentService.book(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Khung giờ này đã có bệnh nhân đặt lịch");
    }
}
