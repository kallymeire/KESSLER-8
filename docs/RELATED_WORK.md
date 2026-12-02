# Trabalhos Relacionados

> As citações usam chaves de [`REFERENCES.bib`](REFERENCES.bib). Antes de submeter qualquer texto acadêmico, **confira cada entrada** (título, ano, venue, identificador) na fonte original — este arquivo foi redigido para orientar a leitura, não para substituí-la.

## 1. Misturas de especialistas e roteamento condicional

*Mixture of Experts* esparsa foi popularizada em redes profundas por Shazeer et al. (2017), com um *gating* aprendido que seleciona poucos especialistas por entrada, e escalada em Transformers por Fedus et al. (2022, *Switch Transformers*). Nesses trabalhos o roteador é **intra-modelo** e **treinado conjuntamente**. Em nível de **sistema**, abordagens de cascata e roteamento entre modelos — *FrugalGPT* (Chen et al., 2023) e *RouteLLM* (Ong et al., 2024) — escolhem qual LLM atender cada consulta para reduzir custo.

**Posição do KESSLER-8.** Opera no nível de sistema (entre paradigmas heterogêneos, não só entre LLMs) e adota um gating **interpretável e sem treino** (ADR-0002), trocando potencial de acurácia por auditabilidade e reprodutibilidade. A calibração contra julgamento humano é o experimento E2.

## 2. Processamento dual e papel dos paradigmas

A divisão SLM (rápido/barato) × LLM (deliberativo) ecoa a metáfora de Sistema 1/Sistema 2 (Kahneman, 2011) — usada aqui como **heurística de projeto**, não como afirmação sobre cognição de modelos. Os demais especialistas correspondem a famílias estabelecidas: representações bidirecionais mascaradas (Devlin et al., 2019, BERT), aprendizado visão-linguagem contrastivo (Radford et al., 2021, CLIP, como representante de VLM), segmentação promptable (Kirillov et al., 2023, SAM), modelagem de linguagem em espaço de conceitos/sentenças (Barrault et al., 2024, *Large Concept Models*) e modelos orientados a ação (Wang et al., 2024, levantamento sobre *Large Action Models*).

## 3. Neuro-simbólico

Garcez & Lamb (2023) e Kautz (2022) discutem taxonomias e perspectivas de integração entre aprendizado conexionista e raciocínio simbólico. O KESSLER-8 situa-se no padrão **"neural propõe, simbólico dispõe"**: um componente neural (LAM) *propõe* ações e um componente simbólico determinístico *autoriza*. A contribuição não é um novo método de aprendizado, mas **propriedades demonstráveis da camada simbólica** (P1–P6) e sua independência do componente neural (P3).

## 4. Agentes, uso de ferramentas e agência

*ReAct* (Yao et al., 2023) e *Toolformer* (Schick et al., 2023) mostram LLMs intercalando raciocínio e chamadas de ferramentas. Isso amplia a **superfície de agência** e motiva a camada de contenção deste projeto: a ferramenta nunca é invocada sem veredito da guarda.

## 5. Segurança de aplicações com LLM

Perez & Ribeiro (2022) caracterizam ataques de injeção de prompt; Greshake et al. (2023) mostram a **injeção indireta** via conteúdo recuperado por aplicações integradas — por isso o KESSLER-8 não depende de "limpar" a entrada e sim de **validar a saída acionável**. O OWASP mantém uma lista de riscos de aplicações com LLM (*Excessive Agency* entre eles); o mapeamento está em [THREAT_MODEL §4](THREAT_MODEL.md).

## 6. Monitores de referência e políticas aplicáveis

Anderson (1972) formulou o *reference monitor* (mediação completa, inviolável, verificável). Saltzer & Schroeder (1975) estabeleceram princípios de projeto que a guarda segue explicitamente: **padrões à prova de falha** (*fail-safe defaults* → default-deny), **mediação completa** (toda ação), **privilégio mínimo** e **economia de mecanismo**. Schneider (2000) caracteriza quais políticas são aplicáveis por monitores de execução (segurança em sentido de *safety properties*) — o enquadramento adequado para "bloquear antes de executar".

## 7. Lacuna e contribuição

| Eixo | Literatura | O que este trabalho adiciona |
| :--- | :--- | :--- |
| Roteamento | MoE/cascatas entre LLMs | Gating interpretável entre *paradigmas* heterogêneos, com **independência da guarda** como invariante |
| Segurança de agentes | Taxonomias de ataque; listas de risco | **Especificação formal executável** de uma guarda fail-closed, com verificação por corpus, fuzz e prova de propriedades |
| Neuro-simbólico | Taxonomias, arquiteturas | Prova de que a camada simbólica é **monotônica, fail-closed e independente** da neural, incluindo a correção de P2 na fronteira do default-deny |

Limites de generalização e comparação empírica com *guardrails* existentes (filtros de entrada/saída baseados em modelos, políticas declarativas) permanecem como trabalho futuro ([ROADMAP](ROADMAP.md)).
