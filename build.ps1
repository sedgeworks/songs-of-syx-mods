param(
  [string]$Game = 'Y:\SteamLibrary\steamapps\common\Songs of Syx',
  [string]$Polyphon = 'Y:\SteamLibrary\steamapps\workshop\content\1162750\3777203913\V71\script\Polyphon.jar',
  [string]$JavaHome = "$Game\jre",
  [string]$Ecj = "$PSScriptRoot\.toolchain\ecj-3.40.0.jar"
)
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$gameJar = Join-Path $Game 'SongsOfSyx.jar'
$java = Join-Path $JavaHome 'bin\java.exe'
$javac = Join-Path $JavaHome 'bin\javac.exe'
foreach ($p in @($gameJar,$Polyphon,$java)) { if (-not (Test-Path -LiteralPath $p)) { throw "Missing dependency: $p" } }
$stamp = [Guid]::NewGuid().ToString('N')
$classes = Join-Path $root "build\$stamp\classes"
$testClasses = Join-Path $root "build\$stamp\test-classes"
$dist = Join-Path $root 'dist\DistrictInspector'
New-Item -ItemType Directory -Force -Path $classes,$testClasses,"$dist\V71\script" | Out-Null
function Compile([string[]]$Arguments) {
  if (Test-Path -LiteralPath $javac) { & $javac --release 21 -encoding UTF-8 @Arguments }
  elseif (Test-Path -LiteralPath $Ecj) { & $java -jar $Ecj -21 -encoding UTF-8 -proc:none @Arguments }
  else { throw "Provide JDK 21 via -JavaHome or Eclipse ECJ via -Ecj" }
  if ($LASTEXITCODE -ne 0) { throw "Java compilation failed ($LASTEXITCODE)" }
}
$src = Get-ChildItem -LiteralPath "$root\DistrictInspector\src" -Recurse -Filter '*.java' | ForEach-Object FullName
Compile (@('-cp',"$gameJar;$Polyphon",'-d',$classes) + $src)
Compile @('-cp',$classes,'-d',$testClasses,"$root\tests\TotalsTest.java","$root\tests\BoundsTest.java","$root\tests\CompactSummaryTest.java")
& $java -cp "$testClasses;$classes" sedgeworks.district.TotalsTest
if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
& $java -cp "$testClasses;$classes" sedgeworks.district.BoundsTest
if ($LASTEXITCODE -ne 0) { throw 'Bounds tests failed' }
& $java -cp "$testClasses;$classes" sedgeworks.district.CompactSummaryTest
if ($LASTEXITCODE -ne 0) { throw 'Compact summary tests failed' }
Copy-Item -LiteralPath "$root\DistrictInspector\resources\META-INF" -Destination $classes -Recurse
Copy-Item -LiteralPath "$root\DistrictInspector\_Info.txt","$root\DistrictInspector\NOTICE.txt" -Destination $dist -Force
Add-Type -AssemblyName System.IO.Compression.FileSystem
$jar = "$dist\V71\script\DistrictInspector.jar"
$tempJar = Join-Path (Split-Path $jar) "DistrictInspector-$stamp.tmp"
[IO.Compression.ZipFile]::CreateFromDirectory($classes,$tempJar)
Move-Item -LiteralPath $tempJar -Destination $jar -Force
Write-Host "Built: $jar"

