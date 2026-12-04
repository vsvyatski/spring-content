#Requires -Version 7.0
<#
.SYNOPSIS
  Drop line selectors from remote --8<-- URLs (pymdownx treats :1 as part of https:// URLs).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$docsRoot = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..')).Path 'documentation\docs'
Get-ChildItem $docsRoot -Filter '*.md' -File | ForEach-Object {
    $content = Get-Content -Raw -LiteralPath $_.FullName
    $updated = $content -replace '"@https://', '"https://'
    $updated = [regex]::Replace(
        $updated,
        '(--8<-- "https://[^"]+?)(:\d+(?::\d+)?)?(")',
        '$1$3')
    if ($updated -ne $content) {
        Set-Content -LiteralPath $_.FullName -Value $updated -NoNewline -Encoding utf8
    }
}