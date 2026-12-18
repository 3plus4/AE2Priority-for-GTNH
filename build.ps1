param([Parameter(Mandatory)][string]$Mods, [Parameter(Mandatory)][string]$Forge)
$ErrorActionPreference='Stop'
$Mods=(Resolve-Path -LiteralPath $Mods).Path
$Forge=(Resolve-Path -LiteralPath $Forge).Path
Set-Location $PSScriptRoot
$cp="$Mods\appliedenergistics2-rv3-beta-1095-GTNH.jar;$Mods\+unimixins-all-1.7.10-0.3.1.jar;$Mods\lwjgl3ify-3.0.42.jar;$Forge"
$tmp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory "$tmp/main","$tmp/test" | Out-Null
$stubs=(Get-ChildItem stubs -Filter *.java).FullName
javac -Xlint:-options --release 8 -d "$tmp/stubs" $stubs
if($LASTEXITCODE){throw "Stub compile failed"}
$cp="$tmp/stubs;$cp"
$files=(Get-ChildItem src -Recurse -Filter *.java).FullName
javac -Xlint:-options --release 8 -encoding UTF-8 -proc:none -cp $cp -d "$tmp/main" $files
if($LASTEXITCODE){throw 'Compile failed'}
javac -Xlint:-options --release 8 -encoding UTF-8 -cp "$tmp/main" -d "$tmp/test" tests/Test.java
if($LASTEXITCODE){throw 'Test compilation failed'}
java -cp "$tmp/main;$tmp/test;$cp" local.aepriority.Test
if($LASTEXITCODE){throw 'Test failed'}
jar cf AE2Priority-0.5.0-alpha.jar -C "$tmp/main" . -C resources .
if($LASTEXITCODE){throw 'Packaging failed'}
