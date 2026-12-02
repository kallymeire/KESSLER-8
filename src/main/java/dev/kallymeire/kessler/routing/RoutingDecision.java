package dev.kallymeire.kessler.routing;

import dev.kallymeire.kessler.domain.Modality;
import java.util.List;

/** Decisão do gating: complexidade estimada, modalidade e especialistas ativados. */
public record RoutingDecision(double complexity, Modality modality, List<Activation> activations, boolean actionDetected) {

    public RoutingDecision {
        activations = List.copyOf(activations);
    }
}
