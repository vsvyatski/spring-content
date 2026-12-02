#Requires -Version 7.0
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$docsRoot = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..')).Path 'documentation\docs'
Get-ChildItem $docsRoot -Filter '*.md' -Recurse | ForEach-Object {
    $content = Get-Content -Raw -LiteralPath $_.FullName
    $updated = [regex]::Replace(
        $content,
        '--8<-- @(https://\S+):(\d+)(?::(\d+))?',
        {
            param ($match)
            if ($match.Groups[3].Success) {
                return ('--8<-- "@{0}:{1}:{2}"' -f $match.Groups[1].Value, $match.Groups[2].Value, $match.Groups[3].Value)
            }
            return ('--8<-- "@{0}:{1}"' -f $match.Groups[1].Value, $match.Groups[2].Value)
        })
    if ($updated -ne $content) {
        Set-Content -LiteralPath $_.FullName -Value $updated -NoNewline -Encoding utf8
    }
}