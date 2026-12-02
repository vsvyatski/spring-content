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

Push-Location $mkdocsRoot
try {
    mkdocs build --clean
} finally {
    Pop-Location
}

Write-Host "MkDocs site written to $siteDir"
Write-Host "Open index.html locally or run Publish-AsciiDocRefs.ps1 then serve documentation/site"