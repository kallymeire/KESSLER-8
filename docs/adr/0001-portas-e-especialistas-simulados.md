# ADR-0001 — Especialistas atrás de uma porta, com adaptador de referência simulado

**Status:** aceita · **Data:** 2026-12-01

## Contexto
O valor central do projeto (gating e guarda) não depende de qual modelo concreto atende cada paradigma. Acoplar o núcleo a modelos reais tornaria os testes lentos, caros e não determinísticos.

## Decisão
Definir a porta `Expert` (arquitetura hexagonal) e fornecer `ReferenceExpert`, **determinístico e marcado `simulated = true`**, usado em testes e demonstrações.

## Consequências
* (+) Núcleo testável sem rede nem GPU; troca por modelos reais sem alterar `routing`/`guard`.
* (+) Honestidade de escopo: nenhuma saída simulada se passa por resultado de modelo.
* (−) O custo por paradigma é **modelado** (`relativeCost`) até o experimento E3 medir adaptadores reais.
