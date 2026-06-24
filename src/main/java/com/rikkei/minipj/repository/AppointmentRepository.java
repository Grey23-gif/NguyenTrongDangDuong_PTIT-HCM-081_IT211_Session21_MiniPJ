package com.rikkei.minipj.repository;

import com.rikkei.minipj.entity.*;

import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.entity.Patient;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorAndAppointmentTimeAndStatusNot(Doctor doctor, LocalDateTime appointmentTime, AppointmentStatus status);

    List<Appointment> findByPatientOrderByAppointmentTimeDesc(Patient patient);

    List<Appointment> findByDoctorAndAppointmentTimeBetweenOrderByAppointmentTimeAsc(
            Doctor doctor,
            LocalDateTime start,
            LocalDateTime end
    );
}
