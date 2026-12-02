package dev.kallymeire.kessler.experts;

import dev.kallymeire.kessler.domain.CognitiveRequest;
import dev.kallymeire.kessler.domain.Paradigm;
import dev.kallymeire.kessler.domain.ProposedAction;
import java.util.List;

/**
 * Porta (hexagonal) para um especialista. Implementações reais (HTTP para um LLM, ONNX para SAM,
 * etc.) substituem o {@link ReferenceExpert} sem alterar gating nem guarda (ADR-0001).
 */
public interface Expert {

    Paradigm paradigm();

    ExpertOutput run(CognitiveRequest request, List<ProposedAction> actions);
}
