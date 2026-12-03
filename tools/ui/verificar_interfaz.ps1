param(
    [Parameter(Mandatory = $true)][string]$EvidenceDirectory,
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$MavenRepository = (Join-Path $env:USERPROFILE '.m2/repository')
)
$ErrorActionPreference = 'Stop'
$repository = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$evidence = [IO.Path]::GetFullPath($EvidenceDirectory)
if ($evidence -eq $repository -or $evidence.StartsWith($repository + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'Las evidencias deben quedar fuera del repositorio.'
}
if (-not (Test-Path (Join-Path $JavaHome 'bin/javac.exe'))) { throw 'Se requiere JAVA_HOME de JDK 21.' }
$env:JAVA_HOME = $JavaHome
New-Item -ItemType Directory -Force $evidence, (Join-Path $evidence 'classes') | Out-Null
Push-Location $repository
try {
    & ./mvnw.cmd -B -ntp "-Dmaven.repo.local=$MavenRepository" -pl dockflow-ui -am compile *> (Join-Path $evidence 'build.log')
    if ($LASTEXITCODE -ne 0) { throw 'Compilación fallida; revisar build.log externo.' }
    [xml]$pom = Get-Content pom.xml
    $version = $pom.project.properties.'javafx.version'
    $fx = (Get-ChildItem (Join-Path $MavenRepository 'org/openjfx') -Recurse -Filter "*-$version-win.jar" | ForEach-Object FullName) -join ';'
    if (-not $fx) { throw 'No se encontraron módulos JavaFX Windows de la versión del POM.' }
    & (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 --module-path $fx --add-modules javafx.controls -cp 'dockflow-core/target/classes;dockflow-ui/target/classes' -d (Join-Path $evidence 'classes') tools/ui/VerificarInterfaz.java
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación de la sonda gráfica.' }
    & (Join-Path $JavaHome 'bin/java.exe') --module-path $fx --add-modules javafx.controls -cp "dockflow-core/target/classes;dockflow-ui/target/classes;$(Join-Path $evidence 'classes')" VerificarInterfaz $evidence *> (Join-Path $evidence 'run.log')
    $result = $LASTEXITCODE
    Get-Content (Join-Path $evidence 'resultados.txt')
    if ($result -ne 0) { throw "Regresión gráfica fallida (salida $result)." }
} finally {
    Pop-Location
}
