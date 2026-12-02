package dev.kallymeire.kessler.web;

import dev.kallymeire.kessler.domain.CognitiveRequest;
import dev.kallymeire.kessler.domain.Paradigm;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.engine.CognitiveEngine;
import dev.kallymeire.kessler.engine.ExecutionResult;
import dev.kallymeire.kessler.engine.GuardedAction;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cognitive")
public class CognitiveController {

    private final CognitiveEngine engine;

    public CognitiveController(CognitiveEngine engine) {
        this.engine = engine;
    }

    /** Pipeline completo: extração → gating MoE → especialistas → guarda neuro-simbólica. */
    @PostMapping("/execute")
    public ExecutionResult execute(@Valid @RequestBody ExecuteRequest body) {
        boolean image = Boolean.TRUE.equals(body.hasImage());
        return engine.execute(new CognitiveRequest(body.prompt(), image));
    }

    /** Valida uma ação já estruturada (fronteira de confiança LAM → guarda). */
    @PostMapping("/guard")
    public GuardedAction guard(@Valid @RequestBody GuardRequest body) {
        return engine.guard(new ProposedAction(body.type(), body.payload()));
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "kernel", "kessler-8", "paradigms", Paradigm.values().length);
    }
}
