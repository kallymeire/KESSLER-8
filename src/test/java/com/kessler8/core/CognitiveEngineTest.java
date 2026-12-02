package com.kessler8.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CognitiveEngineTest {

    private final CognitiveEngine engine = new CognitiveEngine();

    @Test
    void shouldBlockDestructiveSqlWithoutToken() {
        CognitiveEngine.ExecutionResult res = engine.process("Apague a tabela usuarios", false, false);
        assertFalse(res.actionApproved());
        assertEquals("RULE_01_SQL_MUTATION_DENIED", res.guardRuleTriggered());
    }

    @Test
    void shouldActivateVisionPipelineForVisualPrompt() {
        CognitiveEngine.ExecutionResult res = engine.process("Veja a imagem da linha e detecte anomalia", true, false);
        assertTrue(res.activatedSpecialists().contains(CognitiveEngine.Specialist.SAM));
        assertTrue(res.activatedSpecialists().contains(CognitiveEngine.Specialist.VLM));
    }
}
