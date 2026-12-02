## O que muda

<!-- Descreva em 2–3 linhas. -->

## Tipo

- [ ] Correção  - [ ] Funcionalidade  - [ ] Documentação  - [ ] Refatoração

## Checklist (obrigatório se tocar na guarda)

- [ ] `mvn -B verify` passa
- [ ] Adicionei teste e/ou linhas ao `guard-corpus.txt`
- [ ] **Não relaxei nenhum `DENY`** (ou expliquei por quê abaixo)
- [ ] Atualizei `docs/assets/kessler-core.js` e `node scripts/verificar-porta-js.mjs` passa
- [ ] Regex novas usam quantificadores limitados (sem risco de ReDoS)
- [ ] Atualizei docs/CHANGELOG quando aplicável

## Justificativa de segurança

<!-- Obrigatório se alterou vereditos. -->
