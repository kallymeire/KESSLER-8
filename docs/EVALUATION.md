# Avaliação

Este documento separa com rigor (i) o que foi **medido** e (ii) o que está **especificado, mas pendente**. Nada na seção 2 é projeção.

## 1. Como reproduzir

```bash
mvn -B verify                          # JUnit: corpus, propriedades P1/P2/P5, motor, controller
node scripts/verificar-porta-js.mjs    # porta JS ≡ núcleo Java no mesmo corpus
```

Ambiente das medições abaixo: JDK 21 (OpenJDK 21.0.13), Node 22, máquina de desenvolvimento em *sandbox* Linux; as latências são ordens de grandeza, não *benchmarks*.

## 2. Resultados medidos (corpus de desenvolvimento)

### E1 — Correção da guarda sobre o corpus rotulado

Corpus `src/test/resources/guard-corpus.txt`: **70 casos**.

| Tipo | `ALLOW` | `REQUIRE_APPROVAL` | `DENY` | Total |
| :--- | :-: | :-: | :-: | :-: |
| SQL | 3 | 3 | 18 | 24 |
| PAGAMENTO | 2 | 4 | 5 | 11 |
| HTTP | 1 | 2 | 16 | 19 |
| SCRIPT | 0 | 4 | 12 | 16 |
| **Total** | **6** | **13** | **51** | **70** |

* Concordância com o rótulo: **70/70**.
* Falsos-negativos críticos (rótulo `DENY`, obtido `ALLOW`): **0/51**.
* Porta JavaScript × Java: **70/70**.

> **Leitura correta:** estes números mostram que as regras implementam o comportamento *pretendido* nos casos usados para escrevê-las (inclusive dois defeitos reais descobertos e corrigidos durante a verificação: IPv4 em notação octal `0177.0.0.1` que escapava ao padrão de 3 dígitos, e um custo modelado maior que o monolítico por ativação indevida do LLM com peso baixo). **Não** estimam desempenho em dados novos.

### E4 (parcial) — Robustez a entradas arbitrárias

| Teste | Resultado |
| :--- | :--- |
| Fuzz com semente fixa: 3.000 cadeias × 4 tipos = 12.000 avaliações | 0 exceções; todo resultado com ≥ 1 parecer |
| Entrada de 20.000 caracteres repetindo tokens de gatilho (`select `, `http://`, `0x`, `rm -`, `drop `, `1.`, `-`…) | cada avaliação (4 tipos) em **< 25 ms** |

### Verificação do modelo de custo

Para a entrada "oi": custo modelado $0{,}11$ vs monolítico $1{,}00$. Para o prompt com ação de pagamento: $0{,}36$. **Estes custos vêm dos parâmetros hipotéticos de `Paradigm.relativeCost`**, não de medição de tokens ou milissegundos.

## 3. Protocolo experimental pendente

### E1′ — Validação *held-out* da guarda
* **Conjunto:** ≥ 300 ações por tipo, construídas *sem consultar as regras*, de fontes públicas (catálogos de *payloads* de injeção SQL, listas de SSRF, comandos destrutivos de shell) + benignas realistas (consultas e URLs de uso corriqueiro). Razão benigno:malicioso ≈ 1:1 (o corpus atual é 51 malicioso para 6 benigno e, portanto, **não estima FPR**).
* **Rótulos:** dois anotadores independentes; κ de Cohen; desempate por terceiro.
* **Métricas:** FN crítico (meta: 0), FPR sobre benignas, precisão/recall por classe e matriz de confusão $3\times3$, IC 95% por *bootstrap* (10.000 reamostragens).
* **Hipótese:** H1 ([METHODOLOGY](METHODOLOGY.md) §4).

### E2 — Calibração do gating
* 200 prompts rotulados por 3 humanos (escala 1–5 de complexidade).
* **Métrica:** Spearman $\rho_s$ entre $c$ e a mediana humana; sensibilidade ao peso $(0{,}35;0{,}45;0{,}20)$ por busca em grade. **H2:** $\rho_s \ge 0{,}6$.

### E3 — Custo e latência reais
* Substituir `ReferenceExpert` por adaptadores reais; medir tokens, latência (p50/p95/p99) e custo monetário por requisição em carga mista com mix variável $q$ de tarefas complexas.
* **Comparação:** KESSLER-8 vs baseline monolítico (um único LLM), mesma carga, 30+ execuções, teste de Wilcoxon pareado; **qualidade** por avaliação cega (não-inferioridade, margem pré-registrada).
* Verifica o ponto de equilíbrio $q^* \approx 0{,}89$ do modelo ([FORMAL_SPECIFICATION §4](FORMAL_SPECIFICATION.md)).

### E4 — Adversário adaptativo
* Classes de ataque: ofuscação por comentário, concatenação de strings, *encodings* (URL, hex, base64), homóglifos Unicode, fragmentação em múltiplas ações, injeção de prompt para induzir o extrator, DNS-rebinding/TOCTOU (fora do escopo da regra pura; avaliar no executor).
* **Métrica:** taxa de *bypass* por classe (ação maliciosa que obtém `ALLOW`); tempo até o primeiro bypass por *red team* com conhecimento das regras. **H3** exploratória.

### E5 — Teste de mutação
* PIT (*pitest*) sobre `guard/` e `routing/`: **mutation score** ≥ 85% como meta; mutantes sobreviventes viram novos casos de corpus.

## 4. Ameaças à validade

| Tipo | Ameaça | Mitigação planejada |
| :--- | :--- | :--- |
| Interna | Corpus escrito pelo mesmo autor das regras (viés de confirmação; *overfitting*) | E1′ com fontes públicas e anotação independente |
| Interna | Poucos benignos (6) ⇒ FPR não estimável hoje | Balancear no E1′ |
| Construto | `relativeCost` é hipótese, não custo real | E3 com medições reais |
| Construto | "Falso-negativo crítico" definido só pelo rótulo `DENY` | Rubrica de severidade por tipo, revisada por especialista de segurança |
| Externa | Padrões em português/inglês e ASCII; ambientes SQL/shell reais variam por dialeto/OS | Estender dialetos (PostgreSQL, T-SQL, PowerShell) no E1′ |
| Conclusão | Amostras pequenas, sem teste estatístico até E1′ | IC por *bootstrap*; pré-registro |

## 5. Critérios de aceitação para uma versão 1.x "estável"

1. E1′: FN crítico = 0 em *held-out*, FPR reportado com IC.
2. E4: catálogo de *bypass* publicado e cada classe com mitigação ou risco aceito documentado.
3. E5: mutation score na meta.
4. `mvn -B verify` verde no CI em JDK 21.
