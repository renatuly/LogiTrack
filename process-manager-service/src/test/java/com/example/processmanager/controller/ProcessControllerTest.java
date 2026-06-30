package com.example.processmanager.controller;

import com.example.processmanager.model.BusinessProcess;
import com.example.processmanager.service.ProcessService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProcessController.class)
class ProcessControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProcessService processService;

    @Test
    void shouldCreateProcessAndReturnCreatedStatus() throws Exception {
        BusinessProcess createdProcess = new BusinessProcess();
        createdProcess.setId(UUID.randomUUID());
        createdProcess.setProcessType("invoice");
        createdProcess.setStatus("PENDING");

        when(processService.createProcess(any(BusinessProcess.class))).thenReturn(createdProcess);

        mockMvc.perform(post("/api/v1/processes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"processType\":\"invoice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processType").value("invoice"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturnNotFoundForUnknownProcess() throws Exception {
        when(processService.getProcessById(any(UUID.class))).thenReturn(null);

        mockMvc.perform(get("/api/v1/processes/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Process not found"));
    }
}
