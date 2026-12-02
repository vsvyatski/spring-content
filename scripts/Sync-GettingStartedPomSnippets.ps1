#Requires -Version 7.0
<#
.SYNOPSIS
  Write getting-started POM snippets for the site (vsvyatski coordinates, Boot 4.1.x).
#>
Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$outRoot = Join-Path $repoRoot 'documentation\docs\snippets\getting-started'
New-Item -ItemType Directory -Force -Path $outRoot | Out-Null

$bootVersion = '4.1.3'
$springContentVersion = '4.1.0'
$v = 'io.github.vsvyatski'

function Write-GettingStartedPom {
    param(
        [string] $FileName,
        [string] $ArtifactId,
        [string] $ModuleDeps,
        [string] $ExtraTestDeps = ''
    )

    $content = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>$bootVersion</version>
        <relativePath/>
    </parent>

    <groupId>gettingstarted</groupId>
    <artifactId>$ArtifactId</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <java.version>17</java.version>
        <spring-content.version>$springContentVersion</spring-content.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>io.github.vsvyatski</groupId>
                <artifactId>spring-content-bom</artifactId>
                <version>`${spring-content.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-rest</artifactId>
        </dependency>
$ModuleDeps
$ExtraTestDeps
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
"@

    $path = Join-Path $outRoot $FileName
    Set-Content -LiteralPath $path -Value $content.TrimEnd() -Encoding utf8 -NoNewline
    Write-Host "Wrote $path"
}

$fs = @"
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-content-fs-boot-starter</artifactId>
        </dependency>
"@

$rest = @"
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-content-rest-boot-starter</artifactId>
        </dependency>
"@

$securityTest = @"
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
"@

$security = @"
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
"@

Write-GettingStartedPom 'spring-content-fs-pom.xml' 'spring-content-with-fs' $fs
Write-GettingStartedPom 'spring-content-rest-pom.xml' 'spring-content-with-rest' "$fs`n$rest"

Write-GettingStartedPom 'spring-content-with-renditions-pom.xml' 'spring-content-with-renditions' @"
$fs
$rest
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-content-renditions-boot-starter</artifactId>
        </dependency>
"@

Write-GettingStartedPom 'spring-content-with-versions-pom.xml' 'spring-content-with-versions' @"
$security
$fs
$rest
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-versions-jpa-boot-starter</artifactId>
        </dependency>
"@ $securityTest

Write-GettingStartedPom 'spring-content-with-rbac-pom.xml' 'spring-content-with-rbac' @"
$security
$fs
$rest
"@ $securityTest

Write-GettingStartedPom 'spring-content-with-fulltext-pom.xml' 'spring-content-with-fulltext' @"
$fs
$rest
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-content-elasticsearch-boot-starter</artifactId>
        </dependency>
"@

Write-GettingStartedPom 'spring-content-with-encryption-pom.xml' 'spring-content-with-encryption' @"
$fs
$rest
        <dependency>
            <groupId>$v</groupId>
            <artifactId>spring-content-encryption</artifactId>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>vault</artifactId>
            <scope>test</scope>
        </dependency>
"@

$cmis = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <!-- CMIS is upstream-only (com.github.paulcwarren); not in io.github.vsvyatski. -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>$bootVersion</version>
        <relativePath/>
    </parent>
    <groupId>gettingstarted</groupId>
    <artifactId>spring-content-with-cmis</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.paulcwarren</groupId>
            <artifactId>spring-content-fs-boot-starter</artifactId>
            <version>3.0.14</version>
        </dependency>
        <dependency>
            <groupId>com.github.paulcwarren</groupId>
            <artifactId>spring-content-cmis</artifactId>
            <version>3.0.14</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
"@
Set-Content (Join-Path $outRoot 'spring-content-with-cmis-pom.xml') -Value $cmis.TrimEnd() -Encoding utf8 -NoNewline
Write-Host 'Wrote spring-content-with-cmis-pom.xml'