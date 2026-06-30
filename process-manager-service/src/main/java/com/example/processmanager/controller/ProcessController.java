package com.example.processmanager.controller;

import com.example.processmanager.model.BusinessProcess;
import com.example.processmanager.service.ProcessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/processes")
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @PostMapping
    public ResponseEntity<BusinessProcess> createProcess(@Valid @RequestBody BusinessProcess request) {
        BusinessProcess createdProcess = processService.createProcess(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProcess);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProcessById(@PathVariable UUID id) {
        BusinessProcess process = processService.getProcessById(id);
        if (process == null) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Process not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(process);
    }

    @GetMapping
    public ResponseEntity<List<BusinessProcess>> getProcesses(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(processService.getAllProcesses(status));
    }
}
