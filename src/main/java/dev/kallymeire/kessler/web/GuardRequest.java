package dev.kallymeire.kessler.web;

import dev.kallymeire.kessler.domain.ActionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpo de {@code POST /api/v1/cognitive/guard}: ação já estruturada, vinda de um LAM real. */
public record GuardRequest(@NotNull ActionType type, @NotBlank @Size(max = 20_000) String payload) {}
