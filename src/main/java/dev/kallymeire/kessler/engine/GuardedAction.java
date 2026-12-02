package dev.kallymeire.kessler.engine;

import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.guard.GuardReport;

/** Ação proposta junto ao relatório da guarda. */
public record GuardedAction(ProposedAction action, GuardReport report) {}
