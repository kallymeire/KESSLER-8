# Publica as alterações no GitHub. Execute na RAIZ do repositório clonado (terminal do VS Code, PowerShell):
#   .\scripts\publicar.ps1
#   .\scripts\publicar.ps1 -Mensagem "docs: ajusta README"
param(
    [string]$Mensagem = "feat: KESSLER-8 v1.0 - guarda formal, painel holografico e documentacao de pesquisa"
)

$ErrorActionPreference = "Stop"
$env:GIT_EDITOR = "true"   # impede o Vim de abrir durante rebase/merge

git rev-parse --is-inside-work-tree | Out-Null
$branch = (git branch --show-current).Trim()
if (-not $branch) { throw "Sem branch ativa (HEAD solto). Rode: git switch main" }
Write-Host "Branch: $branch" -ForegroundColor Cyan

Write-Host "1/4 Sincronizando com o GitHub (pull --rebase)..." -ForegroundColor Cyan
git pull --rebase --autostash origin $branch

Write-Host "2/4 Adicionando arquivos..." -ForegroundColor Cyan
git add -A
git status --short

git diff --cached --quiet
if ($LASTEXITCODE -eq 0) { Write-Host "Nada novo para commitar." -ForegroundColor Yellow; exit 0 }

Write-Host "3/4 Commit..." -ForegroundColor Cyan
git commit -m $Mensagem

Write-Host "4/4 Push..." -ForegroundColor Cyan
git push origin $branch

Write-Host "`nPronto! Ative o painel em: Settings > Pages > Branch '$branch' / pasta '/docs'." -ForegroundColor Green
Write-Host "Painel: https://kallymeire.github.io/KESSLER-8/" -ForegroundColor Green
