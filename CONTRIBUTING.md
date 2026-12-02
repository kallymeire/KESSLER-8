# Contribuindo com o KESSLER-8

Obrigada por querer ajudar! Este projeto prioriza **rigor**: toda mudança na guarda precisa de teste e, quando altera comportamento, de linhas no corpus.

## Ambiente

* JDK 21 e Maven 3.9+; Node 20+ (apenas para `scripts/verificar-porta-js.mjs`).
* `mvn -B verify` deve passar antes de abrir PR.

## Regras de ouro para mexer na guarda

1. **Nunca relaxe um `DENY` sem justificar** no PR e sem caso de corpus que documente o novo comportamento.
2. Regras são **puras e totais**: sem E/S, sem estado, sem aleatoriedade; devolvem ≥ 1 parecer.
3. Regex com **quantificadores limitados** (`{0,200}`, `[^\n]`) — nada de `.*` aninhado (ReDoS).
4. Mudou uma regra? Atualize **também** `docs/assets/kessler-core.js` e rode `node scripts/verificar-porta-js.mjs`.
5. Novo tipo de ação sem regra é **negado por padrão** — mantenha assim.

## Fluxo

1. Crie um *fork* e uma branch `feat/…` ou `fix/…`.
2. Escreva o teste (ou a linha do corpus `TIPO => VEREDITO => payload`) **antes** da correção.
3. Commits no estilo *Conventional Commits* (`feat:`, `fix:`, `docs:`, `test:`).
4. Abra o PR preenchendo o *template*.

## Estilo

* Java: registros imutáveis (`record`), validação na construção, sem `null` em API pública.
* Documentação em português; identificadores de código em inglês/português conforme o domínio já existente.
