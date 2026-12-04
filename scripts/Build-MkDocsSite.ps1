#Requires -Version 7.0
<#
.SYNOPSIS
  Build the MkDocs static site into documentation/site/ (local preview / CI input).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$mkdocsRoot = Join-Path $repoRoot 'documentation'
$siteDir = Join-Path $mkdocsRoot 'site'

if (-not (Get-Command mkdocs -ErrorAction SilentlyContinue)) {
    throw 'mkdocs not on PATH; install with: pip install -r documentation/requirements.txt'
}

$refsBackup = $null
$refsInSite = Join-Path $siteDir 'refs'
if (Test-Path $refsInSite) {
    $refsBackup = Join-Path $env:TEMP "spring-content-docs-refs-$(Get-Random)"
    Copy-Item $refsInSite $refsBackup -Recurse -Force
}

Push-Location $mkdocsRoot
try {
    mkdocs build --clean
    if ($LASTEXITCODE -ne 0) {
        throw "mkdocs build failed with exit code $LASTEXITCODE"
    }
} finally {
    Pop-Location
}

$generatedRefs = Join-Path $repoRoot 'target\generated-docs\refs'
if ($refsBackup) {
    Copy-Item $refsBackup (Join-Path $siteDir 'refs') -Recurse -Force
    Remove-Item $refsBackup -Recurse -Force
} elseif (Test-Path $generatedRefs) {
    Copy-Item $generatedRefs (Join-Path $siteDir 'refs') -Recurse -Force
}

$siteRefs = Join-Path $siteDir 'refs'
if (Test-Path $siteRefs) {
    & (Join-Path $PSScriptRoot 'Prune-LegacyDocumentationRefs.ps1') -RefsRoot $siteRefs
}

Write-Host "MkDocs site written to $siteDir"
Write-Host "Run Publish-AsciiDocRefs.ps1 before building if refs/ are missing; serve documentation/site to preview."