# Roadmap e Questões em Aberto

## Curto prazo (v1.1)

- [ ] **Autenticação e autorização** (Spring Security + OIDC/JWT); papel distinto para *aprovador humano*.
- [ ] **E1′:** corpus *held-out* ≥ 300 ações/tipo com anotação dupla (κ), publicado em `eval/`.
- [ ] **Log de auditoria** persistente e imutável das decisões da guarda (quem, quando, regra, veredito).
- [ ] **Métricas** Micrometer/Prometheus: contagem por regra/veredito, latência p50/p95/p99.
- [ ] *Rate limiting* e cota por cliente (LLM10).
- [ ] Mutation testing (PIT) no CI com meta de 85% (E5).

## Médio prazo (v1.x)

- [ ] **Adaptadores reais** para a porta `Expert` (LLM/SLM via HTTP, SAM/VLM via ONNX Runtime) com *timeouts*, *circuit breaker* e custo medido (E3).
- [ ] **Dialetos SQL** (PostgreSQL, T-SQL, MySQL) e **PowerShell/cmd** com regras específicas; normalização Unicode explícita (NFKC) *além* do default-deny.
- [ ] **Fluxo de aprovação humana** completo (`REQUIRE_APPROVAL` → fila → decisão registrada → execução).
- [ ] **Executor de referência** com sandbox (usuário sem privilégios, `seccomp`, rede restrita) e *DNS pinning* para HTTP (fecha TOCTOU/DNS-rebinding).
- [ ] Rótulo de **severidade** por regra e política declarativa (YAML) em vez de constantes.
- [ ] Gating **calibrável**: otimizar $(w_{len}, w_{cue}, w_{step})$ por busca em grade contra E2, mantendo interpretabilidade.

## Longo prazo / pesquisa

- [ ] **Verificação mecanizada** das propriedades P1–P6 (por exemplo, especificação em Alloy/TLA⁺ ou prova em Coq/Isabelle) e geração de testes a partir da especificação.
- [ ] **Comparação empírica** com *guardrails* existentes (filtros baseados em LLM e políticas declarativas) na mesma carga adversarial.
- [ ] **Guarda com estado** (limites acumulados por sessão/usuário, detecção de fragmentação de ações) — exige estender P2/P4 a sequências.
- [ ] **Gating aprendido, mas restrito** (ex.: classificador monotônico) mantendo P3 e auditabilidade.
- [ ] Estudo de **fadiga de aprovação** com usuários reais.

## Questões em aberto

1. Qual é o menor conjunto de regras que atinge FN crítico = 0 em E1′ e E4 com FPR aceitável?
2. Como estender o veredito em reticulado para **riscos graduais** (probabilidade/impacto) sem perder as provas de P1–P4?
3. Qual a fração real de requisições em que o LLM pode ser evitado (o $q^*$ do modelo de custo) em cargas de produção?
4. Como garantir mediação completa quando o executor é de terceiros?
