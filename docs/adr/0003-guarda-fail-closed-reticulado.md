# ADR-0003 — Guarda default-deny, fail-closed, com veredito em reticulado

**Status:** aceita · **Data:** 2026-12-01

## Contexto
A guarda precisa ser a parte **mais simples e mais verificável** do sistema, pois é a que sustenta a segurança.

## Decisão
* Veredito ∈ {`ALLOW` ⊏ `REQUIRE_APPROVAL` ⊏ `DENY`} (ordem total); combinação por **junção** (máximo).
* Exceção em regra, regra sem parecer ou tipo sem regra ⇒ `DENY`.
* Instruções não reconhecidas ⇒ `DENY` (default-deny).
* `SCRIPT` nunca é `ALLOW` automático (piso `REQUIRE_APPROVAL`).
* Regras puras: sem E/S, sem estado, quantificadores de regex limitados.

## Consequências
* (+) Propriedades P1, P2 (com ressalva), P4, P5 demonstráveis ([especificação](../FORMAL_SPECIFICATION.md)).
* (+) Entradas ofuscadas (Unicode, codificações) tendem a cair em default-deny em vez de passar.
* (−) Falsos-positivos aceitos deliberadamente (sobre-aproximação).
* (−) Listas de negação são incompletas por natureza (Rice); mitigado pelo piso e por defesa em profundidade.
