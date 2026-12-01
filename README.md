<div align="center">

### Motor cognitivo neuro-simbólico em Java/Spring Boot que orquestra 8 paradigmas de IA (MoE, SLM, LLM, LCM, MLM, SAM, VLM e LAM), validando ações autônomas por regras formais antes da execução.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![license](https://img.shields.io/badge/licença-MIT-3b82f6?style=flat-square)](LICENSE)
[![guarda](https://img.shields.io/badge/regras-Guarda%20Simbólica-10b981?style=flat-square)](#guarda-neuro-simbólica)
[![arquitetura](https://img.shields.io/badge/especialistas-8%20Paradigmas%20IA-ec4899?style=flat-square)](#arquitetura-dos-8-especialistas)

[▶ **Ver o painel ao vivo**](https://kallymeire.github.io/KESSLER-8/) · [Por que existe](#por-que-existe) · [Como funciona](#como-funciona) · [Arquitetura](#arquitetura-dos-8-especialistas) · [API](#api-rest)

<br>

<a href="https://kallymeire.github.io/KESSLER-8/">
  <img src="docs/hero.svg" alt="Campo Neural Interativo KESSLER-8" width="100%">
</a>

</div>

---

## Por que existe

Sistemas de IA tradicionais dependem de um único modelo monolítico para tudo — gerando alto custo de tokens, latência elevada em tarefas simples e risco de executar ações destrutivas sem verificação formal. O **KESSLER-8** separa percepção visual, memória conceitual, roteamento dinâmico e guarda determinística sob um núcleo tipado em **Java 21 + Spring Boot**.

---

## Como funciona

1. **Triagem & Gating (`MoE`):** avalia a complexidade e a modalidade da entrada para acionar apenas os especialistas necessários.
2. **Processamento Multimodal & Conceitual (`SAM`, `VLM`, `LCM`, `MLM`, `SLM`, `LLM`):** executa visão espacial, compressão semântica e raciocínio rápido ou profundo conforme a demanda.
3. **Guarda Neuro-Simbólica (`LAM` + Regras Formais):** intercepta ações críticas (`SQL`, `PAGAMENTO`, `HTTP`, `SCRIPT`) e bloqueia qualquer execução que viole as restrições de segurança.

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

---

## API REST

* `POST /api/v1/cognitive/execute` — Envia um prompt ao motor cognitivo, retorna os especialistas ativados e o veredito da guarda neuro-simbólica.
* `GET /api/v1/cognitive/health` — Verifica o status do kernel Java/Spring Boot.
