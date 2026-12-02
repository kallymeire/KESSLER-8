package dev.kallymeire.kessler.domain;

import java.util.Objects;

/** Requisição ao motor cognitivo. Validada na construção (invariantes de domínio). */
public record CognitiveRequest(String prompt, boolean hasImage) {

    public static final int MAX_PROMPT_CHARS = 20_000;

    public CognitiveRequest {
        Objects.requireNonNull(prompt, "prompt");
        if (prompt.isBlank()) {
            throw new IllegalArgumentException("prompt vazio");
        }
        if (prompt.length() > MAX_PROMPT_CHARS) {
            throw new IllegalArgumentException("prompt excede " + MAX_PROMPT_CHARS + " caracteres");
        }
    }

    public Modality modality() {
        return hasImage ? Modality.TEXT_IMAGE : Modality.TEXT;
    }
}
