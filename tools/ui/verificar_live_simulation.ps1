param([Parameter(Mandatory=$true)][string]$EvidenceDirectory,[string]$JavaHome=$env:JAVA_HOME)
$ErrorActionPreference='Stop'
$repo=(Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$e=[IO.Path]::GetFullPath($EvidenceDirectory)
if($e.StartsWith($repo,[StringComparison]::OrdinalIgnoreCase)){throw 'Usar evidencias fuera del repositorio'}
New-Item -ItemType Directory -Force $e | Out-Null
$fx=(Get-ChildItem (Join-Path $env:USERPROFILE '.m2/repository/org/openjfx') -Recurse -Filter '*-21.0.13-win.jar' | ForEach-Object FullName) -join ';'
Push-Location $repo
try {
 $env:JAVA_HOME=$JavaHome
 & ./mvnw.cmd -B -ntp -pl dockflow-ui -am compile *> (Join-Path $e 'build.log')
 if($LASTEXITCODE -ne 0){throw 'Compilación fallida'}
 & "$JavaHome/bin/javac.exe" -encoding UTF-8 --module-path $fx --add-modules javafx.controls -cp 'dockflow-core/target/classes;dockflow-ui/target/classes' -d $e tools/ui/VerificarCircularMotion.java tools/ui/VerificarLiveSimulation.java
 if($LASTEXITCODE -ne 0){throw 'Sonda no compiló'}
 & "$JavaHome/bin/java.exe" --module-path $fx --add-modules javafx.controls -cp "dockflow-core/target/classes;dockflow-ui/target/classes;$e" cr.ulatina.dockflow.ui.VerificarLiveSimulation $e *> (Join-Path $e 'resultados.txt')
 if($LASTEXITCODE -ne 0){throw 'Falló sonda Motion'}
 Get-Content (Join-Path $e 'resultados.txt')
} finally {Pop-Location}


