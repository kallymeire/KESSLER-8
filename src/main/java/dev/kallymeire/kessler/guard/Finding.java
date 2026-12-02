package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.Verdict;

/** Parecer individual de uma regra formal sobre uma ação. */
public record Finding(String ruleId, Verdict verdict, String reason) {}
