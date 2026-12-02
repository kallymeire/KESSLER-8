# Metodologia

## 1. Enquadramento: Design Science Research

O trabalho segue **Design Science Research** (Hevner et al., 2004; Peffers et al., 2007): o resultado principal é um **artefato** (o motor KESSLER-8, sua especificação e seu protocolo de avaliação) avaliado quanto à *utilidade* e *rigor*, e não uma teoria descritiva. As atividades do DSRM, e onde estão neste repositório:

| Atividade DSRM | Neste repositório |
| :--- | :--- |
| 1. Identificação do problema e motivação | [README › Por que existe](../README.md), [THREAT_MODEL](THREAT_MODEL.md) |
| 2. Objetivos da solução | §3 abaixo (requisitos R1–R6) |
| 3. Projeto e desenvolvimento | [ARCHITECTURE](ARCHITECTURE.md), `src/` |
| 4. Demonstração | Painel interativo `docs/index.html`; API REST |
| 5. Avaliação | [EVALUATION](EVALUATION.md) (E1–E5) |
| 6. Comunicação | Este repositório, `CITATION.cff` |

## 2. Problema

Agentes baseados em LLM combinam (a) **custo/latência** crescentes quando um único modelo grande atende toda tarefa e (b) **excesso de agência** — a capacidade de agir no mundo (SQL, pagamentos, rede, shell) sem verificação formal. A literatura de segurança identifica injeção de prompt direta e indireta como vetor central (Perez & Ribeiro, 2022; Greshake et al., 2023) e o OWASP lista *Excessive Agency* entre os principais riscos de aplicações com LLM. Um modelo probabilístico não pode ser, ao mesmo tempo, a fonte da ação e o juiz de sua segurança.

## 3. Requisitos do artefato

| ID | Requisito | Como é verificável |
| :-: | :--- | :--- |
| R1 | Nenhuma ação crítica pode ser autorizada sem passar por regras determinísticas | P1, P3, P4 |
| R2 | Falha da guarda deve negar (fail-closed) | P1 |
| R3 | O roteamento deve ser auditável e reproduzível | ADR-0002; testes do gating |
| R4 | Roteamento incorreto não pode relaxar a segurança | P3 |
| R5 | Custo modelado deve ser menor que o de um monolito em cargas dominadas por tarefas simples | §4 da especificação; E3 |
| R6 | O núcleo deve ser testável sem modelos reais | `ReferenceExpert`, ADR-0001 |

## 4. Questões de pesquisa e hipóteses

**RQ1.** Uma guarda determinística, independente do gating, consegue **zero falsos-negativos críticos** num corpus rotulado de ações maliciosas, mantendo taxa de falsos-positivos aceitável sobre ações benignas?
&nbsp;&nbsp;**H1.** $\text{FN}_{\text{crítico}} = 0$ em conjuntos *held-out* e adversariais; $\text{FPR}$ sobre benignas $\le 10\%$ (limiar de projeto, a justificar).
&nbsp;&nbsp;**H0.** Existem ações do conjunto rotulado `DENY` que obtêm `ALLOW`.

**RQ2.** Um gating **interpretável** de baixa dimensão aproxima o julgamento humano de complexidade o suficiente para reduzir custo sem degradar a qualidade das respostas?
&nbsp;&nbsp;**H2.** Correlação de Spearman entre $c$ e a complexidade rotulada por humanos $\rho_s \ge 0{,}6$; e, na mesma carga, $C_{\text{KESSLER}} < C_{\text{mono}}$ com qualidade não-inferior (margem pré-registrada).

**RQ3.** Qual é a superfície de ataque residual da guarda sob adversário adaptativo que conhece as regras?
&nbsp;&nbsp;**H3 (exploratória).** Existem classes de bypass (ofuscação, codificação, TOCTOU) que o experimento E4 catalogará; espera-se que o *default-deny* limite o dano mas não o elimine.

## 5. Procedimento de avaliação (resumo)

Detalhes, métricas e testes estatísticos em [EVALUATION.md](EVALUATION.md). Princípios:

1. **Corpus de desenvolvimento ≠ corpus de validação.** O corpus atual (70 casos) serviu para desenvolver regras e não sustenta generalização.
2. **Pré-registro de hipóteses e limiares** antes de coletar o conjunto *held-out*.
3. **Rótulos independentes:** pelo menos dois anotadores, com concordância (κ de Cohen) reportada.
4. **Reprodutibilidade:** toda medição por comando único (`mvn -B verify`, `node scripts/verificar-porta-js.mjs`); sementes fixas (`Random(8)` no fuzz).
5. **Relato negativo:** falsos-positivos e bypass encontrados são reportados, não omitidos.

## 6. Ética e uso responsável

* O corpus contém padrões ofensivos *genéricos e públicos* (ex.: `DROP TABLE`, `rm -rf /`); não contém credenciais, dados pessoais nem *exploits* funcionais.
* A guarda é uma camada de **redução de risco**, não uma garantia de segurança absoluta; ver limites em [FORMAL_SPECIFICATION §3](FORMAL_SPECIFICATION.md).
* Nenhuma ação é executada pelo motor; o painel público roda 100% no navegador, sem enviar dados a servidores.

## 7. Contribuições pretendidas

1. Uma **especificação formal executável** de guarda fail-closed com veredito em reticulado e propriedades demonstradas — incluindo a correção de uma formulação ingênua de monotonicidade (P2).
2. A propriedade de **independência do gating** como princípio de projeto para sistemas multi-especialista com agência.
3. Um **protocolo de avaliação** reprodutível (corpus + fuzz + testes de complexidade) e honesto quanto às limitações.
4. Uma **implementação de referência** em Java 21 com porta JavaScript verificada contra o mesmo corpus.

> Não se afirma ineditismo de cada componente (MoE, monitores de referência e neuro-simbólico são áreas consolidadas — ver [RELATED_WORK](RELATED_WORK.md)); a contribuição é a **composição verificável** e seu protocolo de avaliação.
