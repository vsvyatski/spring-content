#Requires -Version 7.0
<#
.SYNOPSIS
  Fix fence language before remote pymdownx snippet includes.
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$docsRoot = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..')).Path 'documentation\docs'
$fence = '```'
$corrupt = '`\$\(System\.Collections\.Hashtable\.Lang\)'

Get-ChildItem $docsRoot -Filter '*.md' -File | ForEach-Object {
    $content = Get-Content -Raw -LiteralPath $_.FullName
    $updated = $content
    $updated = $updated -replace "(?ms)$corrupt\s*\r?\n(--8<-- `"https://[^`"]+?pom\.xml`")", "${fence}xml`r`n`$1"
    $updated = $updated -replace "(?ms)$corrupt\s*\r?\n(--8<-- `"https://[^`"]+?\.java`")", "${fence}java`r`n`$1"
    $updated = $updated -replace "(?ms)$corrupt\s*\r?\n(--8<-- `"https://[^`"]+?\.html`")", "${fence}html`r`n`$1"
    $updated = $updated -replace "(?ms)$corrupt\s*\r?\n(--8<-- `"https://[^`"]+?\.js`")", "${fence}javascript`r`n`$1"
    # Repair a prior bad replace that wrote a single-backtick fence ( `java vs ```java).
    $updated = $updated -replace '(?m)^`(xml|java|html|javascript)(\r?\n)', "${fence}`${1}`${2}"
    if ($updated -match 'System\.Collections\.Hashtable\.Lang') {
        throw "Unhandled corrupted fence in $($_.Name)"
    }
    if ($updated -ne $content) {
        Set-Content -LiteralPath $_.FullName -Value $updated -NoNewline -Encoding utf8
    }
}