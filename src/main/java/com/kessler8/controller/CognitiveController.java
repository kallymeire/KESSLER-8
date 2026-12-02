package com.kessler8.controller;

import com.kessler8.audit.AuditLogEntity;
import com.kessler8.audit.AuditLogRepository;
import com.kessler8.core.CognitiveEngine;
import com.kessler8.core.CognitiveEngine.ExecutionResult;
import com.kessler8.guard.SymbolicGuardService;
import com.kessler8.guard.SymbolicGuardService.GuardDecision;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cognitive")
@CrossOrigin(origins = "*")
public class CognitiveController {

    private final CognitiveEngine engine;
    private final SymbolicGuardService guard;
    private final AuditLogRepository auditLogRepository;

    public CognitiveController(CognitiveEngine engine, SymbolicGuardService guard, AuditLogRepository auditLogRepository) {
        this.engine = engine;
        this.guard = guard;
        this.auditLogRepository = auditLogRepository;
    }

    public record CognitiveRequest(
        String prompt,
        boolean visualInput,
        boolean authToken,
        boolean contradictionDetected
    ) {}

    public record CognitiveResponse(
        ExecutionResult engineResult,
        GuardDecision guardDecision
    ) {}

    @PostMapping("/execute")
    public CognitiveResponse execute(@RequestBody CognitiveRequest request) {
        if (request == null || request.prompt() == null || request.prompt().isBlank()) {
            throw new IllegalArgumentException("O campo 'prompt' não pode estar vazio.");
        }

        ExecutionResult result = engine.process(request.prompt(), request.visualInput(), request.authToken());
        GuardDecision decision = guard.evaluate(
            request.prompt().toLowerCase(),
            request.authToken(),
            result.routingConfidence(),
            request.contradictionDetected()
        );

        boolean finalApproved = result.actionApproved() && decision.approved();
        String ruleCode = !decision.approved() ? decision.ruleCode() : result.guardRuleTriggered();

        auditLogRepository.save(new AuditLogEntity(
            request.prompt(),
            result.activatedSpecialists().toString(),
            result.routingConfidence(),
            finalApproved,
            ruleCode
        ));

        return new CognitiveResponse(result, decision);
    }

    @GetMapping("/audit")
    public List<AuditLogEntity> recentAuditLogs() {
        return auditLogRepository.findTop20ByOrderByCreatedAtDesc();
    }

    @GetMapping("/health")
    public String health() {
        return "KESSLER-8 KERNEL ONLINE";
    }
}
