#Requires -Version 7.0
param(
    [Parameter(Mandatory)]
    [string] $RefsRoot
)
<#
.SYNOPSIS
  Keep only 4.x release refs and drop 2.x/3.x snapshot trees (safety net on local site merge).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

if (-not (Test-Path $RefsRoot)) {
    return
}

$releaseRoot = Join-Path $RefsRoot 'release'
if (Test-Path $releaseRoot) {
    Get-ChildItem $releaseRoot -Directory | ForEach-Object {
        if ($_.Name -notmatch '^4\.') {
            Remove-Item $_.FullName -Recurse -Force
        }
    }
}

$snapshotRoot = Join-Path $RefsRoot 'snapshot'
if (Test-Path $snapshotRoot) {
    Get-ChildItem $snapshotRoot -Directory | ForEach-Object {
        if ($_.Name -match '^[23]\.' -or $_.Name -eq '2.x.x') {
            Remove-Item $_.FullName -Recurse -Force
        }
    }
}