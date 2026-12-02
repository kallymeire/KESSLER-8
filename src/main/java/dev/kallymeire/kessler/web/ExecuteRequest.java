package dev.kallymeire.kessler.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo de {@code POST /api/v1/cognitive/execute}. */
public record ExecuteRequest(@NotBlank @Size(max = 20_000) String prompt, Boolean hasImage) {}
