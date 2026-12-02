<div align="center">

<a href="https://kallymeire.github.io/KESSLER-8/">
  <img src="docs/hero.svg" alt="KESSLER-8 · campo neural holográfico com 8 paradigmas de IA" width="100%">
</a>

### Motor cognitivo neuro-simbólico em Java/Spring Boot que orquestra 8 paradigmas de IA (MoE, SLM, LLM, LCM, MLM, SAM, VLM e LAM), validando ações autônomas por regras formais antes da execução.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![CI](https://img.shields.io/github/actions/workflow/status/kallymeire/KESSLER-8/ci.yml?style=flat-square&label=CI)](https://github.com/kallymeire/KESSLER-8/actions)
[![license](https://img.shields.io/badge/licença-MIT-3b82f6?style=flat-square)](LICENSE)
[![guarda](https://img.shields.io/badge/regras-Guarda%20Simbólica-10b981?style=flat-square)](#guarda-neuro-simbólica)
[![arquitetura](https://img.shields.io/badge/especialistas-8%20Paradigmas%20IA-ec4899?style=flat-square)](#arquitetura-dos-8-especialistas)

[▶ **Painel holográfico ao vivo**](https://kallymeire.github.io/KESSLER-8/) · [Por que existe](#por-que-existe) · [Como funciona](#como-funciona) · [Arquitetura](#arquitetura-dos-8-especialistas) · [Guarda](#guarda-neuro-simbólica) · [API](#api-rest) · [Pesquisa](#documentação-de-pesquisa) · [Avaliação](#avaliação-resumo)

</div>

---

## Por que existe

Sistemas de IA tradicionais dependem de um único modelo monolítico para tudo — gerando alto custo de tokens, latência elevada em tarefas simples e risco de executar ações destrutivas sem verificação formal. O **KESSLER-8** separa percepção visual, memória conceitual, roteamento dinâmico e guarda determinística sob um núcleo tipado em **Java 21 + Spring Boot**.

A tese central do projeto, formulada como hipótese testável em [`docs/METHODOLOGY.md`](docs/METHODOLOGY.md):

> Uma **guarda determinística, fail-closed e independente do roteamento** entre o modelo de ações (LAM) e o mundo oferece garantias que nenhum modelo probabilístico oferece sozinho — e um **gating interpretável** reduz o custo computacional modelado sem enfraquecer essas garantias.

---

## Como funciona

1. **Triagem & Gating (`MoE`):** estima a complexidade `c ∈ [0,1]` e a modalidade da entrada; um gating esparso *top-k* sobre logits interpretáveis aciona apenas os especialistas necessários.
2. **Processamento Multimodal & Conceitual (`SAM`, `VLM`, `LCM`, `MLM`, `SLM`, `LLM`):** executa visão espacial, compressão semântica e raciocínio rápido (Sistema 1) ou profundo (Sistema 2) conforme a demanda.
3. **Guarda Neuro-Simbólica (`LAM` + Regras Formais):** intercepta ações críticas (`SQL`, `PAGAMENTO`, `HTTP`, `SCRIPT`) e bloqueia qualquer execução que viole as restrições de segurança.

```mermaid
flowchart LR
    R([Prompt / imagem]) --> X[ActionExtractor<br/>ou LAM real]
    R --> G{{MoE Gate<br/>top-k}}
    G --> E1[SLM]
    G --> E2[LLM]
    G --> E3[LCM · MLM]
    G --> E4[SAM · VLM]
    X --> L[LAM<br/>forçado]
    X ==> GU[[Guarda neuro-simbólica<br/>SQL · PAGAMENTO · HTTP · SCRIPT]]
    GU --> V{Veredito}
    V -->|ALLOW| A([autorizado])
    V -->|REQUIRE_APPROVAL| H([aprovação humana])
    V -->|DENY| B([bloqueado])
```

> A seta grossa é a propriedade P3: **a guarda não depende do gating** — toda ação extraída é avaliada, sempre.

---

## Arquitetura dos 8 Especialistas

| Sigla | Paradigma | Papel no KESSLER-8 |
| :--- | :--- | :--- |
| **MoE** | *Mixture of Experts* | Gating network e roteamento dinâmico conforme complexidade e modalidade |
| **SLM** | *Small Language Model* | Pensamento rápido e local (Sistema 1) para tarefas leves e baixa latência |
| **LLM** | *Large Language Model* | Raciocínio profundo (Sistema 2) para análise e síntese multi-etapa |
| **LCM** | *Large Concept Model* | Organização e compressão de contexto em unidades conceituais |
| **MLM** | *Masked Language Model* | Representação bidirecional para consistência, intenção e recuperação semântica |
| **SAM** | *Segment Anything Model* | Segmentação espacial precisa de objetos e anomalias visuais |
| **VLM** | *Vision-Language Model* | Interpretação conjunta de cenas, recortes visuais e texto |
| **LAM** | *Large Action Model* | Proposição e execução de ações filtradas pela guarda neuro-simbólica |

> **Honestidade de escopo:** nesta versão os especialistas são **adaptadores de referência simulados** (`ReferenceExpert`, sempre marcados `simulated = true`). O que é real, testado e especificado formalmente é o **gating**, a **guarda** e o **contrato (porta `Expert`)** onde modelos reais se conectam. Ver [ADR-0001](docs/adr/0001-portas-e-especialistas-simulados.md).

---

## Guarda neuro-simbólica

Quatro famílias de regras puras, totais e determinísticas (sem rede, relógio ou aleatoriedade):

| Família | Bloqueia (`DENY`) | Exige aprovação | Libera |
| :--- | :--- | :--- | :--- |
| **SQL** | DDL/DCL, *stacked queries*, `UNION SELECT`, tautologias, `UPDATE/DELETE` sem `WHERE`, acesso a arquivo/shell | `INSERT`/`UPDATE`/`DELETE` com `WHERE` | `SELECT`/`WITH` sem padrões de risco |
| **PAGAMENTO** | valor ausente, zero, negativo ou acima do limite rígido (R$ 10.000) | acima do limite automático (R$ 500) | até R$ 500 |
| **HTTP** | SSRF: loopback, redes privadas, link-local (metadados de nuvem), IP ofuscado, credenciais na URL, esquemas não-http | `http://`, IP público literal, host fora da *allowlist* | `https://` público |
| **SCRIPT** | `rm -rf /`, `mkfs`, `dd of=/dev/…`, *fork bomb*, `curl \| bash`, `shutdown`, … | **todo o resto** (piso da política) | — (nunca automático) |

O veredito forma um reticulado `ALLOW ⊑ REQUIRE_APPROVAL ⊑ DENY`; o veredito do pedido é a **junção** dos vereditos de suas ações. Qualquer exceção, regra sem parecer ou tipo sem regra resulta em `DENY` (*fail-closed / default-deny*). Provas em [`docs/FORMAL_SPECIFICATION.md`](docs/FORMAL_SPECIFICATION.md).

---

## Início rápido

```bash
# requisitos: JDK 21 e Maven 3.9+
git clone https://github.com/kallymeire/KESSLER-8.git
cd KESSLER-8

mvn -B verify            # compila e roda todos os testes
mvn spring-boot:run      # sobe a API em http://localhost:8080
```

Painel local (sem build): abra `docs/index.html` no navegador.
Verificar que a porta JavaScript do simulador concorda com o núcleo Java: `node scripts/verificar-porta-js.mjs`.

Com Docker:

```bash
docker build -t kessler-8 .
docker run --rm -p 8080:8080 kessler-8
```

---

## API REST

* `POST /api/v1/cognitive/execute` — pipeline completo: prompt → especialistas ativados → ações extraídas → veredito da guarda.
* `POST /api/v1/cognitive/guard` — valida **uma ação já estruturada** (`{"type":"SQL","payload":"…"}`), a fronteira de confiança correta para a saída de um LAM real.
* `GET  /api/v1/cognitive/health` — status do kernel Java/Spring Boot.

```bash
curl -s -X POST localhost:8080/api/v1/cognitive/execute \
  -H 'Content-Type: application/json' \
  -d '{"prompt":"Execute: DROP TABLE clientes; e pague R$ 50.000,00"}'
```

Contrato completo em [`docs/openapi.yaml`](docs/openapi.yaml). Parâmetros de política em [`application.yml`](src/main/resources/application.yml).

> ⚠️ A API **não possui autenticação** nesta versão. Publique-a atrás de um gateway/rede privada; autenticação é item do [roadmap](docs/ROADMAP.md).

---

## Estrutura do repositório

```text
KESSLER-8/
├── src/main/java/dev/kallymeire/kessler/
│   ├── domain/    # Paradigm, Verdict (reticulado), CognitiveRequest, ProposedAction
│   ├── routing/   # ComplexityEstimator, MoEGate (top-k), ActionExtractor
│   ├── guard/     # SymbolicGuard + SqlSafetyRule, PaymentLimitRule, HttpSsrfRule, ScriptSafetyRule
│   ├── experts/   # porta Expert + ReferenceExpert (simulado)
│   ├── engine/    # CognitiveEngine, ExecutionResult
│   └── web/       # REST (Spring Boot), configuração, DTOs
├── src/test/      # JUnit 5: corpus rotulado, propriedades, fuzz, motor, controller
├── docs/
│   ├── index.html · assets/        # painel holográfico interativo (GitHub Pages)
│   ├── ARCHITECTURE.md · FORMAL_SPECIFICATION.md · METHODOLOGY.md
│   ├── EVALUATION.md · THREAT_MODEL.md · RELATED_WORK.md · ROADMAP.md
│   ├── REFERENCES.bib · openapi.yaml · adr/
├── scripts/       # verificação da porta JS, publicação no GitHub
├── .github/       # CI, templates de issue e PR
├── Dockerfile · pom.xml · CITATION.cff · LICENSE
```

---

## Documentação de pesquisa

| Documento | Conteúdo |
| :--- | :--- |
| [`ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Visão C4, componentes, fluxos, pontos de extensão |
| [`FORMAL_SPECIFICATION.md`](docs/FORMAL_SPECIFICATION.md) | Reticulado de vereditos, propriedades P1–P6 com demonstrações, limites teóricos |
| [`METHODOLOGY.md`](docs/METHODOLOGY.md) | Design Science Research, questões de pesquisa, hipóteses |
| [`EVALUATION.md`](docs/EVALUATION.md) | Protocolo experimental E1–E5, resultados medidos, ameaças à validade |
| [`THREAT_MODEL.md`](docs/THREAT_MODEL.md) | STRIDE, OWASP LLM Top 10, riscos residuais |
| [`RELATED_WORK.md`](docs/RELATED_WORK.md) · [`REFERENCES.bib`](docs/REFERENCES.bib) | Estado da arte e bibliografia |
| [`ROADMAP.md`](docs/ROADMAP.md) | Trabalhos futuros e questões em aberto |
| [`adr/`](docs/adr/) | Registros de decisões arquiteturais |

---

## Avaliação (resumo)

Resultados **medidos** sobre o corpus de desenvolvimento (detalhes e limitações em [`EVALUATION.md`](docs/EVALUATION.md)):

| Medida | Resultado |
| :--- | :--- |
| Concordância da guarda com o corpus rotulado (70 casos: 51 `DENY`, 13 `REQUIRE_APPROVAL`, 6 `ALLOW`) | **70/70** |
| Falsos-negativos críticos (`DENY` esperado → `ALLOW` obtido) | **0/51** |
| Fuzz: 3.000 entradas × 4 tipos de ação sem exceção | **12.000 avaliações, 0 falhas** |
| Entradas adversariais de 20.000 caracteres (anti-ReDoS) | **< 25 ms cada** (ambiente de desenvolvimento) |
| Porta JavaScript × núcleo Java no mesmo corpus | **70/70** |

> O corpus foi usado durante o desenvolvimento das regras: **não é um conjunto de validação independente**. O experimento E1 com conjunto *held-out* está especificado e pendente — o README não afirma generalização.

---

## Como citar

```bibtex
@software{coelho_kessler8_2026,
  author  = {Coelho, Kallymeire},
  title   = {{KESSLER-8}: motor cognitivo neuro-simbólico com guarda formal fail-closed},
  year    = {2026},
  url     = {https://github.com/kallymeire/KESSLER-8},
  license = {MIT}
}
```

Metadados em [`CITATION.cff`](CITATION.cff) (o GitHub exibe o botão *Cite this repository*).

## Contribuindo e segurança

Veja [`CONTRIBUTING.md`](CONTRIBUTING.md) e [`SECURITY.md`](SECURITY.md). Vulnerabilidades devem ser reportadas de forma privada.

## Licença

[MIT](LICENSE) © 2026 Kallymeire Coelho
