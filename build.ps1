# JDK 21. Put the Mojang-mapped Leaf 1.21.11 server, API and dependencies,
# BetonQuest 3.3.0 and FancyNpcs 2.9.2 in lib/ or pass -Classpath.
param([string]$Classpath = (Join-Path $PSScriptRoot 'lib/*'))
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $version = (Select-String -Path plugin.yml -Pattern "^version: '([^']+)'").Matches[0].Groups[1].Value
    $output = Join-Path 'build' ([guid]::NewGuid().ToString('N'))
    $classes = Join-Path $output 'classes'
    $plugins = Join-Path $output 'plugins'
    $data = Join-Path $plugins 'LilyDialogue'
    New-Item -ItemType Directory -Path $classes, $data -Force | Out-Null
    & javac --release 21 -encoding UTF-8 -proc:none -cp $Classpath -d $classes LilyDialogue.java Panel.java Glyph.java Zoom.java
    if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
    & jar --create --file "$plugins/LilyDialogue-$version.jar" --manifest MANIFEST.MF -C $classes . plugin.yml config.yml
    if ($LASTEXITCODE -ne 0) { throw 'Packaging failed' }
    Copy-Item -LiteralPath built-pack -Destination $data -Recurse
    Write-Output (Resolve-Path $plugins).Path
} finally {
    Pop-Location
}
