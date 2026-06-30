package com.example.worker.listener;

import com.example.worker.payload.ProcessEventPayload;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ProcessWorkerListenerTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private ProcessWorkerListener processWorkerListener;

    @Test
    void shouldThrowForFailTestPayload() {
        ProcessEventPayload payload = new ProcessEventPayload();
        payload.setProcessType("FAIL_TEST");

        assertThrows(RuntimeException.class, () -> processWorkerListener.handleProcessEvent(payload));
    }

    @Test
    void shouldNotThrowForNormalPayload() {
        ProcessEventPayload payload = new ProcessEventPayload();
        payload.setProcessType("invoice");

        assertDoesNotThrow(() -> processWorkerListener.handleProcessEvent(payload));
    }
}
