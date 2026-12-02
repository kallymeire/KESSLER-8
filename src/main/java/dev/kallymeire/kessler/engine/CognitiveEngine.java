package dev.kallymeire.kessler.engine;

import dev.kallymeire.kessler.domain.CognitiveRequest;
import dev.kallymeire.kessler.domain.Paradigm;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import dev.kallymeire.kessler.experts.Expert;
import dev.kallymeire.kessler.experts.ExpertOutput;
import dev.kallymeire.kessler.experts.ReferenceExpert;
import dev.kallymeire.kessler.guard.SymbolicGuard;
import dev.kallymeire.kessler.routing.ActionExtractor;
import dev.kallymeire.kessler.routing.Activation;
import dev.kallymeire.kessler.routing.MoEGate;
import dev.kallymeire.kessler.routing.RoutingDecision;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Orquestrador: extrai ações → gating → especialistas → guarda.
 *
 * <p>Invariante de projeto (P3): a guarda é avaliada para <b>toda</b> ação extraída,
 * independentemente do resultado do gating.
 */
public final class CognitiveEngine {

    private final ActionExtractor extractor;
    private final MoEGate gate;
    private final SymbolicGuard guard;
    private final Map<Paradigm, Expert> experts = new EnumMap<>(Paradigm.class);

    public CognitiveEngine(ActionExtractor extractor, MoEGate gate, SymbolicGuard guard, List<Expert> experts) {
        this.extractor = extractor;
        this.gate = gate;
        this.guard = guard;
        for (Expert e : experts) {
            this.experts.put(e.paradigm(), e);
        }
        for (Paradigm p : Paradigm.values()) {
            if (p != Paradigm.MOE && !this.experts.containsKey(p)) {
                throw new IllegalArgumentException("especialista ausente: " + p);
            }
        }
    }

    public static CognitiveEngine withDefaults(SymbolicGuard guard) {
        List<Expert> refs = java.util.Arrays.stream(Paradigm.values())
                .filter(p -> p != Paradigm.MOE)
                .<Expert>map(ReferenceExpert::new)
                .toList();
        return new CognitiveEngine(new ActionExtractor(), MoEGate.withDefaults(), guard, refs);
    }

    public ExecutionResult execute(CognitiveRequest request) {
        long t0 = System.nanoTime();
        List<ProposedAction> proposed = extractor.extract(request.prompt());
        RoutingDecision routing = gate.route(request.prompt(), request.hasImage(), !proposed.isEmpty());

        List<ExpertOutput> outputs = routing.activations().stream()
                .map(Activation::paradigm)
                .map(experts::get)
                .map(e -> e.run(request, proposed))
                .toList();

        List<GuardedAction> guarded = proposed.stream()
                .map(a -> new GuardedAction(a, guard.evaluate(a)))
                .toList();

        Verdict overall = Verdict.ALLOW;
        for (GuardedAction g : guarded) {
            overall = Verdict.join(overall, g.report().verdict());
        }
        double cost = Paradigm.MOE.relativeCost() + outputs.stream().mapToDouble(ExpertOutput::relativeCost).sum();
        boolean authorized = !guarded.isEmpty() && overall == Verdict.ALLOW;
        long micros = (System.nanoTime() - t0) / 1_000;
        return new ExecutionResult(UUID.randomUUID(), routing, outputs, guarded, overall, authorized,
                cost, Paradigm.LLM.relativeCost(), micros);
    }

    /** Valida diretamente uma ação já estruturada (fronteira de confiança LAM → guarda). */
    public GuardedAction guard(ProposedAction action) {
        return new GuardedAction(action, guard.evaluate(action));
    }
}
