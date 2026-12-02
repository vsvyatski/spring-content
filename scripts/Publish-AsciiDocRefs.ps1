#Requires -Version 7.0
param(
    [string] $BuildType = 'snapshot/main'
)
<#
.SYNOPSIS
  Generate AsciiDoc reference HTML into documentation/site/refs/ (Maven -P docs).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$env:BUILD_TYPE = $BuildType
$generated = Join-Path $repoRoot 'target\generated-docs\refs'
$refsDir = Join-Path $repoRoot 'documentation\site\refs'

Push-Location $repoRoot
try {
    & .\mvnw.cmd -B -P docs generate-resources '-DskipTests=true' '-Dmaven.javadoc.skip=true'
} finally {
    Pop-Location
}

if (-not (Test-Path $generated) -or -not (Get-ChildItem $generated -ErrorAction SilentlyContinue)) {
    throw "No output under $generated"
}

New-Item -ItemType Directory -Force -Path $refsDir | Out-Null
Copy-Item (Join-Path $generated '*') $refsDir -Recurse -Force
& (Join-Path $PSScriptRoot 'Prune-LegacyDocumentationRefs.ps1') -RefsRoot $refsDir
Write-Host "Refs published to $refsDir (BUILD_TYPE=$BuildType)"