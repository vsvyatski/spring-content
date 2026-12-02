#Requires -Version 7.0
<#
.SYNOPSIS
  Mirror getting-started module POMs into documentation snippets (0.1.0-SNAPSHOT, SemVer).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$outRoot = Join-Path $repoRoot 'documentation\docs\snippets\getting-started'
New-Item -ItemType Directory -Force -Path $outRoot | Out-Null

$modules = @(
    'spring-content-fs/complete'
    'spring-content-rest/complete'
    'spring-content-with-renditions/complete'
    'spring-content-with-versions/complete'
    'spring-content-with-rbac/complete'
    'spring-content-with-fulltext/complete'
    'spring-content-with-encryption/complete'
    'spring-content-with-cmis/complete'
)

$base = 'https://raw.githubusercontent.com/paulcwarren/spring-content-gettingstarted/main'

foreach ($module in $modules) {
    $name = ($module -split '/')[0]
    $url = "$base/$module/pom.xml"
    $dest = Join-Path $outRoot "$name-pom.xml"
    $xml = (Invoke-WebRequest -UseBasicParsing -Uri $url).Content
    $xml = $xml -replace '0\.0\.1-SNAPSHOT', '0.1.0-SNAPSHOT'
    $xml = $xml -replace '0\.0\.1</version>', '0.1.0</version>'
    Set-Content -LiteralPath $dest -Value $xml -Encoding utf8 -NoNewline
    Write-Host "Wrote $dest"
}