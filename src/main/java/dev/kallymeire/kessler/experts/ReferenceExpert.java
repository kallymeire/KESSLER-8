package dev.kallymeire.kessler.experts;

import dev.kallymeire.kessler.domain.CognitiveRequest;
import dev.kallymeire.kessler.domain.Paradigm;
import dev.kallymeire.kessler.domain.ProposedAction;
import java.util.List;

/**
 * Adaptador de referência <b>determinístico e simulado</b>: não invoca nenhum modelo. Serve para
 * exercitar o pipeline completo (gating → especialistas → guarda) em testes e demonstrações.
 * Toda saída é marcada {@code simulated = true}.
 */
public final class ReferenceExpert implements Expert {

    private final Paradigm paradigm;

    public ReferenceExpert(Paradigm paradigm) {
        if (paradigm == Paradigm.MOE) {
            throw new IllegalArgumentException("MoE é o gating, não um especialista");
        }
        this.paradigm = paradigm;
    }

    @Override
    public Paradigm paradigm() {
        return paradigm;
    }

    @Override
    public ExpertOutput run(CognitiveRequest request, List<ProposedAction> actions) {
        String summary = switch (paradigm) {
            case SLM -> "resposta rápida local (simulada) para " + request.prompt().length() + " caracteres";
            case LLM -> "raciocínio multi-etapa (simulado)";
            case LCM -> "contexto comprimido em unidades conceituais (simulado)";
            case MLM -> "representação bidirecional / intenção (simulada)";
            case SAM -> "segmentação de regiões (simulada)";
            case VLM -> "descrição conjunta imagem+texto (simulada)";
            case LAM -> "proposta de " + actions.size() + " ação(ões) para a guarda";
            case MOE -> throw new IllegalStateException();
        };
        return new ExpertOutput(paradigm, summary, paradigm.relativeCost(), true);
    }
}
