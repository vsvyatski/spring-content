#Requires -Version 7.0
<#
.SYNOPSIS
  Vendor getting-started Java snippets without Lombok; rewrite guide includes to local paths.
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$docsRoot = Join-Path $repoRoot 'documentation\docs'
$javaRoot = Join-Path $docsRoot 'snippets\getting-started\java'
New-Item -ItemType Directory -Force -Path $javaRoot | Out-Null
# Getting-started sample names with no matching module in this fork (no Java snippets synced).
$excludedGettingStartedModules = @('spring-content-with-cmis')

function Remove-Lombok {
    param([string] $Source)
    $hadNoArgsCtor = $Source -match '@NoArgsConstructor' -or $Source -match '@Data'
    $out = $Source
    $out = $out -replace '(?m)^\s*import lombok\..*$\r?\n', ''
    $out = $out -replace '(?m)^\s*@(Getter|Setter|NoArgsConstructor|Data|AllArgsConstructor|Builder)(\([^)]*\))?\s*\r?\n', ''
    $out = $out -replace 'javax\.persistence', 'jakarta.persistence'
    $out = $out -replace 'javax\.annotation', 'jakarta.annotation'
    return [pscustomobject]@{ Text = $out; HadNoArgsCtor = $hadNoArgsCtor }
}

function Update-ModernGettingStartedApi {
    param([string] $Source)
    $out = $Source
    $out = $out -replace 'org\.springframework\.content\.commons\.repository\.events\.', 'org.springframework.content.commons.store.events.'
    $out = $out -replace 'org\.springframework\.content\.commons\.repository\.', 'org.springframework.content.commons.store.'
    $out = $out -replace '\bEnableFilesystemStores\b', 'EnableFileSystemStores'
    return $out
}

function Add-PlainAccessors {
    param(
        [string] $Source,
        [bool] $HadNoArgsCtor
    )

    if ($Source -notmatch '(?s)\bclass\s+(\w+)\b') {
        return $Source
    }
    $className = $Matches[1]
    $needsNoArgsCtor = $HadNoArgsCtor
    if (-not $needsNoArgsCtor) {
        $hasExplicitCtor = $Source -match "(?m)public\s+$className\s*\("
        $hasNoArgsCtor = $Source -match "(?m)public\s+$className\s*\(\s*\)"
        $needsNoArgsCtor = $hasExplicitCtor -and -not $hasNoArgsCtor
    }

    $fields = [regex]::Matches(
        $Source,
        '(?m)^\s*(?:@\w+(?:\([^)]*\))?\s+)*private\s+(?!static\s)([\w.<>,\s\[\]]+?)\s+(\w+)\s*(=[^;]*)?;\s*$')
    if ($fields.Count -eq 0 -and -not $needsNoArgsCtor) {
        return $Source
    }

    $ind = "`t"
    $builder = New-Object System.Text.StringBuilder
    if ($needsNoArgsCtor -and $Source -notmatch "(?m)public\s+$className\s*\(\s*\)") {
        [void]$builder.AppendLine('')
        [void]$builder.AppendLine("${ind}public $className() {")
        [void]$builder.AppendLine("${ind}}")
    }

    foreach ($m in $fields) {
        $type = ($m.Groups[1].Value -replace '\s+', ' ').Trim()
        $name = $m.Groups[2].Value.Trim()
        $cap = $name.Substring(0, 1).ToUpper() + $name.Substring(1)
        [void]$builder.AppendLine('')
        if ($type -eq 'boolean') {
            [void]$builder.AppendLine("${ind}public $type is$cap() {")
        } else {
            [void]$builder.AppendLine("${ind}public $type get$cap() {")
        }
        [void]$builder.AppendLine("${ind}`treturn $name;")
        [void]$builder.AppendLine("${ind}}")
        [void]$builder.AppendLine('')
        [void]$builder.AppendLine("${ind}public void set$cap($type $name) {")
        [void]$builder.AppendLine("${ind}`tthis.$name = $name;")
        [void]$builder.AppendLine("${ind}}")
    }

    $accessorBlock = $builder.ToString()
    return [regex]::Replace($Source, '(\r?\n)(\s*)\}(\s*)$', {
            param ($match)
            return $match.Groups[1].Value + $accessorBlock + $match.Groups[2].Value + '}' + $match.Groups[3].Value
        }, 1)
}

$urlPattern = 'https://raw\.githubusercontent\.com/paulcwarren/spring-content-gettingstarted/main/([^/]+)/complete/src/main/java/([^"]+\.java)'
$localPattern = 'snippets/getting-started/java/([^/]+)/([^"\s]+\.java)'
$jobs = @{}
Get-ChildItem $docsRoot -Filter '*.md' -File | ForEach-Object {
    $content = Get-Content -Raw $_.FullName
    foreach ($m in [regex]::Matches($content, $urlPattern)) {
        $module = $m.Groups[1].Value
        if ($excludedGettingStartedModules -contains $module) {
            continue
        }
        $relative = $m.Groups[2].Value
        $jobs["$module|$relative"] = @{ Module = $module; Relative = $relative.Replace('/', '\') }
    }
    foreach ($m in [regex]::Matches($content, $localPattern)) {
        $module = $m.Groups[1].Value
        if ($excludedGettingStartedModules -contains $module) {
            continue
        }
        $file = $m.Groups[2].Value
        $relative = "gettingstarted/$file"
        $jobs["$module|$relative"] = @{ Module = $module; Relative = $relative.Replace('/', '\') }
    }
}
foreach ($jobKey in @($jobs.Keys)) {
    $module = $jobs[$jobKey].Module
    if ($excludedGettingStartedModules -contains $module) {
        $jobs.Remove($jobKey) | Out-Null
    }
}

$upstreamBase = 'https://raw.githubusercontent.com/paulcwarren/spring-content-gettingstarted/main'
$forkMaintainedRelative = @(
    'spring-content-with-rbac\SpringSecurityConfig.java',
    'spring-content-with-versions\SpringContentApplication.java'
)
foreach ($entry in $jobs.GetEnumerator()) {
    $module = $entry.Value.Module
    $relative = $entry.Value.Relative
    $forkKey = "$module\$(Split-Path $relative -Leaf)"
    if ($forkMaintainedRelative -contains $forkKey) {
        Write-Host "Skipping upstream refresh for fork-maintained $forkKey"
        continue
    }
    $url = "$upstreamBase/$module/complete/src/main/java/$($relative -replace '\\', '/')"
    $destDir = Join-Path $javaRoot $module
    New-Item -ItemType Directory -Force -Path $destDir | Out-Null
    $destFile = Join-Path $destDir (Split-Path $relative -Leaf)

    $raw = (Invoke-WebRequest -UseBasicParsing -Uri $url).Content
    $stripped = Remove-Lombok $raw
    $modern = Update-ModernGettingStartedApi $stripped.Text
    $plain = Add-PlainAccessors $modern $stripped.HadNoArgsCtor
    $text = $plain.TrimEnd() + [Environment]::NewLine
    Set-Content -LiteralPath $destFile -Value $text -Encoding utf8 -NoNewline
    Write-Host "Wrote $destFile"
}

Get-ChildItem $docsRoot -Filter '*.md' -File | ForEach-Object {
    $path = $_.FullName
    $content = Get-Content -Raw $path
    $updated = [regex]::Replace($content, $urlPattern, {
            param ($m)
            $module = $m.Groups[1].Value
            $file = Split-Path $m.Groups[2].Value -Leaf
            return "snippets/getting-started/java/$module/$file"
        })
    if ($updated -ne $content) {
        Set-Content -LiteralPath $path -Value $updated -NoNewline -Encoding utf8
        Write-Host "Updated includes in $($_.Name)"
    }
}