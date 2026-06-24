package com.rikkei.minipj.repository;

import com.rikkei.minipj.entity.*;

import com.rikkei.minipj.entity.Doctor;
import com.rikkei.minipj.entity.Patient;
import com.rikkei.minipj.entity.Appointment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    boolean existsByAppointment(Appointment appointment);

    List<Prescription> findByPatientOrderByCreatedAtDesc(Patient patient);

    List<Prescription> findByDoctorOrderByCreatedAtDesc(Doctor doctor);
}
