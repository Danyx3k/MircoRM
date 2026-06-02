param(
  [Parameter(ValueFromRemainingArguments = $true)]
  [string[]] $RemainingArguments
)
$ErrorActionPreference = 'Stop'
$dockerDir = Resolve-Path (Join-Path $PSScriptRoot '..')
Set-Location $dockerDir

# Misma lógica que Auth0IssuerFromDomainEnvironmentPostProcessor (Compose no concatena issuer).
if (-not [string]::IsNullOrWhiteSpace($env:AUTH0_DOMAIN) -and [string]::IsNullOrWhiteSpace($env:AUTH0_ISSUER_URI)) {
  $d = $env:AUTH0_DOMAIN.Trim()
  if ($d -match '^\s*https?://') {
    if ($d.EndsWith('/')) {
      $env:AUTH0_ISSUER_URI = $d
    } else {
      $env:AUTH0_ISSUER_URI = "$d/"
    }
  }
  else {
    $env:AUTH0_ISSUER_URI = 'https://' + $d.TrimStart('/') + '/'
  }
}

& docker compose @RemainingArguments
