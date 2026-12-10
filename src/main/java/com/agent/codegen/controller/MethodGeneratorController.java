package com.agent.codegen.controller;

import com.agent.codegen.dto.MethodRequest;
import com.agent.codegen.dto.MethodResponse;
import com.agent.codegen.graph.MethodWorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/methods")
public class MethodGeneratorController {

    private final MethodWorkflowService workflowService;

    public MethodGeneratorController(MethodWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/generate")
    public ResponseEntity<MethodResponse> generateJavaMethod(@Valid @RequestBody MethodRequest request) {
        return ResponseEntity.ok(workflowService.generateMethod(request.requirement()));
    }
}
