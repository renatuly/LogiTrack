package com.example.processmanager.service;

import com.example.processmanager.model.BusinessProcess;
import com.example.processmanager.repository.ProcessRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProcessService {

    private final ProcessRepository processRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProcessService(ProcessRepository processRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.processRepository = processRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public BusinessProcess createProcess(BusinessProcess process) {
        process.setStatus("PENDING");
        BusinessProcess savedProcess = processRepository.save(process);
        kafkaTemplate.send("process-events", savedProcess);
        return savedProcess;
    }

    public List<BusinessProcess> getAllProcesses(String status) {
        if (status == null || status.isBlank()) {
            return processRepository.findAll();
        }
        return processRepository.findByStatus(status);
    }

    public BusinessProcess getProcessById(UUID id) {
        Optional<BusinessProcess> process = processRepository.findById(id);
        return process.orElse(null);
    }
}
