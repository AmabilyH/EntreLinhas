
param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("amabily","analy","fabio")]
    [string]$Pessoa
)

$repoPath = "$env:USERPROFILE\AndroidStudioProjects\EntreLinhas"

Set-Location $repoPath

switch ($Pessoa.ToLower()) {

    "amabily" {
        git config user.name "AmabilyH"
        git config user.email "ahs11@discente.ifpe.edu.br"
        git remote set-url origin "git@github-amabily:AmabilyH/EntreLinhas.git"
    }

    "analy" {
        git config user.name "Analy Samara Silva Santos"
        git config user.email "asss5@discente.ifpe.edu.br"
        git remote set-url origin "git@github-analy:AmabilyH/EntreLinhas.git"
    }

    "fabio" {
        git config user.name "Fabio Mateus de Moura Ferreira"
        git config user.email "fmmf1@discente.ifpe.edu.br"
        git remote set-url origin "git@github-fabio:AmabilyH/EntreLinhas.git"
    }
}

Write-Host ""
Write-Host "===================================" -ForegroundColor Cyan
Write-Host "Identidade Git alterada para: $Pessoa" -ForegroundColor Green
Write-Host "===================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Nome configurado:"
git config user.name

Write-Host ""
Write-Host "Email configurado:"
git config user.email

Write-Host ""
Write-Host "Repositorio:"
git remote -v
