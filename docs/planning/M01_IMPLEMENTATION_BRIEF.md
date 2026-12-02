# M01 — Brief de implementación: Preservación del código original

> Este brief es **autocontenido y literal**. El agente ejecutor (Codex) debe seguir los pasos en orden, sin reinterpretar el plan,
> sin añadir pasos y sin omitir verificaciones. Ante cualquier discrepancia con las precondiciones o los valores esperados:
> **detenerse, no corregir por cuenta propia y reportar**.

## 1. Identificación

| Campo | Valor |
|---|---|
| Milestone | M01 — Preservación del código original |
| Responsable | E1 (backend) |
| Dependencias | M00 aprobado por el director |
| Rama de trabajo | `backend/m01-preservacion-original` |
| Excepción de arranque | Sólo el commit de planificación M00 va directo a `main` (ver `ESTRATEGIA_GIT.md` §3) |
| Shell de referencia | Windows PowerShell 5.1, en `<RAIZ_REPOSITORIO>` |
| Autorización requerida | Orden explícita del director para ejecutar M01. Push y PR sólo si la orden los autoriza expresamente (§6). |

## 2. Objetivo

Importar **fielmente** el `pom.xml` y los archivos fuente originales, excluir artefactos generados y rutas personales,
etiquetar la importación como `original-import` y registrar créditos pendientes de confirmación.

## 3. Alcance

1. Commit de la planificación M00 en `main`.
2. Creación de la rama `backend/m01-preservacion-original`.
3. `.gitignore`.
4. Importación de exactamente 6 archivos en `CentroDistribucionColaCircular/`.
5. Etiqueta anotada `original-import`.
6. `CREDITOS.md`.

## 4. Exclusiones (prohibido en M01)

- Compilar o ejecutar Maven/Java **dentro** del repositorio (generaría `target/`).
- Modificar cualquier byte de los archivos originales, incluido el `pom.xml` (release 25 se corrige en M03).
- Renombrar paquetes, mover archivos o reorganizar módulos.
- Crear Maven Wrapper, `.gitattributes`, `README.md`, licencia, `CODEOWNERS`, workflows o plantillas de PR.
- Usar `--author`, `Co-authored-by`, o inventar o modificar nombres y correos (`git config` no se toca).
- Modificar el ZIP original o el DOCX.
- `git push --force`, reescritura de historia, cambios de visibilidad o de configuración remota.
- Agregar archivos de `target/`, `*.class`, `*.lst` o cualquier archivo distinto de los listados.

## 5. Valores de referencia

ZIP original: `<ZIP_ORIGINAL>`
SHA-256: `8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971`

Archivos a importar (rutas relativas a la raíz del repositorio):

| Ruta destino | SHA-256 (archivo en disco) | Blob Git esperado (`git hash-object --no-filters`) |
|---|---|---|
| `CentroDistribucionColaCircular/pom.xml` | `16a395f26252288c39c52db5247931d9164652ae6467fd5460ad6ef90f674610` | `7b88976f71f41b9853439d52afa427e03bf9eafe` |
| `CentroDistribucionColaCircular/src/main/java/alejandro/centrodistribucioncolacircular/CentroDistribucionColaCircular.java` | `cf60efccecefff8b233173af070d3fd65548486495a2f32c78bd7ccfd8e83b3d` | `e904a2f2f35035e894aa05bdd91bce2cc08f15bb` |
| `CentroDistribucionColaCircular/src/main/java/alejandro/centrodistribucioncolacircular/ColaCircularVehiculos.java` | `822c3df5c55dcd496cc419322d24e0bcc0f5c26359b1e7873f74dc7814d498e2` | `d076c7e646f9f197cb25962787902c0168fa9023` |
| `CentroDistribucionColaCircular/src/main/java/alejandro/centrodistribucioncolacircular/GestorPatioLogistico.java` | `6f2dc2434b8c30396818b99d777044de9f7c9b422662a72af29972e325063e2f` | `2851cf13a46b9a714e33745bcd000c8461608f51` |
| `CentroDistribucionColaCircular/src/main/java/alejandro/centrodistribucioncolacircular/PruebaConsola.java` | `ee44e8e293052040b37b5bbf164948b22de2084b4e91e75682c54ebb46120e7e` | `0fd8565dd2aea14a4a5b0f780f1557587b295f82` |
| `CentroDistribucionColaCircular/src/main/java/alejandro/centrodistribucioncolacircular/Vehiculo.java` | `4b7c2d786128771147faaf747108174b94e02a47c7650230d5c3b699f9b75276` | `ff5cb5d5e8e8dd0cebdb048e46514a6f349d91ac` |

## 6. Pasos

### Paso 0 — Precondiciones (detenerse si alguna falla)

```powershell
git status                      # Debe indicar: On branch main / No commits yet
git ls-remote origin            # Debe no imprimir ninguna referencia
git config user.name            # Debe imprimir un valor (no modificarlo)
git config user.email           # Debe imprimir un valor (no modificarlo)
Get-ChildItem -Force            # Sólo deben existir .git y docs
Get-ChildItem docs\planning     # Deben existir los 10 documentos de planificación M00
(Get-FileHash "<ZIP_ORIGINAL>" -Algorithm SHA256).Hash
                                # Debe ser 8BFD2A7B5B631109413D176823E5BAC08D46DDF50BEBF9DDC5CA805C459A7971
```

Si `git ls-remote origin` devuelve referencias (el remoto ya no está vacío), **detenerse y reportar**: la excepción de arranque deja de aplicar.

### Paso 1 — Commit de la planificación M00 en `main` (excepción de arranque)

```powershell
git add docs/planning
git status --short              # Sólo deben aparecer los 10 archivos de docs/planning
git commit -m "docs(m00): consolida auditoría inicial y planificación del proyecto"
```

### Paso 2 — Rama del milestone

```powershell
git switch -c backend/m01-preservacion-original
```

### Paso 3 — `.gitignore`

Crear `.gitignore` en la raíz con **exactamente** este contenido:

```gitignore
# Artefactos de build de Maven
target/
*.class

# Configuración de IDE
.idea/
*.iml
.vscode/
nbproject/
nbactions.xml
nb-configuration.xml
.classpath
.project
.settings/

# Sistema operativo
.DS_Store
Thumbs.db
desktop.ini

# Registros y temporales
*.log
*.tmp

# Archivos originales entregados fuera del repositorio
*.zip
```

```powershell
git add .gitignore
git commit -m "chore(m01): agrega .gitignore para artefactos de build e IDE"
```

### Paso 4 — Extracción fuera del repositorio y copia selectiva

```powershell
$repo = (Get-Location).Path
$tmp  = Join-Path $env:TEMP ("dockflow-m01-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path $tmp | Out-Null
Expand-Archive -LiteralPath "<ZIP_ORIGINAL>" -DestinationPath $tmp
$orig = Join-Path $tmp "CentroDistribucionColaCircular"
$dest = Join-Path $repo "CentroDistribucionColaCircular"
New-Item -ItemType Directory -Path $dest | Out-Null
Copy-Item -LiteralPath (Join-Path $orig "pom.xml") -Destination $dest
Copy-Item -LiteralPath (Join-Path $orig "src") -Destination $dest -Recurse
```

No copiar `target/` ni ningún otro archivo.

### Paso 5 — Verificación en disco (antes de `git add`)

```powershell
Get-ChildItem -LiteralPath $dest -Recurse -File | ForEach-Object {
  "{0}  {1}" -f (Get-FileHash $_.FullName -Algorithm SHA256).Hash.ToLower(), $_.FullName.Substring($repo.Length + 1)
}
```

Debe listar **exactamente 6 archivos** con los SHA-256 de §5. Además:

```powershell
Get-ChildItem -Path $repo -Recurse -Force -Include *.class,*.lst -ErrorAction SilentlyContinue   # Sin resultados
Test-Path (Join-Path $dest "target")                                                            # False
```

### Paso 6 — Importación sin normalizar finales de línea

```powershell
git -c core.autocrlf=false add CentroDistribucionColaCircular
git status --short              # Exactamente 6 archivos nuevos (A) bajo CentroDistribucionColaCircular/
git ls-files -s CentroDistribucionColaCircular
```

Los identificadores de blob de `git ls-files -s` deben coincidir **uno a uno** con la columna "Blob Git esperado" de §5.
Si alguno difiere, **detenerse** (`git reset` del índice para esos archivos está permitido; no hacer commit) y reportar.

Crear el mensaje en un archivo temporal **fuera del repositorio** y confirmar:

```powershell
$msg = Join-Path $tmp "commit-msg.txt"
@'
chore(m01): importa implementación original sin modificaciones

Importa fielmente pom.xml y los cinco archivos fuente de
CentroDistribucionColaCircular.zip (SHA-256
8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971).

- Contenido byte a byte idéntico al ZIP (sin normalizar finales de línea).
- Excluidos target/, bytecode compilado y listados de maven-status con
  rutas personales.
- Autoría del código: autor original del equipo, identificado en el código
  por el paquete y groupId "alejandro". Nombre y correo pendientes de
  confirmación; ver CREDITOS.md.

Milestone: M01. Hallazgos: H-11.
'@ | Set-Content -LiteralPath $msg -Encoding UTF8
git commit -F $msg
```

> Nota: `Set-Content -Encoding UTF8` en PowerShell 5.1 escribe BOM; Git lo tolera en el mensaje. Si el ejecutor usa PowerShell 7, emplear `-Encoding utf8NoBOM`.

Etiqueta anotada:

```powershell
git tag -a original-import -m "Importación fiel del código original (M01)"
git rev-parse "original-import^{commit}"   # Debe coincidir con git rev-parse HEAD (comillas obligatorias en PowerShell)
git status                                  # Árbol de trabajo limpio
```

### Paso 7 — Créditos pendientes

Crear `CREDITOS.md` en la raíz con **exactamente** este contenido:

```markdown
# Créditos

## Implementación original

La primera implementación de la cola circular estática, el modelo `Vehiculo`,
el gestor del patio logístico y la demostración de consola fue desarrollada por un
compañero del equipo y se preserva sin modificaciones en el commit etiquetado
`original-import`.

| Dato | Valor |
|---|---|
| Identificador en el código | paquete y `groupId` `alejandro` |
| Nombre para créditos | **Pendiente de confirmación** |
| Consentimiento para atribución formal | **Pendiente de confirmación** |

## Equipo de desarrollo

| Rol | Responsabilidad | Persona |
|---|---|---|
| E1 | Backend: motor, servicios, validaciones, pruebas | Pendiente de confirmación |
| E2 | Interfaz gráfica JavaFX | Pendiente de confirmación |

Universidad Latina de Costa Rica — Estructuras de Datos — Proyecto práctico 03.
```

```powershell
git add CREDITOS.md
git commit -m "docs(m01): registra créditos del aporte original pendientes de confirmación"
```

### Paso 8 — Limpieza y verificación final

```powershell
Remove-Item -LiteralPath $tmp -Recurse -Force -Confirm:$false     # Sólo el directorio temporal creado en el paso 4
git log --oneline --decorate --all
git ls-files
git status
```

Resultado esperado de `git log --oneline --decorate --all` (los hashes variarán):

```
<h4> (HEAD -> backend/m01-preservacion-original) docs(m01): registra créditos del aporte original pendientes de confirmación
<h3> (tag: original-import) chore(m01): importa implementación original sin modificaciones
<h2> chore(m01): agrega .gitignore para artefactos de build e IDE
<h1> (main) docs(m00): consolida auditoría inicial y planificación del proyecto
```

`git ls-files` debe listar exactamente: `.gitignore`, `CREDITOS.md`, los 6 archivos de `CentroDistribucionColaCircular/` y los 10 de `docs/planning/` (18 archivos).

### Paso 9 — Operaciones remotas (sólo si la orden de M01 las autoriza expresamente)

```powershell
git push -u origin main
git push -u origin backend/m01-preservacion-original
git push origin original-import
```

Abrir PR `backend/m01-preservacion-original` → `main` con título `M01: preservación del código original`.
El PR **debe integrarse con "Create a merge commit"**; nunca *squash* ni *rebase* (ver `ESTRATEGIA_GIT.md` §5).
Sin autorización expresa, **no ejecutar este paso** y dejar todo local.

## 7. Criterios de aceptación

| # | Criterio | Verificación |
|---|---|---|
| A1 | El ZIP original no fue modificado | SHA-256 igual al de §5 tras la ejecución |
| A2 | Se importaron exactamente 6 archivos | `git ls-files CentroDistribucionColaCircular` |
| A3 | Importación byte-idéntica | blobs de `git ls-files -s` = columna "Blob Git esperado" |
| A4 | Ningún artefacto generado ni ruta personal | sin `target/`, `*.class`, `*.lst` en `git ls-files`; `git grep -n -i -E "users|onedrive" -- CentroDistribucionColaCircular` sin resultados |
| A5 | Etiqueta anotada `original-import` apunta al commit de importación | `git cat-file -t original-import` = `tag`; `git rev-parse "original-import^{commit}"` = commit de importación |
| A6 | Commits trazables | 4 commits con los mensajes de §6, en ese orden |
| A7 | Autoría no alterada | ningún commit usa `--author`; `git config` sin cambios |
| A8 | `.gitignore` y `CREDITOS.md` con el contenido exacto de este brief | inspección |
| A9 | Árbol de trabajo limpio y sin directorios temporales dentro del repositorio | `git status` |
| A10 | Sin operaciones remotas no autorizadas | `git ls-remote origin` sigue vacío salvo autorización |

## 8. Pruebas de M01

M01 no compila código. Sus pruebas son las verificaciones de integridad A1–A5. Los resultados se reportan **tal como se obtengan**; no se declaran PASS sin ejecutar el comando correspondiente.

## 9. Reporte que debe entregar el ejecutor

1. Salida de cada comando de verificación (pasos 0, 5, 6 y 8).
2. Tabla A1–A10 con PASS / FAIL y evidencia.
3. Hashes de los 4 commits y de la etiqueta.
4. Confirmación de que no se realizaron operaciones remotas (o, si se autorizaron, URL del PR).
5. Cualquier desviación, con su causa.

Al terminar, **detenerse**. No iniciar M02.
