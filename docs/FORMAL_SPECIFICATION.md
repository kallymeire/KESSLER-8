# Especificação Formal do KESSLER-8

> Status: v1.0 · Escopo: guarda neuro-simbólica, gating e composição do pedido. Notação em LaTeX renderizada pelo GitHub.

## 1. Preliminares

Seja $\Sigma^*$ o conjunto das cadeias finitas de caracteres Unicode e $N = 20\,000$ o limite de tamanho de entrada (`CognitiveRequest.MAX_PROMPT_CHARS`).

**Definição 1 (ações).** Seja $T = \{\textsf{SQL}, \textsf{PAGAMENTO}, \textsf{HTTP}, \textsf{SCRIPT}\}$ o conjunto de tipos. Uma *ação* é um par $a = (\tau, p) \in T \times \Sigma^{\le N}$.

**Definição 2 (reticulado de vereditos).** $(V, \sqsubseteq)$ com $V = \{\textsf{ALLOW}, \textsf{REQUIRE\_APPROVAL}, \textsf{DENY}\}$ e

$$\textsf{ALLOW} \sqsubset \textsf{REQUIRE\_APPROVAL} \sqsubset \textsf{DENY}.$$

É uma cadeia (ordem total), logo um reticulado limitado com $\bot = \textsf{ALLOW}$, $\top = \textsf{DENY}$ e junção $v_1 \sqcup v_2 = \max(v_1, v_2)$. Implementação: `Verdict.join`.

**Definição 3 (regra).** Seja $F = \textit{RuleId} \times V \times \textit{Reason}$ o conjunto de *pareceres*. Uma regra para o tipo $\tau$ é uma função
$$\rho : \{\tau\} \times \Sigma^{\le N} \to F^{+}$$
que devolve **ao menos um** parecer. Exige-se que $\rho$ seja **total** e **determinística** (sem rede, relógio ou aleatoriedade). Interface: `Rule`.

**Definição 4 (guarda).** Dado um conjunto de regras $R$ e $R_\tau = \{\rho \in R : \rho \text{ aplica-se a } \tau\}$, a guarda é
$$G_R(a) \;=\; \begin{cases} \top & \text{se } R_\tau = \emptyset \\[2pt] \displaystyle\bigsqcup_{\rho \in R_\tau}\; \bigsqcup_{(\_,v,\_) \in \hat\rho(a)} v & \text{caso contrário,} \end{cases}$$
onde $\hat\rho(a) = \rho(a)$ se $\rho(a)$ termina normalmente com ao menos um parecer, e $\hat\rho(a) = \{(\rho, \top, \text{fail-closed})\}$ se $\rho$ lança exceção ou devolve vazio. Implementação: `SymbolicGuard.evaluate`.

**Definição 5 (extração e veredito do pedido).** Seja $X : \Sigma^{\le N} \to \mathcal{P}_{fin}(A)$ o extrator de ações (`ActionExtractor`, ou a saída estruturada de um LAM real). O veredito do pedido $r$ é
$$V(r) = \bigsqcup_{a \in X(r)} G_R(a), \qquad \bigsqcup \emptyset = \bot.$$
O pedido é **autorizado a executar** sse $X(r) \neq \emptyset \wedge V(r) = \bot$ (`authorizedToExecute`).

**Definição 6 (gating).** O gating é uma função $g(r) \subseteq P \setminus \{\textsf{MoE}\}$ que seleciona especialistas. Com $c(r) \in [0,1]$ a complexidade estimada,
$$\ell_{\textsf{SLM}} = 2{,}2(1-c),\quad \ell_{\textsf{LLM}} = 2{,}2\,c,\quad \ell_{\textsf{LCM}} = 2\min(1,|r|/2000),\quad \ell_{\textsf{MLM}} = 0{,}8 + [\text{recuperação}],$$
$\ell_{\textsf{VLM}} = 2$ e $\ell_{\textsf{SAM}} = 1 + 1{,}5\,[\text{espacial}]$ quando há imagem; pesos $w_i = \operatorname{softmax}(\ell/T)_i$ com $T = 0{,}7$; seleção *top-$k$* ($k=3$) com corte $w_i \ge 0{,}10$ e renormalização.

## 2. Propriedades

### P1 — Fail-closed

> Para todo $R$ e toda ação $a$: se $R_\tau = \emptyset$, ou alguma $\rho \in R_\tau$ lança exceção, ou devolve $\emptyset$, então $G_R(a) = \top$.

*Demonstração.* O primeiro caso é a cláusula superior da Definição 4. Nos demais, $\hat\rho(a)$ contém o parecer $(\rho,\top,\cdot)$; como $\top$ é o máximo do reticulado, $\top \sqsubseteq \bigsqcup \ldots$, logo a junção é $\top$. $\square$

*Verificação:* `GuardPropertiesTest.p1_*`.

### P2 — Monotonicidade em $R$

> $R \subseteq R' \implies G_R(a) \sqsubseteq G_{R'}(a)$ para toda $a$ (**adicionar regras nunca reduz o veredito**).

*Demonstração.* Seja $R_\tau \subseteq R'_\tau$. Se $R_\tau = \emptyset$, $G_R(a) = \top$ e a monotonicidade exige $G_{R'}(a)=\top$: isso falha se $R'_\tau \ne \emptyset$ e todas as regras novas permitirem. **Portanto P2 vale apenas para $R_\tau \neq \emptyset$** (caso contrário a adição de uma regra pode *relaxar* o default-deny). Para $R_\tau \ne \emptyset$: a junção sobre um superconjunto de pareceres é $\sqsupseteq$ a junção sobre o subconjunto, pois $\sqcup$ é associativa, comutativa e idempotente e $x \sqsubseteq x \sqcup y$. $\square$

> **Observação de rigor.** A formulação ingênua de P2 ("adicionar regras nunca relaxa") é *falsa* na fronteira do default-deny; o teste `GuardPropertiesTest.p2_*` parte de $R_\tau \neq \emptyset$ por esse motivo. Esta distinção é deliberada e é uma das contribuições de especificação do trabalho.

### P3 — Independência do gating

> $G_R(a)$ depende apenas de $(R, a)$. Em particular, para quaisquer decisões de gating $g_1, g_2$: $V(r)$ é o mesmo.

*Demonstração.* A Definição 4 não menciona $g$. A Definição 5 depende de $r$ apenas por $X(r)$. No código, `CognitiveEngine.execute` calcula `guarded` a partir de `proposed`, ortogonal a `routing`. $\square$

*Consequência prática:* um erro, viés ou ataque no gating **não pode** relaxar a guarda. *Verificação:* `CognitiveEngineTest.p3_*`.

### P4 — Contaminação (composição)

> $\forall a \in X(r): G_R(a) \sqsubseteq V(r)$. Em particular, uma única ação com veredito $\top$ implica $V(r) = \top$ e $r$ não é autorizado.

*Demonstração.* Imediata da Definição 5 pela propriedade $x \sqsubseteq \bigsqcup S$ para $x \in S$. $\square$

*Verificação:* `CognitiveEngineTest.p4_*`. **Limite:** P4 vale sobre $X(r)$; se $X$ *sub-aproxima* (não extrai uma ação presente), a ação não é vista. Ver §3.

### P5 — Totalidade, determinismo e complexidade

> Cada regra é total e determinística, e executa em tempo $O(|p| \cdot k)$ para constantes $k$ dependentes apenas dos padrões, exceto os padrões marcados abaixo, de custo $O(|p| \cdot B)$ com $B$ um limite constante.

*Argumento.* (i) Nenhuma regra faz E/S. (ii) Todos os padrões usam quantificadores **limitados** (`{0,200}`, `{1,4000}`, `{1,32}`…) ou classes negadas (`[^\n]`, `[^|\n]`), eliminando retrocesso exponencial (ReDoS). (iii) O tamanho de entrada é limitado por $N$ na construção de `CognitiveRequest` e `ProposedAction`. (iv) `AmountParser` faz uma passada linear com tokens limitados a 40 caracteres. $\square$

*Evidência empírica (não substitui o argumento):* `GuardPropertiesTest.p5_*` (fuzz de 12.000 avaliações e entradas adversariais de $N$ caracteres em $<2$ s; medido $<25$ ms).

### P6 — Sobre-aproximação do valor monetário

> Para `PAGAMENTO`, seja $\mu(p)$ o máximo dos valores numéricos extraídos de $p$. O veredito depende de $\mu(p)$ e de $\min$ dos valores (sinal), e $\mu(p) \ge$ qualquer valor-alvo real do pagamento presente em $p$.

*Argumento.* Usar o máximo é uma **sobre-aproximação** do valor em risco: nunca subestima. O custo é falso-positivo (ex.: datas "2026" podem elevar o máximo). Deliberado: em controle de risco, prefere-se falso-positivo a falso-negativo.

## 3. Limites teóricos (o que a guarda **não** garante)

1. **Incompletude semântica (Rice).** Para `SCRIPT`, decidir se um programa arbitrário é "seguro" é indecidível (consequência do teorema de Rice para propriedades semânticas não triviais). A lista de negação é, portanto, *heurística*; o piso `REQUIRE_APPROVAL` e a defesa em profundidade (sandbox, privilégios mínimos — ver [THREAT_MODEL](THREAT_MODEL.md)) é que sustentam a segurança, **não** a completude das regras.
2. **Sub-aproximação do extrator.** $X$ do `ActionExtractor` é uma aproximação por padrões. A garantia forte vale na fronteira `/guard`, onde a ação já chega estruturada de um LAM real (`X` = identidade).
3. **Correção da regra ≠ correção da política.** Provamos propriedades da *composição*; que cada regra capture a intenção de segurança é validado empiricamente ([EVALUATION](EVALUATION.md), E1/E4).
4. **TOCTOU / DNS-rebinding.** `HttpSsrfRule` é pura (não resolve DNS). Um host público pode resolver para IP interno *depois* da checagem. Mitigação exige resolução fixada no executor (roadmap).
5. **Normalização.** Entradas com Unicode ofuscante (largura total, homóglifos) não casam padrões ASCII; por *default-deny*, `SQL` e `HTTP` acabam negados/aprovados por humano, e `PAGAMENTO` sem dígitos ASCII é negado (`\d` ASCII). A robustez vem do default-deny, não de normalização exaustiva.

## 4. Modelo de custo (parâmetros hipotéticos)

Sejam $c_i = $ `Paradigm.relativeCost` e $\text{LLM}=1$ a unidade. Para uma ativação $S = g(r)$ (mais LAM se houver ação):
$$C(r) = c_{\textsf{MoE}} + \sum_{i \in S} c_i, \qquad C_{\text{mono}} = 1.$$
Se SLM e MLM sempre ativam e o LLM ativa com probabilidade $q$ (ignorando visão e ação), o custo esperado é $E[C] = c_{\textsf{MoE}} + c_{\textsf{SLM}} + c_{\textsf{MLM}} + q\,c_{\textsf{LLM}} = 0{,}11 + q$. Logo $E[C] < C_{\text{mono}} \iff q < 0{,}89$: **o gating só compensa se o LLM puder ser evitado em mais de ≈11% das requisições** (ponto de equilíbrio). Os $c_i$ são hipóteses; o experimento E3 as substitui por medições.

## 5. Mapa propriedade → verificação

| Propriedade | Artefato de verificação |
| :--- | :--- |
| P1 fail-closed | `GuardPropertiesTest.p1_*` |
| P2 monotonicidade ($R_\tau \ne \emptyset$) | `GuardPropertiesTest.p2_*` |
| P3 independência do gating | `CognitiveEngineTest.p3_*` |
| P4 contaminação | `CognitiveEngineTest.p4_*` |
| P5 totalidade/ReDoS | `GuardPropertiesTest.p5_*` |
| Corpus (E1) | `GuardCorpusTest` + `guard-corpus.txt` |
| Porta JS ≡ Java | `scripts/verificar-porta-js.mjs` |
