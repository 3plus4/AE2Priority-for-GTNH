# Build only. Never copy this probe into a production instance.
param([Parameter(Mandatory)][string]$Mods, [Parameter(Mandatory)][string]$Forge, [Parameter(Mandatory)][string]$Guava)
$Mods=(Resolve-Path -LiteralPath $Mods).Path
$Forge=(Resolve-Path -LiteralPath $Forge).Path
$Guava=(Resolve-Path -LiteralPath $Guava).Path
Set-Location $PSScriptRoot
$tmp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString())
New-Item -ItemType Directory $tmp | Out-Null
$stub=(Get-ChildItem ../stubs/*.java).FullName
javac --release 8 -Xlint:-options -d "$tmp/stub" $stub
javac --release 8 -Xlint:-options -proc:none -cp "$tmp/stub;../AE2Priority-0.5.0-alpha.jar;$Mods\appliedenergistics2-rv3-beta-1095-GTNH.jar;$Forge;$Guava" -d $tmp NotNull.java Probe.java
if($LASTEXITCODE){throw 'Compile failed'}
jar cf PriorityLabTest.jar -C $tmp lab
if($LASTEXITCODE){throw 'Packaging failed'}
