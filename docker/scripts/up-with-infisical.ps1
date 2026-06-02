param(
  [Parameter(ValueFromRemainingArguments = $true)]
  [string[]] $RemainingArguments
)
$ErrorActionPreference = 'Stop'

$dockerDir = Resolve-Path (Join-Path $PSScriptRoot '..')
$repoRoot = Resolve-Path (Join-Path $PSScriptRoot '..\..')
$envFile = Join-Path $dockerDir 'infisical.run.env'

if (Test-Path $envFile) {
  Get-Content $envFile | Where-Object { $_ -notmatch '^\s*#' -and $_ -match '=' } | ForEach-Object {
    $parts = $_ -split '=', 2
    if ($parts.Count -eq 2) {
      Set-Item -Path ('env:' + $parts[0].Trim()) -Value $parts[1].Trim()
    }
  }
}

if (-not $env:INFISICAL_ENV) {
  $env:INFISICAL_ENV = 'dev'
}
if (-not $env:INFISICAL_SECRET_PATH) {
  $env:INFISICAL_SECRET_PATH = '/microrm/docker'
}

Set-Location $repoRoot

$runCompose = Join-Path $PSScriptRoot 'run-compose.ps1'
& infisical run --env $env:INFISICAL_ENV --path $env:INFISICAL_SECRET_PATH -- pwsh -NoProfile -File $runCompose @RemainingArguments
