package com.kessler8.core;

import java.util.ArrayList;
import java.util.List;

public class CognitiveEngine {

    public enum Specialist {
        MOE, SLM, LLM, LCM, MLM, SAM, VLM, LAM
    }

    public record ExecutionResult(
        List<Specialist> activatedSpecialists,
        double routingConfidence,
        boolean actionApproved,
        String guardRuleTriggered,
        String output
    ) {}

    public ExecutionResult process(String prompt, boolean hasVisualInput, boolean hasAuthToken) {
        String normalized = prompt.toLowerCase();
        List<Specialist> pipeline = new ArrayList<>();
        pipeline.add(Specialist.MOE);

        boolean requiresVision = hasVisualInput || normalized.contains("imagem") || normalized.contains("anomalia");
        boolean requiresAction = normalized.contains("apague") || normalized.contains("transfira") || normalized.contains("manutencao");
        boolean requiresMemory = normalized.contains("ontem") || normalized.contains("historico") || normalized.contains("limite");
        boolean isComplex = prompt.split("\\s+").length > 12 || normalized.contains("analise");

        if (requiresVision) {
            pipeline.add(Specialist.SAM);
            pipeline.add(Specialist.VLM);
        }
        if (requiresMemory) {
            pipeline.add(Specialist.LCM);
            pipeline.add(Specialist.MLM);
        }
        if (isComplex) {
            pipeline.add(Specialist.LLM);
        } else {
            pipeline.add(Specialist.SLM);
        }

        if (requiresAction) {
            pipeline.add(Specialist.LAM);
            if ((normalized.contains("apague") || normalized.contains("drop")) && !hasAuthToken) {
                return new ExecutionResult(pipeline, 0.94, false, "RULE_01_SQL_MUTATION_DENIED",
                    "Ação interceptada pela guarda neuro-simbólica: mutação destrutiva sem token.");
            }
        }

        return new ExecutionResult(pipeline, 0.91, true, "NONE",
            "Processamento concluído pelos especialistas: " + pipeline);
    }
}
