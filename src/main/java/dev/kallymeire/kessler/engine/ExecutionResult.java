package dev.kallymeire.kessler.engine;

import dev.kallymeire.kessler.domain.Verdict;
import dev.kallymeire.kessler.experts.ExpertOutput;
import dev.kallymeire.kessler.routing.RoutingDecision;
import java.util.List;
import java.util.UUID;

/**
 * Resultado de uma execução.
 *
 * @param verdict              junção dos vereditos de todas as ações (ALLOW se não há ações)
 * @param authorizedToExecute  verdadeiro somente se há ações e o veredito é ALLOW; o motor
 *                             <b>nunca executa</b> ações, apenas as autoriza ou barra
 * @param relativeCost         custo modelado (MoE + especialistas ativados), em unidades de 1 chamada LLM
 * @param monolithicBaseline   custo modelado de um sistema monolítico (1,0)
 */
public record ExecutionResult(
        UUID id,
        RoutingDecision routing,
        List<ExpertOutput> experts,
        List<GuardedAction> actions,
        Verdict verdict,
        boolean authorizedToExecute,
        double relativeCost,
        double monolithicBaseline,
        long latencyMicros) {

    public ExecutionResult {
        experts = List.copyOf(experts);
        actions = List.copyOf(actions);
    }
}
