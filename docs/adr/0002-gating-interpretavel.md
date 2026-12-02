# ADR-0002 — Gating interpretável (logits explícitos) em vez de aprendido

**Status:** aceita · **Data:** 2026-12-01

## Contexto
MoE clássico usa gating treinado (Shazeer et al., 2017). Aqui os "especialistas" são paradigmas heterogêneos, sem dados de treino conjuntos, e o roteamento precisa ser **auditável**.

## Decisão
Logits como funções explícitas de complexidade $c$, tamanho de contexto e modalidade; softmax com temperatura; *top-k* com corte de peso mínimo; ativação forçada do LAM quando há ação; VLM garantido quando há imagem.

## Alternativas consideradas
1. **Gating aprendido** — melhor acurácia potencial; exige dados, é opaco e dificulta provar invariantes.
2. **Regras `if/else` sem pesos** — simples, mas sem noção de competição/custo.

## Consequências
* (+) Reproduzível, testável, explicável (`RoutingDecision` expõe pesos).
* (+) Facilita provar invariantes (≥ 1 especialista; imagem ⇒ VLM; ação ⇒ LAM).
* (−) Pesos $(0{,}35;0{,}45;0{,}20)$ são hipóteses; calibração é o experimento E2.
* (−) Detecção por palavras-chave é frágil a paráfrases (aceitável porque **o gating não afeta a segurança**, ADR-0004).
