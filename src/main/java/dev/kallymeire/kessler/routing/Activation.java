package dev.kallymeire.kessler.routing;

import dev.kallymeire.kessler.domain.Paradigm;

/**
 * Ativação de um especialista. {@code forced} indica ativação obrigatória fora da competição do
 * gating (ex.: LAM sempre que há ação a validar).
 */
public record Activation(Paradigm paradigm, double weight, boolean forced) {}
