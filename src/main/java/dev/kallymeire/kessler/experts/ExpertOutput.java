package dev.kallymeire.kessler.experts;

import dev.kallymeire.kessler.domain.Paradigm;

/** Saída de um especialista. {@code simulated} = true para o adaptador de referência. */
public record ExpertOutput(Paradigm paradigm, String summary, double relativeCost, boolean simulated) {}
