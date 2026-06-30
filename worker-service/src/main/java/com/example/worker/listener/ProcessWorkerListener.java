package com.example.worker.listener;

import com.example.worker.payload.ProcessEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ProcessWorkerListener {

    private static final Logger log = LoggerFactory.getLogger(ProcessWorkerListener.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ProcessWorkerListener(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "process-events", groupId = "logitrack-worker-group")
    public void handleProcessEvent(ProcessEventPayload payload) {
        log.info("[WORKER] Received process event for ID: {} [Type: {}]", payload.getId(), payload.getProcessType());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Worker interrupted while processing event {}", payload.getId());
        }

        if (payload.getProcessType() != null && payload.getProcessType().equalsIgnoreCase("FAIL_TEST")) {
            Map<String, Object> result = new HashMap<>();
            result.put("id", payload.getId().toString());
            result.put("status", "FAILED");
            result.put("errorMessage", "FORTE_SYSTEM_INCIDENT_330: Critical database timeout during transaction processing.");
            kafkaTemplate.send("process-results", payload.getId().toString(), result);
            throw new RuntimeException("FORTE_SYSTEM_INCIDENT_330: Critical database timeout during transaction processing.");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", payload.getId().toString());
        result.put("status", "COMPLETED");
        kafkaTemplate.send("process-results", payload.getId().toString(), result);
    }
}
