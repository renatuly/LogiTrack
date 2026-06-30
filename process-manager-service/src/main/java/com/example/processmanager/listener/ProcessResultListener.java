package com.example.processmanager.listener;

import com.example.processmanager.model.BusinessProcess;
import com.example.processmanager.repository.ProcessRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class ProcessResultListener {

    private static final Logger log = LoggerFactory.getLogger(ProcessResultListener.class);

    private final ProcessRepository processRepository;

    public ProcessResultListener(ProcessRepository processRepository) {
        this.processRepository = processRepository;
    }

    @KafkaListener(topics = "process-results", groupId = "logitrack-process-manager-group")
    public void handleProcessResult(Map<String, Object> payload) {
        UUID id = UUID.fromString(payload.get("id").toString());
        String status = payload.get("status").toString();
        Optional<BusinessProcess> optionalProcess = processRepository.findById(id);

        if (optionalProcess.isPresent()) {
            BusinessProcess process = optionalProcess.get();
            process.setStatus(status);
            if (payload.containsKey("errorMessage")) {
                log.info("[PROCESS-MANAGER] Process {} marked as FAILED: {}", id, payload.get("errorMessage"));
            }
            processRepository.save(process);
        } else {
            log.warn("[PROCESS-MANAGER] Received process result for unknown process id: {}", id);
        }
    }
}
