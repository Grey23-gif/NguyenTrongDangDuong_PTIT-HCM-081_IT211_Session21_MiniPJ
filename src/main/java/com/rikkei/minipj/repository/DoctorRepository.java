package com.rikkei.minipj.repository;

import com.rikkei.minipj.entity.*;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUserUsername(String username);
}
