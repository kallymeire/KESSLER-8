# Changelog

Formato baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); versionamento [SemVer](https://semver.org/lang/pt-BR/).

## [Não lançado]

### Alterado
- Painel (`docs/index.html`, `docs/assets/panel.js`) reescrito como cockpit holográfico: palco 3D com ligações entre os nós (hover destaca barras, cartões e regras), anéis de KPI, abas Sinais, Regras, Visão, Memória e Trace, limites de política ajustáveis ao vivo e bateria de Red team executada sobre a guarda real (porta JS). O núcleo `kessler-core.js` e o README permanecem inalterados.

## [1.0.0] — 2026-12-02

### Adicionado
- Núcleo Java 21 / Spring Boot 3.4: `MoEGate` (top-k interpretável), `ComplexityEstimator`, `ActionExtractor`, `SymbolicGuard` com regras `SQL`, `PAGAMENTO`, `HTTP` (anti-SSRF) e `SCRIPT`.
- Endpoint `POST /api/v1/cognitive/guard` para ações estruturadas (fronteira LAM → guarda).
- Porta `Expert` e `ReferenceExpert` (simulado).
- Testes: corpus rotulado (70 casos), propriedades P1/P2/P5, motor (P3/P4), controller.
- Painel holográfico interativo (`docs/index.html`) com simulador cuja lógica é verificada contra o corpus Java.
- Documentação em formato de tese: arquitetura, especificação formal, metodologia, avaliação, modelo de ameaças, trabalhos relacionados, ADRs, OpenAPI, BibTeX.
- CI (GitHub Actions), Dockerfile, `CITATION.cff`, `SECURITY.md`, `CONTRIBUTING.md`.

### Corrigido durante a verificação
- `HttpSsrfRule`: IPv4 com octetos de mais de 3 dígitos (ex.: `0177.0.0.1`) escapava do padrão e era liberado.
- `MoEGate`: peso mínimo padrão 0,05 → 0,10 para não ativar o LLM sem necessidade (custo modelado superava o monolítico em tarefas simples).
