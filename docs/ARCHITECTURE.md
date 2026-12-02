# Arquitetura do KESSLER-8

## 1. Contexto (C4 nível 1)

```mermaid
flowchart TB
    U([Usuário / aplicação cliente]) -->|prompt, imagem| K[[KESSLER-8<br/>motor cognitivo]]
    K -->|ações AUTORIZADAS| S[(Sistemas alvo<br/>banco · pagamentos · HTTP · shell)]
    K <-->|porta Expert| M[[Modelos de IA<br/>SLM · LLM · LCM · MLM · SAM · VLM · LAM]]
    H([Aprovador humano]) <-->|REQUIRE_APPROVAL| K
```

O KESSLER-8 **nunca executa** uma ação: ele a *autoriza*, *submete a aprovação humana* ou *bloqueia*. A execução é responsabilidade de um executor externo que só recebe ações com `authorizedToExecute = true` (ou aprovadas por humano). Essa separação é o que torna a guarda um **monitor de referência** (Anderson, 1972) em vez de mais um componente probabilístico.

## 2. Componentes (C4 nível 3)

```mermaid
flowchart LR
    subgraph web[web — Spring Boot]
      C[CognitiveController]
      CFG[KesslerConfig / KesslerProperties]
    end
    subgraph engine[engine]
      CE[CognitiveEngine]
    end
    subgraph routing[routing]
      AE[ActionExtractor]
      CX[ComplexityEstimator]
      GT[MoEGate]
    end
    subgraph experts[experts]
      EX[[Expert]]
      RE[ReferenceExpert]
    end
    subgraph guard[guard]
      SG[SymbolicGuard]
      R1[SqlSafetyRule]
      R2[PaymentLimitRule]
      R3[HttpSsrfRule]
      R4[ScriptSafetyRule]
    end
    subgraph domain[domain]
      D[Paradigm · Verdict · CognitiveRequest · ProposedAction]
    end
    C --> CE
    CE --> AE
    CE --> GT --> CX
    CE --> EX
    RE -.implementa.-> EX
    CE --> SG --> R1 & R2 & R3 & R4
    engine --> domain
    guard --> domain
    routing --> domain
```

Regra de dependência (verificável por revisão): `domain` não depende de nada; `guard`, `routing` e `experts` dependem só de `domain`; `engine` compõe os três; `web` é a única camada que conhece Spring. Isso permite testar todo o núcleo **sem contexto Spring** (os testes de guarda/gating/motor são JUnit puro).

## 3. Fluxo de uma requisição

```mermaid
sequenceDiagram
    autonumber
    participant Cl as Cliente
    participant Ct as Controller
    participant En as CognitiveEngine
    participant Ex as ActionExtractor
    participant Ga as MoEGate
    participant Sp as Experts
    participant Gu as SymbolicGuard
    Cl->>Ct: POST /execute {prompt, hasImage}
    Ct->>En: execute(CognitiveRequest) %% valida invariantes
    En->>Ex: extract(prompt)
    Ex-->>En: List<ProposedAction>
    En->>Ga: route(prompt, hasImage, hasAction)
    Ga-->>En: RoutingDecision (top-k + LAM forçado)
    En->>Sp: run(...) para cada ativação
    loop para TODA ação (P3)
      En->>Gu: evaluate(action)
      Gu-->>En: GuardReport (findings, verdict)
    end
    En-->>Ct: ExecutionResult (verdict = ⊔ verdicts)
    Ct-->>Cl: 200 JSON
```

## 4. Decisões de projeto

| # | Decisão | Motivo | Registro |
| :-: | :--- | :--- | :--- |
| 1 | Especialistas atrás de uma **porta** (`Expert`); adaptador de referência simulado | Núcleo testável sem modelos; troca por modelos reais sem tocar gating/guarda | [ADR-0001](adr/0001-portas-e-especialistas-simulados.md) |
| 2 | Gating **interpretável** (logits explícitos), não aprendido | Auditabilidade, reprodutibilidade, ausência de dados de treino | [ADR-0002](adr/0002-gating-interpretavel.md) |
| 3 | Guarda **default-deny, fail-closed**, veredito em reticulado | Propriedades demonstráveis (P1, P2, P4) | [ADR-0003](adr/0003-guarda-fail-closed-reticulado.md) |
| 4 | Guarda **independente** do gating; dupla fronteira (`/execute`, `/guard`) | P3: erro do gating não relaxa segurança | [ADR-0004](adr/0004-guarda-independente-do-gating.md) |
| 5 | Registros imutáveis (`record`), validação na construção | Estados inválidos irrepresentáveis; thread-safety | — |

## 5. Pontos de extensão

**Adicionar um especialista real** — implemente `Expert` (ex.: cliente HTTP para um LLM) e registre o bean no lugar do `ReferenceExpert` em `KesslerConfig.cognitiveEngine`. Nada em `routing` ou `guard` muda.

**Adicionar uma regra** — implemente `Rule` (função total e determinística, ≥ 1 parecer, sem E/S), inclua no `SymbolicGuard.withDefaults` e **acrescente linhas ao corpus** `guard-corpus.txt`. Por P2, a regra só pode manter ou elevar vereditos. Use quantificadores limitados (P5).

**Adicionar um tipo de ação** — acrescente o valor em `ActionType`; sem regra registrada, o tipo é **negado por padrão** (P1), o que torna a extensão segura por construção.

## 6. Configuração

| Propriedade | Padrão | Efeito |
| :--- | :-: | :--- |
| `kessler.guard.auto-approve-limit` | 500 | Pagamentos até aqui passam sem aprovação |
| `kessler.guard.hard-limit` | 10000 | Acima: `DENY` incondicional |
| `kessler.guard.http-allowlist` | `[]` | Se preenchida, hosts fora dela exigem aprovação |
| `kessler.moe.top-k` | 3 | Máximo de especialistas na competição |
| `kessler.moe.temperature` | 0,7 | Temperatura do softmax do gating |
| `kessler.moe.min-weight` | 0,10 | Peso mínimo para ativar (evita ativar o LLM sem necessidade) |

## 7. Qualidade e observabilidade

* **Testes:** corpus rotulado (dinâmico, um teste por linha), propriedades P1/P2/P5, motor (P3/P4), controller (MockMvc).
* **Porta JS:** o painel reutiliza a mesma lógica em JavaScript, verificada contra o mesmo corpus (`scripts/verificar-porta-js.mjs`) — evita divergência silenciosa entre demo e núcleo.
* **Observabilidade (roadmap):** métricas Micrometer por regra/veredito, *trace id* por requisição (`ExecutionResult.id` já é um UUID), log estruturado de decisões da guarda para auditoria.
