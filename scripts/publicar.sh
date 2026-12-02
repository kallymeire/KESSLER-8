#!/usr/bin/env bash
# Publica as alterações no GitHub (Linux/macOS/Git Bash). Execute na raiz do repositório:
#   bash scripts/publicar.sh ["mensagem do commit"]
set -euo pipefail
export GIT_EDITOR=true   # impede o Vim de abrir durante rebase/merge

MSG="${1:-feat: KESSLER-8 v1.0 - guarda formal, painel holografico e documentacao de pesquisa}"
BRANCH="$(git branch --show-current)"
[ -n "$BRANCH" ] || { echo "Sem branch ativa. Rode: git switch main"; exit 1; }

echo "1/4 Sincronizando (pull --rebase) em $BRANCH..."
git pull --rebase --autostash origin "$BRANCH"

echo "2/4 Adicionando arquivos..."
git add -A
git status --short

if git diff --cached --quiet; then echo "Nada novo para commitar."; exit 0; fi

echo "3/4 Commit..."
git commit -m "$MSG"

echo "4/4 Push..."
git push origin "$BRANCH"

echo "Pronto! Ative o painel em Settings > Pages > Branch $BRANCH / pasta /docs"
