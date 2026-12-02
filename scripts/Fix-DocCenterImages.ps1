#Requires -Version 7.0
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$docsRoot = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..')).Path 'documentation\docs'
Get-ChildItem $docsRoot -Filter '*.md' -File | ForEach-Object {
    $content = Get-Content -Raw -LiteralPath $_.FullName
    $updated = [regex]::Replace(
        $content,
        '<center>!\[([^\]]*)\]\(([^)]+)\)</center>',
        {
            param ($match)
            $alt = $match.Groups[1].Value
            $src = $match.Groups[2].Value
            return @"
<div markdown="1" style="text-align: center">

![$alt]($src)

</div>
"@
        })
    $updated = $updated -replace '<center><em>', '<p style="text-align: center"><em>'
    $updated = $updated -replace '</em></center>', '</em></p>'
    if ($updated -ne $content) {
        Set-Content -LiteralPath $_.FullName -Value $updated -NoNewline -Encoding utf8
    }
}