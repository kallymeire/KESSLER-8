# KESSLER-8

**Motor cognitivo neuro-simbólico em Java/Spring Boot que orquestra 8 paradigmas de IA (MoE, SLM, LLM, LCM, MLM, SAM, VLM e LAM).**

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Telemetry-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-9b7bff?style=for-the-badge)](LICENSE)

> **Painel interativo:** [Ver o painel ao vivo](https://kallymeire.github.io/KESSLER-8/)

---

## Visão Geral da Arquitetura

O **KESSLER-8** organiza oito paradigmas especializados de Inteligência Artificial sob um núcleo de controle tipado em **Java (Spring Boot)**, combinando roteamento dinâmico para economia de tokens, percepção espacial/multimodal, memória conceitual e guarda formal antes da execução de ações.

| Paradigma | Nome Completo | Papel no KESSLER-8 |
| :--- | :--- | :--- |
| **MoE** | *Mixture of Experts* | Gating network e roteamento dinâmico conforme complexidade e modalidade |
| **SLM** | *Small Language Model* | Pensamento rápido e local (Sistema 1) para tarefas leves e de baixa latência |
| **LLM** | *Large Language Model* | Raciocínio profundo (Sistema 2) para análise e síntese multi-etapa |
| **LCM** | *Large Concept Model* | Organização e compressão de contexto em unidades conceituais |
| **MLM** | *Masked Language Model* | Representação bidirecional para consistência, intenção e recuperação semântica |
| **SAM** | *Segment Anything Model* | Segmentação espacial precisa de objetos e anomalias visuais |
| **VLM** | *Vision-Language Model* | Interpretação conjunta de cenas, recortes visuais e texto |
| **LAM** | *Large Action Model* | Proposição e execução de ações filtradas pela guarda neuro-simbólica |

---

## Guarda Neuro-Simbólica

Antes de qualquer ação externa (`SQL`, `PAGAMENTO`, `HTTP`, `SCRIPT`, `TICKET`) ser executada pelo **LAM**, o núcleo avalia regras formais determinísticas:

* Bloqueio de mutações destrutivas sem token de autorização explícito.
* Exigência de dupla aprovação acima do limite financeiro configurado.
* Restrição de destinos externos de rede.
* Interceptação quando há contradição com a memória conceitual ou baixa confiança de roteamento.

---

## Estrutura do Repositório

* `src/main/java/com/kessler8/core/` — Núcleo cognitivo, roteamento e contratos em Java.
* `docs/index.html` — Painel neural interativo com simulação de gating, visão, regras e Red Team.
* `pom.xml` — Configuração Maven do projeto Java/Spring Boot.
