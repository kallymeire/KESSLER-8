package dev.kallymeire.kessler.domain;

import java.util.Objects;

/** Ação proposta (por um LAM ou extraída do texto) que precisa passar pela guarda. */
public record ProposedAction(ActionType type, String payload) {

    public ProposedAction {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(payload, "payload");
        if (payload.length() > CognitiveRequest.MAX_PROMPT_CHARS) {
            throw new IllegalArgumentException("payload excede o limite");
        }
    }
}
