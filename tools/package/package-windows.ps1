[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][string]$OutputDirectory,
    [string]$JavaHome = $env:JAVA_HOME,
    [ValidatePattern('^\d+\.\d+\.\d+$')][string]$AppVersion = '1.1.0',
    [string]$MavenRepository = (Join-Path $env:USERPROFILE '.m2/repository')
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$repository = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
if ([Environment]::OSVersion.Platform -ne 'Win32NT' -or -not [Environment]::Is64BitOperatingSystem) {
    throw 'Se requiere Windows x64.'
}
foreach ($tool in @('java','jpackage','jlink','jar')) {
    if (-not (Test-Path (Join-Path $JavaHome "bin/$tool.exe"))) { throw "JDK completo requerido: falta $tool." }
}
$release = Get-Content (Join-Path $JavaHome 'release') -Raw
if ($release -notmatch 'JAVA_VERSION="21[.\"]' -or $release -notmatch 'OS_ARCH="(amd64|x86_64)"' -or $release -notmatch 'OS_NAME="Windows"') {
    throw 'Se requiere un JDK 21 para Windows x64 (amd64).'
}
$output = [IO.Path]::GetFullPath($OutputDirectory)
$repoPrefix = $repository.TrimEnd('\') + '\'
$targetPrefix = [IO.Path]::GetFullPath((Join-Path $repository 'target')).TrimEnd('\') + '\'
if ($output.StartsWith($repoPrefix, [StringComparison]::OrdinalIgnoreCase) -and
    -not $output.StartsWith($targetPrefix, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'Dentro del repositorio, la salida debe quedar bajo target; se recomienda un directorio privado externo.'
}
# No se borra ni reutiliza un directorio previo: evita mezclar candidatos.
if (Test-Path -LiteralPath $output) { throw 'OutputDirectory debe ser un directorio nuevo.' }
New-Item -ItemType Directory -Path $output | Out-Null
$work = Join-Path $output 'build'
$inputDir = Join-Path $work 'input'
$modules = Join-Path $inputDir 'modules'
$runtime = Join-Path $work 'runtime'
$dist = Join-Path $output 'portable'
New-Item -ItemType Directory -Force $work,$inputDir,$modules,$dist | Out-Null
$previousJavaHome = $env:JAVA_HOME
$env:JAVA_HOME = $JavaHome
function Invoke-Checked([string]$Exe, [string[]]$Arguments, [string]$Log) {
    & $Exe @Arguments *> $Log
    if ($LASTEXITCODE -ne 0) { throw "Falló $Exe; revisar $Log" }
}
Push-Location $repository
try {
    $wrapper = Join-Path $repository 'mvnw.cmd'
    $mavenArgs = @('-B','-ntp',"-Dmaven.repo.local=$MavenRepository")
    Invoke-Checked $wrapper ($mavenArgs + @('clean','verify')) (Join-Path $work 'verify.log')
    Invoke-Checked $wrapper ($mavenArgs + @('-pl','dockflow-core','-am','install','-DskipTests')) (Join-Path $work 'install.log')
    $resolved = Join-Path $work 'dependencies'
    Invoke-Checked $wrapper ($mavenArgs + @('-pl','dockflow-ui','dependency:copy-dependencies','-DincludeScope=runtime',"-DoutputDirectory=$resolved")) (Join-Path $work 'dependencies.log')
    [xml]$pom = Get-Content pom.xml
    $fxVersion = $pom.project.properties.'javafx.version'
    $version = $pom.project.version
    if ($fxVersion -ne '21.0.13') { throw 'Revisar explícitamente la versión JavaFX del candidato.' }
    Copy-Item "dockflow-core/target/dockflow-core-$version.jar" $inputDir
    Copy-Item "dockflow-ui/target/dockflow-ui-$version.jar" $inputDir
    foreach ($module in @('base','graphics','controls')) {
        $jar = Join-Path $resolved "javafx-$module-$fxVersion-win.jar"
        if (-not (Test-Path $jar)) { throw "Falta dependencia nativa Windows: $jar" }
        Copy-Item $jar $modules
    }
    # El proyecto permanece no modular. JavaFX conserva sus módulos oficiales en app/modules.
    Invoke-Checked (Join-Path $JavaHome 'bin/jlink.exe') @('--module-path',(Join-Path $JavaHome 'jmods'),
        '--add-modules','java.desktop,java.logging,java.xml,jdk.unsupported',
        '--strip-debug','--strip-native-commands','--no-header-files','--no-man-pages',
        '--output',$runtime) (Join-Path $work 'jlink.log')
    Invoke-Checked (Join-Path $JavaHome 'bin/jpackage.exe') @('--type','app-image','--name','DockFlow',
        '--app-version',$AppVersion,'--description','DockFlow Premium Motion Edition - simulación académica local',
        '--vendor','Equipo académico DockFlow','--input',$inputDir,'--dest',$dist,
        '--main-jar',"dockflow-ui-$version.jar",'--main-class','cr.ulatina.dockflow.ui.DockFlowApplication',
        '--runtime-image',$runtime,'--icon',(Join-Path $repository 'dockflow-ui/src/main/resources/branding/dockflow.ico'),
        '--java-options','--module-path=$APPDIR/modules','--java-options','--add-modules=javafx.controls') (Join-Path $work 'jpackage.log')
    $image = [IO.Path]::GetFullPath((Join-Path $dist 'DockFlow'))
    Copy-Item (Join-Path $PSScriptRoot 'LEEME.txt') $image
    $commit = (& git rev-parse HEAD).Trim()
    $files = @(Get-ChildItem $image -Recurse -File)
    $inventory = @($files | ForEach-Object { [ordered]@{
        file = [IO.Path]::GetRelativePath($image,$_.FullName).Replace('\','/')
        bytes = $_.Length
        sha256 = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
    } })
    $dirty = [bool](& git status --porcelain)
    [ordered]@{ candidate=$AppVersion; git_commit=$commit; working_tree_dirty=$dirty; javafx=$fxVersion;
        jdk_release=$release; files=$inventory } | ConvertTo-Json -Depth 5 |
        Set-Content (Join-Path $output 'manifest-package.json') -Encoding utf8
    $zip = Join-Path $output "DockFlow-$AppVersion-windows-x64.zip"
    Compress-Archive -LiteralPath $image -DestinationPath $zip -CompressionLevel Optimal
    $sha = (Get-FileHash $zip -Algorithm SHA256).Hash.ToLowerInvariant()
    "$sha  $([IO.Path]::GetFileName($zip))" | Set-Content "$zip.sha256" -Encoding ascii
    [ordered]@{ application_bytes=($files | Where-Object {$_.FullName -notlike "$image\runtime\*"} | Measure-Object Length -Sum).Sum;
        runtime_bytes=($files | Where-Object {$_.FullName -like "$image\runtime\*"} | Measure-Object Length -Sum).Sum;
        total_bytes=($files | Measure-Object Length -Sum).Sum; files=$files.Count;
        zip_bytes=(Get-Item $zip).Length; zip_sha256=$sha; git_commit=$commit; working_tree_dirty=$dirty } |
        ConvertTo-Json | Set-Content (Join-Path $output 'metrics.json') -Encoding utf8
    Write-Output "Imagen generada: $image"
    Write-Output "ZIP privado: $zip"
} finally {
    Pop-Location
    $env:JAVA_HOME = $previousJavaHome
}
