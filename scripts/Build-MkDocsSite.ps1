#Requires -Version 7.0
<#
.SYNOPSIS
  Build the MkDocs static site into docs/ (preserves docs/refs if present).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$mkdocsRoot = Join-Path $repoRoot 'documentation'
$siteDir = Join-Path $mkdocsRoot 'site'
$docsDir = Join-Path $repoRoot 'docs'
$refsDir = Join-Path $docsDir 'refs'
$refsBackup = Join-Path $env:TEMP "spring-content-docs-refs-$(Get-Random)"

if (-not (Get-Command mkdocs -ErrorAction SilentlyContinue)) {
    throw 'mkdocs not on PATH; install with: pip install mkdocs mkdocs-bootstrap4'
}

Push-Location $mkdocsRoot
try {
    mkdocs build --clean
} finally {
    Pop-Location
}

if (Test-Path $refsDir) {
    Copy-Item $refsDir $refsBackup -Recurse -Force
}

if (Test-Path $docsDir) {
    Get-ChildItem $docsDir -Force | Where-Object { $_.Name -ne '.gitignore' } | Remove-Item -Recurse -Force
} else {
    New-Item -ItemType Directory -Path $docsDir | Out-Null
}

Copy-Item (Join-Path $siteDir '*') $docsDir -Recurse -Force
@(
    '.DS_Store'
    '*.expanded.bak'
    '__pycache__/'
    '*.pyc'
    '__init__.py'
) | Set-Content -Path (Join-Path $docsDir '.gitignore') -Encoding utf8NoBOM

if (Test-Path $refsBackup) {
    Copy-Item $refsBackup $refsDir -Recurse -Force
    Remove-Item $refsBackup -Recurse -Force
}

Write-Host "MkDocs site written to $docsDir"