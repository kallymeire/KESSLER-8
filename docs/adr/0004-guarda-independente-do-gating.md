# ADR-0004 — Guarda independente do gating; dupla fronteira de confiança

**Status:** aceita · **Data:** 2026-12-01

## Contexto
Se a guarda dependesse do roteamento (ex.: só validar quando o LAM fosse ativado pelo gating), um erro ou ataque no gating desativaria a segurança.

## Decisão
1. `CognitiveEngine.execute` avalia a guarda para **toda** ação extraída, independentemente de `RoutingDecision` (propriedade P3).
2. Expor `POST /guard` para ações **já estruturadas** vindas de um LAM real — fronteira de confiança onde o extrator por padrões (que pode sub-aproximar) é a identidade.
3. O LAM é ativado de forma *forçada* quando há ação, apenas para fins de observabilidade/custo, não de segurança.

## Consequências
* (+) Falha do gating não relaxa a segurança; testes `p3_*`.
* (+) O extrator por padrões é claramente rotulado como referência/demonstração.
* (−) Há duas rotas de entrada a manter coerentes (cobertas por testes e pelo corpus).
