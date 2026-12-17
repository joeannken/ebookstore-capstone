<#
  Builds the simple-bookstore project directly from the code blocks in ../SampleCode.md,
  so the running application is exactly the code in the document.
  Run from anywhere:  powershell -File simple-bookstore/extract-from-samplecode.ps1
#>
$root = $PSScriptRoot
$doc = Join-Path (Split-Path $root -Parent) 'SampleCode.md'
$lines = [IO.File]::ReadAllLines($doc, [Text.Encoding]::UTF8)
$utf8 = New-Object Text.UTF8Encoding($false)

function Save([string]$RelPath, [string]$Text) {
    $full = Join-Path $root $RelPath
    New-Item -ItemType Directory -Force -Path (Split-Path $full -Parent) | Out-Null
    [IO.File]::WriteAllText($full, $Text, $utf8)
    Write-Output "wrote $RelPath"
}

$current = $null
$i = 0
$notFoundText = $null
while ($i -lt $lines.Count) {
    $line = $lines[$i]
    if ($line -match '^## 2\. Build file') { $current = 'pom.xml' }
    elseif ($line -match '^\*\*`([\w.]+\.(java|properties|sql))`\*\*') { $current = $Matches[1] }

    if ($current -and $line -match '^```(java|xml|properties|sql)\s*$') {
        $body = New-Object Collections.Generic.List[string]
        $i++
        while ($lines[$i] -notmatch '^```\s*$') { $body.Add($lines[$i]); $i++ }
        $text = ($body -join "`n") + "`n"
        if ($current -eq 'pom.xml') { Save 'pom.xml' $text }
        elseif ($current -eq 'application.properties' -or $current -eq 'data.sql') { Save "src/main/resources/$current" $text }
        else {
            $pkg = [regex]::Match($text, '(?m)^package\s+([\w.]+);').Groups[1].Value
            Save ("src/main/java/" + ($pkg -replace '\.', '/') + "/$current") $text
            if ($current -eq 'NotFoundException.java') { $notFoundText = $text }
        }
        $current = $null
    }
    $i++
}

# SampleCode.md says the other three exception classes "all look the same. Only the class name changes."
foreach ($name in 'BadRequestException', 'ConflictException', 'PaymentDeclinedException') {
    Save "src/main/java/com/bookstore/exception/$name.java" ($notFoundText -replace 'NotFoundException', $name)
}
