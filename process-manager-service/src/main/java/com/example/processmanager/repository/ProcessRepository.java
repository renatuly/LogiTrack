package com.example.processmanager.repository;

import com.example.processmanager.model.BusinessProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProcessRepository extends JpaRepository<BusinessProcess, UUID> {
    List<BusinessProcess> findByStatus(String status);
}
