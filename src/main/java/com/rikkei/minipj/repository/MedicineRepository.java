package com.rikkei.minipj.repository;

import com.rikkei.minipj.entity.*;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    boolean existsByNameIgnoreCase(String name);

    List<Medicine> findByNameContainingIgnoreCase(String keyword);
}
