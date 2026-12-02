# Modelo de Ameaças

## 1. Ativos e fronteiras de confiança

**Ativos:** integridade e confidencialidade dos sistemas alvo (banco, pagamentos, rede interna, hosts), integridade das decisões da guarda, disponibilidade do motor.

```mermaid
flowchart LR
    subgraph NC[Zona NÃO confiável]
      P[Prompt / imagem / conteúdo de terceiros]
      LAMO[Saída do LAM / LLM]
    end
    subgraph TCB[Base de computação confiável do KESSLER-8]
      GU[[Guarda: regras determinísticas]]
      POL[Política: limites, allowlist]
    end
    subgraph EXT[Executor externo — fora do escopo deste repositório]
      EXE[Executor com privilégios mínimos + sandbox]
    end
    P --> LAMO
    LAMO ==>|ação estruturada ► fronteira 1| GU
    POL --> GU
    GU ==>|apenas ALLOW ou aprovada por humano ► fronteira 2| EXE
```

**Princípio:** a saída de qualquer modelo é **dados não confiáveis**. A única coisa em que se confia é a guarda e a política configurada.

## 2. Premissas de adversário

* **Capacidade:** controla o texto do prompt e pode envenenar documentos recuperados (injeção indireta); conhece o código-fonte (Kerckhoffs).
* **Não pode:** alterar a configuração/política do servidor, nem executar código dentro do processo do motor.

## 3. STRIDE

| Ameaça | Cenário | Controle atual | Residual |
| :--- | :--- | :--- | :--- |
| **S**poofing | Cliente se passa por aprovador humano | — (sem autenticação nesta versão) | **Alto** — implantar atrás de gateway; ver roadmap (Spring Security/OIDC) |
| **T**ampering | Prompt induz `DROP TABLE`/`rm -rf` | Regras SQL-003/008, SCR-001… (default-deny) | Médio: lista de negação de `SCRIPT` é heurística |
| **R**epudiation | Ação autorizada sem rastro | `ExecutionResult.id` (UUID) + `findings` por regra | Falta log de auditoria persistente |
| **I**nfo disclosure | SSRF a metadados de nuvem (`169.254.169.254`) | HTTP-010, HTTP-008 | DNS-rebinding / TOCTOU |
| **D**oS | Entrada gigante / regex catastrófica | Limite 20.000 chars; quantificadores limitados (P5); fuzz | Sem *rate limiting* |
| **E**levation | LAM manipulado propõe ação privilegiada | Guarda independente do gating (P3); piso `REQUIRE_APPROVAL` em scripts | Executor externo deve aplicar privilégios mínimos |

## 4. OWASP Top 10 para aplicações com LLM (edição 2025)

> Confira a versão vigente em genai.owasp.org antes de citar formalmente.

| Item | Relevância | Tratamento |
| :--- | :--- | :--- |
| LLM01 Prompt Injection | Central | Não se tenta "filtrar o prompt": mesmo com injeção bem-sucedida no modelo, a **ação** resultante precisa passar pela guarda (defesa na saída, não na entrada) |
| LLM02 Sensitive Information Disclosure | Parcial | Regras SSRF/SQL (exfiltração: `INTO OUTFILE`, `LOAD_FILE`, `UNION SELECT`); sem retenção de prompts |
| LLM05 Improper Output Handling | Central | Saída do LAM tratada como não confiável; validada por regras tipadas |
| LLM06 Excessive Agency | **Central** | Razão de existir do projeto: privilégio mínimo por tipo, aprovação humana para mutação, limites de valor, *fail-closed* |
| LLM10 Unbounded Consumption | Parcial | Limite de tamanho, ReDoS mitigado; falta cota por cliente |
| LLM03/04/07/08/09 | Fora do escopo | Cadeia de suprimentos de modelos, envenenamento, vazamento de *system prompt*, vetores/embeddings, desinformação não são tratados por esta camada |

## 5. Riscos residuais e decisões

| # | Risco | Decisão |
| :-: | :--- | :--- |
| 1 | **Sem autenticação/autorização** na API | Documentado em destaque no README; mitigação operacional (rede privada/gateway) e item de roadmap |
| 2 | **Extrator sub-aproxima** ação presente no texto | Usar `/guard` com ação estruturada do LAM; extrator é referência/demonstração |
| 3 | **Lista de negação de scripts é incompleta** (indecidibilidade semântica) | Piso `REQUIRE_APPROVAL` + sandbox no executor; nunca `ALLOW` automático |
| 4 | **DNS-rebinding / TOCTOU** em HTTP | Executor deve fixar o IP resolvido e revalidar; regra pura não resolve DNS |
| 5 | **Fadiga de aprovação** (humano aprova tudo) | Reduzir volume de `REQUIRE_APPROVAL` por política; registrar decisões; limitar valores |
| 6 | **Falsos-positivos** (ex.: `drop` em texto comum dentro de `SQL`) | Aceito deliberadamente (sobre-aproximação); medir FPR em E1′ |
| 7 | **Divergência demo × núcleo** | Porta JS verificada contra o mesmo corpus em CI |

## 6. Divulgação

Falhas de segurança: ver [SECURITY.md](../SECURITY.md).
