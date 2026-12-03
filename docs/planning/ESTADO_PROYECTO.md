# Estado del proyecto

**Última actualización:** 2026-12-02 — M01–M07 cerrados; M08-HF01 JavaDoc PASS, aceptación real E2 pendiente.

## 1. Milestone actual

| Milestone | Estado |
|---|---|
| M00 — Auditoría y planificación | Completado; arranque autorizado por la orden de M01 |
| M01 — Preservación del código original | **Cerrado**, PR #1 integrado mediante merge commit y verificado |
| M02 — Repositorio y build reproducible | **Cerrado**, PR #2 integrado mediante merge commit y verificado |
| M03 — Arquitectura multimódulo | **Cerrado**, PR #3 integrado mediante merge commit y verificado |
| M04 — Contrato de integración | **Cerrado**, confirmación conjunta del director, PR #4 merged y contrato-v1.0 verificados |
| M05–M07 | **Cerrados**, PR #5/#6/#7 integrados y verificados |
| M08 | **Abierto**, paquete documental para aceptación E2; sin backend-v1.0 |
| M09–M15 | No iniciados |

## 2. Estado de referencia y trabajo M08-B

- Main local/origin/main al inicio: 927b5477e07f92ccb9fb863041d8d5ca627f8ef3, merge PR #7.
- Rama M08-B: backend/m08-traspaso-backend, creada desde main limpio y CI46976108160 PASS.
- Backend completo según contrato; M08 sigue abierto por aceptación E2 y cierre posterior.
- Sólo comentarios JavaDoc/documentación cambian; etiquetas históricas intactas.
- Estado y evidencia vigentes: TRASPASO_BACKEND.md; las secciones9–23 son históricas.
## 3. Estado del código original

- Conservado fuera del repositorio: `<ZIP_ORIGINAL>` (SHA-256 `8bfd2a7b…a7971`), sin modificaciones.
- Motor de cola circular correcto según auditoría; proyecto no entregable (ver `M00_AUDITORIA_INICIAL.md`).
- Estimación técnica no oficial: ≈ 46/100.

## 4. Arquitectura aprobada

- Java 21 LTS, Maven Wrapper, JavaFX 21, JUnit 5.
- Proyecto multimódulo: padre + `dockflow-core` (sin JavaFX) + `dockflow-ui` (depende de `dockflow-core`).
- Paquete raíz `cr.ulatina.dockflow`; subpaquetes `modelo`, `estructura`, `servicio`, `servicio.dto`, `demo`, `consola` (core) y `ui` (interfaz).
- Integración mediante interfaces públicas, DTO inmutables con copias defensivas y códigos de resultado (contrato v1.0 aprobado por confirmación conjunta del director).
- Ramas cortas por milestone; `main` estable; sin `develop`; CI con GitHub Actions desde M03.

## 5. Condiciones para iniciar M01

1. Aprobación del director de los documentos M00.
2. Orden explícita de ejecución de M01, indicando si se autoriza push y PR (paso 9 del brief).
3. Confirmar que el remoto sigue vacío al momento de ejecutar (lo verifica el paso 0).

## 6. Decisiones humanas pendientes (actualizado HF01)

| Tema | Quién | Condición |
|---|---|---|
| Historial auxiliar R-12 / modelo de nodos R-13 | Docente/director | Consulta pendiente M06/M13 |
| Créditos nominales R-05 y nombres E1/E2 | Director y autor original | Consentimiento pendiente |
| CODEOWNERS/protección DT-33 | Director | Identidades y permisos pendientes |
| Empaquetado DT-32 | Director | M15 |

M01–M04 cerrados. Aprobación conjunta confirmada por el director; no se fabrican revisiones GitHub individuales.
Visibilidad pública: riesgo aceptado, sin cambios. Secciones9–14 son evidencia histórica.
## 7. Riesgos principales abiertos

R-01 bloqueo de E2 · R-03 retraso del backend · R-04 repositorio público · R-05 autoría sin confirmar · R-09 arranque gráfico pendiente · R-12 historial auxiliar. R-06/R-07/R-08 resueltos. Detalle en `REGISTRO_RIESGOS.md`.

## 8. Veredicto M00

**READY WITH CONDITIONS** — ver §5.

## 9. Registro histórico de la ejecución local M01 y evidencias

La orden del director autoriza M01, el arranque M00 en main, los cuatro commits,
la etiqueta y la publicación condicionada a seguridad. El documento académico se
consultó como fuente de requisitos, sin ampliar el alcance del milestone.
Se leyeron los diez documentos de planificación antes de modificar archivos.

### Estado inicial y remoto

- Raíz Git y directorio de trabajo: directorio autorizado por el director.
- main sin commits; únicamente .git y docs en la raíz; diez documentos no versionados.
- origin coincide con el repositorio autorizado. `git ls-remote origin`: sin referencias, código de salida 0.
- La primera consulta remota falló por resolución de red; la consulta con acceso ampliado funcionó.
- Identidad Git existente y no vacía; no se modificó ni se utilizó `--author` o `Co-authored-by`.
- `core.autocrlf=true` procede de la configuración de sistema, no de la global como indicaba ESTRATEGIA_GIT.md. No se cambió configuración; la importación usó `git -c core.autocrlf=false add`.

### Inventario e integridad

Importados: pom.xml y los cinco Java del paquete original bajo CentroDistribucionColaCircular/.
Excluidos: todo target/ (seis archivos .class, dos listados .lst y directorios generados),
el ZIP y el DOCX. El ZIP contiene 30 entradas, incluidas carpetas.
La extracción se realizó fuera del repositorio; ningún artefacto generado se copió al proyecto.

SHA-256 del ZIP antes y después: `8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971` (PASS).
SHA-256 del DOCX: `cb1f659649846094992c68bee760d44c5aee47476856c5814057d67dc0c36967` (PASS frente a M00).

Los nombres Java siguientes pertenecen a src/main/java/alejandro/centrodistribucioncolacircular/:

| Archivo | SHA-256 verificado | Blob Git verificado |
|---|---|---|
| pom.xml | `16a395f26252288c39c52db5247931d9164652ae6467fd5460ad6ef90f674610` | `7b88976f71f41b9853439d52afa427e03bf9eafe` |
| CentroDistribucionColaCircular.java | `cf60efccecefff8b233173af070d3fd65548486495a2f32c78bd7ccfd8e83b3d` | `e904a2f2f35035e894aa05bdd91bce2cc08f15bb` |
| ColaCircularVehiculos.java | `822c3df5c55dcd496cc419322d24e0bcc0f5c26359b1e7873f74dc7814d498e2` | `d076c7e646f9f197cb25962787902c0168fa9023` |
| GestorPatioLogistico.java | `6f2dc2434b8c30396818b99d777044de9f7c9b422662a72af29972e325063e2f` | `2851cf13a46b9a714e33745bcd000c8461608f51` |
| PruebaConsola.java | `ee44e8e293052040b37b5bbf164948b22de2084b4e91e75682c54ebb46120e7e` | `0fd8565dd2aea14a4a5b0f780f1557587b295f82` |
| Vehiculo.java | `4b7c2d786128771147faaf747108174b94e02a47c7650230d5c3b699f9b75276` | `ff5cb5d5e8e8dd0cebdb048e46514a6f349d91ac` |

Las seis parejas coinciden con el brief. `git ls-files --eol` observa LF en pom.xml
y CentroDistribucionColaCircular.java; CRLF en los cuatro Java restantes, tanto
en índice como en disco. Esto precisa la descripción general del formato en M00;
las huellas esperadas se cumplen y no se normalizó ningún original.

### Commits y etiqueta

| Orden | Commit | Mensaje |
|---|---|---|
| 1 | `a56bfc826d341856d3a8df8d6619196bcb0dced4` | docs(m00): consolida auditoría inicial y planificación del proyecto |
| 2 | `019dd9b9be6d3981e13916ddc73161ae1f832ce9` | chore(m01): agrega .gitignore para artefactos de build e IDE |
| 3 | `5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4` | chore(m01): importa implementación original sin modificaciones |
| 4 | Commit que contiene esta actualización, identificable con `git log -1` al entregar M01 | docs(m01): registra créditos del aporte original pendientes de confirmación |

El cuarto commit incluye CREDITOS.md y esta actualización por instrucción expresa
del director. Su hash completo se entrega en el reporte final; no se incluye su
propio hash dentro del contenido que lo determina.

Etiqueta anotada `original-import`: objeto `785c6f46b2bd1ddbb80c594a01852176dbb21391`,
apunta al commit de importación `5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4`.
La autoría nominal y el consentimiento del compañero que proporcionó el original
siguen pendientes en CREDITOS.md.

### Validaciones y cierre

| Criterio | Estado registrado antes del commit documental final | Evidencia |
|---|---|---|
| A1 | PASS | SHA-256 del ZIP idéntico antes y después |
| A2 | PASS | Seis archivos importados, índice con exactamente seis entradas bajo el directorio original |
| A3 | PASS | Seis SHA-256 y seis blobs de índice coincidentes con el brief |
| A4 | PASS | Sin target/, .class ni .lst importados; búsqueda users/onedrive sin coincidencias en el código |
| A5 | PASS | Tipo tag y destino igual al commit de importación |
| A6 | NOT RUN | Verificación final de cuatro commits después de crear el cuarto; resultado en reporte final |
| A7 | PASS | Configuración conservada e identidad existente; sin atribución suplantada |
| A8 | NOT RUN | Contenidos extraídos literalmente del brief; comparación final en reporte final |
| A9 | NOT RUN | Comprobación de árbol limpio después del commit final; resultado en reporte final |
| A10 | PASS | Sin push ni operaciones remotas de escritura; remoto vacío verificado |
| Publicación segura | BLOCKED | Rutas personales en ESTADO_PROYECTO.md y M01_IMPLEMENTATION_BRIEF.md, incluidas en el historial M00 |
| Compilación y ejecución | NOT RUN | Excluidas de M01; pom original mantiene release 25; incompatibilidad conocida con Java 21 |

No se detectaron credenciales en la inspección de los archivos previstos. Se
detiene el push conforme a la orden del director: los documentos de planificación
contienen rutas absolutas del perfil y del equipo innecesarias para el repositorio
público. No se sanearon esos documentos ni se reescribió historia por cuenta propia.
Eliminar rutas solamente en un nuevo commit no las eliminaría del historial a publicar.
Se requiere una decisión del director sobre el saneamiento del historial local
antes de publicar, preservando la importación y sin mover la etiqueta unilateralmente.

PR: no creado. Publicación: bloqueada. Integración y aprobación: pendientes.
M01 no está cerrado. M02 no se ha iniciado. No se instaló Maven, no se generó wrapper,
no se modificó Java, paquetes, dependencias ni motor algorítmico.

## 10. Registro histórico de M01-HF01 — Sanitización del historial local

El director aceptó M01 y autorizó excepcionalmente reconstruir los cuatro
commits locales no publicados y recrear la etiqueta. El apartado 9 conserva
el registro histórico de M01; este apartado actualiza el bloqueo. M02 no iniciado.

- Respaldo privado completo de main, rama M01 y original-import, fuera del
  repositorio. Verificado mediante git bundle verify, recuperación en repositorio
  bare independiente y git fsck --full. Se conserva sin publicar su ubicación.
- SHA-256 del bundle: 39ec0a75fb84d59e857d85923223ebfa38d210d1d9c4dc18f928d54f88119ad1.
- Rutas del equipo y del perfil sustituidas por <RAIZ_REPOSITORIO> y <ZIP_ORIGINAL>
  en todas las versiones de ESTADO_PROYECTO.md y M01_IMPLEMENTATION_BRIEF.md.
  Los otros ocho documentos no requieren sustituciones de rutas personales.
- Método: índice temporal privado, reconstrucción de árboles y objetos commit,
  conservando mensajes, autores, committers y fechas. Etiqueta anotada recreada
  conservando mensaje y atribución, con nuevo destino. Cuatro responsabilidades
  conservadas: planificación, gitignore, importación y créditos.
- Integridad previa: seis SHA-256 y blobs, y SHA-256 del ZIP, coinciden con M01.
  No se editan originales; LF en pom.xml y CentroDistribucionColaCircular.java,
  CRLF en los cuatro Java restantes. Sin target, bytecode ni temporales versionados.
- No se detectaron credenciales. La publicación de la identidad personal de autor,
  committer y tagger requiere autorización explícita pendiente. No se cambió Git.
- Los nuevos hashes de los tres primeros commits y de la etiqueta figuran en §9;
  el cuarto se identifica por su mensaje para evitar autorreferencias imposibles.
  Referencias verificables: main, backend/m01-preservacion-original, original-import.
- Los objetos antiguos pueden permanecer en reflogs, referencias internas de la
  aplicación y almacenamiento local. No se afirma su eliminación física.
  Sólo se podrán publicar explícitamente las dos ramas y la etiqueta auditadas.
- Publicación: NOT RUN. Remoto vacío antes de reconstruir; sin escrituras remotas.
  A10 mantiene su significado previo a la publicación. PR no creado.
- Autoría nominal del compañero y consentimiento formal pendientes. La integración
  requiere merge commit y aprobación posterior del director.

Veredicto al finalizar la sanitización local: BLOCKED por autorización pendiente de la identidad Git. Resuelto en §11.
Las verificaciones finales A1–A10 y HF-01–HF-10 se reportan después de inspeccionar
las referencias reconstruidas; no se declara una publicación todavía no ejecutada.

## 11. M01-HF01 — Publicación segura y revisión

El director aprobó los resultados técnicos y autorizó expresamente publicar su
identidad Git existente como autor, committer y tagger. Se verificó que todos
los metadatos corresponden exclusivamente a esa identidad. No se reproduce aquí
el nombre ni el correo. No se autorizaron datos personales de terceros.

### Evidencia de cierre

- HF-01 PASS: respaldo privado conservado fuera del repositorio, con el SHA-256
  de §10; recuperación independiente validada nuevamente con git fsck --full.
- HF-02 PASS: las cuatro versiones completas, mensajes y metadatos fueron
  auditados; identidad autorizada, sin rutas personales ni credenciales detectadas.
- HF-03 PASS: los seis blobs originales coinciden en disco, índice, HEAD y etiqueta.
- HF-04 PASS: los seis SHA-256 y el del ZIP coinciden con las referencias de §9.
- HF-05 PASS: los cuatro commits conservan secuencia, responsabilidades y mensajes.
- HF-06 PASS: etiqueta anotada original-import intacta, con destino de §9.
- HF-07 PASS: ninguna de las tres referencias publicadas alcanza los cuatro
  commits anteriores a la sanitización. No se afirma su eliminación física local.
- HF-08 PASS: árbol limpio antes de publicar; el commit documental se verifica
  nuevamente al finalizar para confirmar que no quedan cambios pendientes.
- HF-09 PASS: documentación sin rutas personales y estado de publicación registrado.
- HF-10 PASS: comparación de referencias remotas tras publicar; sólo se enviaron
  main, backend/m01-preservacion-original y original-import. No se publicaron
  referencias internas de Codex, ramas de respaldo, archivos bundle ni temporales.

| Criterio M01 | Resultado final | Evidencia |
|---|---|---|
| A1 | PASS | SHA-256 del ZIP original intacto |
| A2 | PASS | Exactamente seis archivos originales |
| A3 | PASS | Seis blobs idénticos a las referencias |
| A4 | PASS | Sin target, bytecode ni rutas personales en originales |
| A5 | PASS | Etiqueta anotada apunta al commit de importación |
| A6 | PASS | Los cuatro commits previstos conservan orden y mensajes; actualización documental adicional autorizada y separada |
| A7 | PASS | Identidad legítima conservada; sin cambios de configuración Git |
| A8 | PASS | .gitignore y CREDITOS.md coinciden exactamente con el brief |
| A9 | PASS | Árbol limpio verificado antes de publicar; comprobación final tras el commit documental |
| A10 | PASS | Remoto vacío y ausencia de escrituras comprobados antes de publicar; las escrituras posteriores están expresamente autorizadas |

Se conservan los finales de línea originales: LF en pom.xml y la clase principal;
CRLF en los otros cuatro Java. Compilación y ejecución: NOT RUN por alcance de M01.
El pom continúa con release 25; no se cambió para adaptar el build a Java 21.

### Referencias y publicación

| Referencia / responsabilidad | Hash publicado |
|---|---|
| main / planificación | a56bfc826d341856d3a8df8d6619196bcb0dced4 |
| gitignore | 019dd9b9be6d3981e13916ddc73161ae1f832ce9 |
| importación original | 5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4 |
| créditos y registro de preservación | ee7b9483178b187e770cb6dbbe55f0f590884263 |
| original-import (objeto tag) | 785c6f46b2bd1ddbb80c594a01852176dbb21391 |

La rama backend/m01-preservacion-original incorpora después de estos cuatro
commits una actualización exclusivamente documental: este registro de publicación.
Se justifica porque el URL del PR y el resultado remoto sólo podían confirmarse
tras publicar. No modifica ni reescribe el commit de importación ni la etiqueta.
Su hash se obtiene con git log -1 de la rama al entregar el reporte final; se evita
incluir el hash del propio commit dentro del archivo que lo determina.

PR: [M01: preservación del código original](https://github.com/La-Gallada/DockFlow/pull/1).
Base: main. Origen: backend/m01-preservacion-original. Estado: abierto, sin fusionar.
La actualización documental se envía únicamente a esa misma rama mediante push
normal; el reporte final verifica que el HEAD remoto coincide con el local.

Veredicto: READY FOR REVIEW. Pendientes: aprobación del director e integración
mediante merge commit (sin squash ni rebase), confirmación nominal y consentimiento
del compañero autor original. El respaldo privado permanece conservado.
No se inició M02 ni se implementó JavaFX; no se cambió configuración Git,
visibilidad del repositorio ni los seis archivos originales.

## 12. Cierre de M01 y ejecución de M02

Los apartados 9–11 son registros históricos de M01 y sus hotfixes; este apartado
es el estado vigente. La orden del director autoriza el merge de M01 y M02,
incluido el ajuste del pom a Java 21, originalmente previsto para M03.
El roadmap v2.0 conserva la secuencia y M03 no se ha iniciado.

### Cierre de M01 — PASS

PR #1 integrado mediante merge commit 144672aa2fc0246ad7762ac2a421a6d890b01650.
Se comprobaron antes del merge base a56bfc826d341856d3a8df8d6619196bcb0dced4,
HEAD 668b1ee629057c88336847e42a680acae1b4b565, ramas esperadas y árbol limpio.
Después: GitHub merged=true; main local igual a origin/main; commit de importación
5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4 alcanzable; etiqueta anotada intacta.
M01 queda formalmente cerrado. El respaldo privado de M01 se conserva sin publicar.

### M02 — Entorno, decisiones y alcance

- Base inicial limpia: merge de M01. Rama backend/m02-build-reproducible.
- JDK/Javac 21.0.12.1. Maven global no disponible; JAVA_HOME de proceso inicialmente vacío.
- core.autocrlf=true procede del sistema y no fue modificado. El checkout inicial
  tenía CRLF; la política explícita de M02 evita depender de esa configuración.
- Maven 3.10.2 estable recomendado por Apache; Wrapper oficial 3.3.4 only-script.
  Distribución temporal validada por SHA-512 oficial y SHA-256 fijado en el wrapper.
- Pom: release 21, UTF-8, timestamp fijo y versiones explícitas de plugins de clean verify.
  Excepción de alcance autorizada por el director; sin cambios funcionales Java.
- README y plantilla de PR creados conforme al roadmap. .gitignore excluye también
  JAR, listados, cachés y bundles. No se añadió licencia propia, CI ni CODEOWNERS.

### Criterios y resultados

| Criterio | Estado | Evidencia |
|---|---|---|
| Wrapper con Maven fijado y Java 21 | PASS | mvnw.cmd -v y mvnw -v en Git Bash, workspace y clon |
| Build sin Maven global | PASS | clean verify mediante wrapper; cinco fuentes compiladas |
| Clon limpio | PASS | Clon --no-local, cachés wrapper y dependencias nuevas |
| Build reproducible | PASS | SHA-256 del JAR idéntico en workspace y clon |
| Normalización separada | PASS | Commit específico; diff sin cambios lógicos |
| Integridad de original-import | PASS | Seis blobs crudos y SHA-256 originales; etiqueta intacta |
| Demostraciones originales | PASS | Menú con entradas 6/0 y PruebaConsola; salida 0 |
| Pruebas automatizadas | NOT RUN | No existen; Surefire informa No tests to run |
| Rechazo de distribución con checksum incorrecto | PASS | Windows y Git Bash, copias temporales |
| Exclusión de artefactos | PASS | target, .class y JAR ignorados; ninguno versionado |
| Finales de línea | PASS | LF en fuentes, XML, Markdown y mvnw; checkout CRLF en mvnw.cmd |
| Linux/macOS nativos | NOT RUN | Script POSIX verificado en Git Bash sobre Windows |

Comandos, versiones de plugins, checksums, fuentes oficiales y limitaciones en
[BUILD.md](../BUILD.md). El resultado BUILD SUCCESS no se presenta como éxito de
pruebas JUnit. Se mantienen los defectos funcionales originales, incluido CP-04
parcial y fallo de consola ante EOF. La salida se verificó con stdout/stderr UTF-8.

### Commits y publicación

- b2d387985070944285cf16a900f67be504c17a5f: política de finales de línea y normalización.
- 24bd61d96cdc9e09b230bff842413cb0cf07c673: wrapper, exclusiones y compatibilidad Java 21.
- El commit que incorpora esta sección documenta el build y el cierre de M01;
  su hash se obtiene en el historial, sin autorreferencias imposibles.

Publicación realizada exclusivamente en backend/m02-build-reproducible. PR abierto:
[M02: repositorio y build reproducible con Java 21](https://github.com/La-Gallada/DockFlow/pull/2).
Base main; sin fusionar. No se publicaron referencias internas ni artefactos.
Riesgos pendientes:
créditos nominales y consentimiento, revisión del director, cobertura automatizada
y portabilidad nativa pendientes. El paquete de distribución del wrapper sólo
publica SHA-1; se contrastó por HTTPS y se compararon los scripts oficiales.
Maven sí está protegido por SHA-512 oficial y SHA-256 fijado. Firmas OpenPGP: NOT RUN.

No se modificaron configuraciones globales, paquetes, motor ni reglas de negocio.
No se creó arquitectura multimódulo ni funcionalidades de M03.

### Registro final de publicación de M02

Commit documental principal: e392bea440999befef634dcd09badd1698eb26d2.
Este último commit documental registra el URL del PR después de su creación;
no cambia el build validado ni la normalización. Su hash se obtiene con git log -1
al entregar el reporte, evitando autorreferencias. Se publica con push normal sólo
en la misma rama M02 y se comprueba coincidencia del HEAD local/remoto.

main permanece en 144672aa2fc0246ad7762ac2a421a6d890b01650; la etiqueta original-import
permanece en el objeto 785c6f46b2bd1ddbb80c594a01852176dbb21391 y apunta a
5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4. El PR #1 está merged; el PR #2 queda abierto.

Veredicto M02: READY FOR REVIEW. La aprobación e integración quedan pendientes.
No se inició M03. No se eliminó el respaldo privado de M01.

## 13. Cierre de M02 y ejecución M03 — 2026-12-02

### Integración y estado inicial

PR #2 abierto hacia main, rama backend/m02-build-reproducible, HEAD
`f9679b745b498361884f977dc71761b28df64299`, base
`144672aa2fc0246ad7762ac2a421a6d890b01650`: PASS. Árbol limpio y criterios M02
revisados. Merge autorizado: `9c3468a8bbbba0fcf573fc28cde751bb3f53eac3`.
PR #2 merged, main local igual a origin/main, original alcanzable y tag intacto:
PASS. **M02 cerrado** tras estas comprobaciones.

### Implementación y commits

| Commit | Responsabilidad |
|---|---|
| `296ac46ddda09c15ce10cf26d188098fbe09fd8f` | Seis movimientos puros, similitud 100%; estado intermedio puede no compilar |
| `70f820ce4bca0a0bd69f7fa03057fa657049e8cc` | Sólo declaraciones package e imports propios |
| `054ab3d5a1d24e83a5abc3a4e46ab6b52928098d` | Padre y dos módulos; JavaFX/JUnit y versiones centralizadas |
| `541fc917ce54b3f51483a58f024181a9e6498d0e` | Seis pruebas JUnit de caracterización |
| `fdc014e73d0eb420b34d52296930b9b8460463d3` | CI JDK 21 Windows/Linux |

El commit documental posterior se identifica con `git log`; no se incluye su
propio hash dentro del archivo que contiene. CI tiene commit propio por su
responsabilidad diferenciada, conforme al roadmap.

### Criterios M03 y evidencias

| Criterio | Resultado | Evidencia |
|---|---|---|
| Reactor desde clon limpio | PASS | clean verify con wrapper y repositorio Maven nuevos |
| Core independiente sin JavaFX | PASS | clean verify sólo core; imports y árbol de dependencias; Enforcer transitivo |
| Seguimiento de movimientos | PASS | git log --follow de las cinco clases alcanza original-import |
| Infraestructura UI y secuencia | PASS | install core -am, luego compile UI; alternativa autorizada documentada |
| Arranque gráfico | NOT RUN | No hay clase ejecutable; prohibido declararlo aprobado artificialmente |
| Caracterización CP-01..04 | PASS | 6 pruebas, 0 fallos/errores/omitidas; mismas aserciones antes/después |
| Conservación funcional | PASS | Igualdad de cinco fuentes salvo package/imports y de ambas salidas de consola |
| Integridad histórica | PASS | Seis blobs y SHA-256, objeto/destino del tag y ZIP coinciden |
| Wrapper y finales de línea | PASS | Sin cambios frente a main de M02 |
| Ausencia de duplicados y artefactos | PASS | Cinco clases originales únicas; target/bytecode ignorados |
| CI Windows/Linux | PASS | Workflow 46951089986 completado con éxito; logs de ambos SO: core y reactor BUILD SUCCESS, 6/6 pruebas |
| Publicación M03 | PASS | Privacidad auditada en los seis commits; sólo rama M03 publicada; PR #3 abierto hacia main |

Detalle de versiones, comandos, tests, clon y límites: docs/BUILD.md.
Arquitectura, árbol y responsabilidades: README.md y docs/ARCHITECTURE.md.
La matriz y los riesgos se actualizan sin declarar resueltos los defectos de M00.
No se implementó GUI, no se cambió la lógica del motor/servicio ni se inició M04.
La atribución nominal original y el consentimiento siguen pendientes.

### Publicación y revisión

PR [#3](https://github.com/La-Gallada/DockFlow/pull/3), abierto hacia main desde
backend/m03-arquitectura-multimodulo. Commit documental previo:
`c406a1ef63415a500026f8a7dac008d1d261eb4f`.

CI [46951089986](https://github.com/La-Gallada/DockFlow/actions/runs/46951089986),
HEAD `c406a1ef63415a500026f8a7dac008d1d261eb4f`: conclusión global success.
Logs de Linux (job 143712235988) y Windows (job 143712236546) verifican núcleo
independiente y reactor con BUILD SUCCESS, seis pruebas y cero fallos/errores/omitidas
en cada ejecución. Los pasos del otro SO se omiten deliberadamente en cada job.

Este commit adicional sólo registra publicación y resultados observados; no altera
fuentes, POM, pruebas ni CI. Su propia nueva ejecución de CI se verifica después
del push y se informa en el reporte final para evitar una referencia autorreferencial.
main permanece en el merge de M02; original-import permanece intacta. Árbol limpio
antes de esta actualización documental. No se publicaron otras ramas, etiquetas,
respaldos ni referencias internas. No se utilizó force-push.

**Veredicto: READY FOR REVIEW.** M03 no está integrado ni cerrado formalmente.
PR pendiente de aprobación del director; no se fusiona. M04 no iniciado.

## 14. Cierre M03 y candidato M04 — 2026-12-02

### Cierre verificado de M03

PR #3 abierto hacia main, rama backend/m03-arquitectura-multimodulo, HEAD
`7c6dc10380f23fa54e68ed6fc3f4563136e58d31`, base
`9c3468a8bbbba0fcf573fc28cde751bb3f53eac3`: PASS. CI 46951659427 Windows/Linux
PASS; árbol limpio, sin cambios inesperados y tag intacto.
Merge commit autorizado: `d5c1217dee58279f1a46196ecf36cbd2c3f416f2`.
PR #3 merged confirmado; main local/remoto coinciden; original alcanzable: PASS.
**M03 cerrado** sólo después de estas verificaciones.

### Alcance del candidato M04

Contrato en docs/CONTRATO_INTEGRACION.md: candidato a v1.0, no aprobado. Se
prioriza diseño/documentación según la orden actual. El roadmap M04 completo
incluye interfaces/DTO con JavaDoc y pruebas: pendientes dentro de M04, no se
simulan con stubs, null ni implementaciones vacías. Tampoco se crea contrato-v1.0.
La ruta solicitada docs/ reemplaza la ubicación prevista inicialmente en planning.

Propuestas: c=1..20, UI8, dataset15, reingreso permitido, duplicados sólo en espera,
formatos exactos/Locale.ROOT, error conjunto estable, snapshots y atomicidad,
semántica de carga repetida y cursor/PRNG, confirmación UI, servicio de un hilo.
Se distingue cada propuesta de los requisitos docentes y las decisiones ya aprobadas.

Hallazgo de secuencia DT-40: M06 operaciones frente a dataset M07; decisión
explícita pendiente antes de cerrar M04. R-12 historial auxiliar no aprobado por
el docente. E1/E2 y auditoría independiente no se registran como aprobaciones.

### Validaciones de esta entrega

| Validación | Resultado | Evidencia |
|---|---|---|
| Consulta de fuentes | PASS | Roadmap2.0, decisiones, preliminar, responsabilidades, matriz, riesgos, arquitectura y texto completo del DOCX académico |
| Cobertura RF-01..06 | PASS documental | Matriz contractual §9 con operación, DTO, control, éxito/error y aceptación visual |
| Coherencia contractual | PASS revisión local | Firmas/tipos/nulos, códigos, mensajes, precedencia, carga repetida, simulador y complejidad definidos; DT-40 pendiente de decisión de secuencia |
| Ejemplos circulares c=3 | PASS | Diez estados verificados por script: índices, último, ocupación/nulls y orden FIFO |
| Dataset propuesto | PASS | Quince filas, placas únicas, formatos, horas y longitudes válidas; sólo documentación |
| Ejemplos Java21 temporales | PASS | javac --release21; horas válidas/inválidas, Locale.ROOT bajo locale turco y c=1 |
| Núcleo independiente | PASS | mvnw.cmd -B -ntp -pl dockflow-core clean verify |
| Reactor | PASS | mvnw.cmd -B -ntp clean verify |
| JUnit existente | PASS | 6 pruebas, 0 fallos, 0 errores, 0 omitidas en ambos builds |
| Pruebas DTO/servicio candidato | NOT RUN | No existen tipos/implementación nuevos; no confundir JUnit M03 con cumplimiento del contrato |
| Preservación ejecutable | PASS | Diff vacío en core/UI, POM, wrapper y CI frente a main M03 |
| Independencia JavaFX | PASS | Sin nuevas dependencias/imports; Enforcer transitivo aprobado |
| original-import | PASS | Objeto/destino intactos, original alcanzable; sin nuevas etiquetas |
| CI de rama M04 | PASS | Run 46954914505: Linux31s y Windows41s, sobre 32fbdf2; el commit final sólo registra evidencia |
| Aprobaciones Claude Opus/E1/E2 | NOT RUN | Revisión humana pendiente; M04 no cerrado |

Archivos nuevos: contrato, M05_IMPLEMENTATION_BRIEF y M06_IMPLEMENTATION_BRIEF.
Actualizados: decisiones, matriz, riesgos, estado, arquitectura y enlace desde
preliminar. No se alteraron fuentes Java, pruebas, POM ni configuración del build.
No se inició M05/M06; sólo se prepararon sus instrucciones para autorización posterior.

### Publicación del candidato y commits

PR [#4](https://github.com/La-Gallada/DockFlow/pull/4) hacia main; no fusionado.
Sólo rama backend/m04-contrato-integracion publicada; sin force-push ni etiquetas.
[CI 46954914505](https://github.com/La-Gallada/DockFlow/actions/runs/46954914505):
PASS Windows/Linux, HEAD `32fbdf2b130a796cc0bae9b01d7be9376f8ae05f`.

| Commit | Responsabilidad |
|---|---|
| `8f9c2a1940d86c18ef858aa279251e3a54bd39b4` | Candidato contractual, decisiones propuestas y enlace desde preliminar |
| `ef55bd394a9568c65f7644d247ba4b9a6ac1304b` | Briefs M05/M06, sin ejecución |
| `32fbdf2b130a796cc0bae9b01d7be9376f8ae05f` | Cierre M03, arquitectura, matriz, riesgos y validaciones |

Este commit adicional documenta PR/CI ya observados; su hash se obtiene con git log,
no se incluye autorreferencia. La CI del HEAD definitivo se verificará tras publicar
esta actualización y se registrará en el reporte final/PR. Árbol limpio antes de
la actualización; fuentes, POM, dependencias y workflow permanecen idénticos a main.
Los seis SHA-256/blobs de la importación también fueron revalidados en esta entrega.

**READY FOR CONTRACT REVIEW**, no cierre de M04. Pendientes: auditoría Claude Opus,
aprobación E1/E2, DT-40 y aceptación del historial auxiliar; materialización de
interfaces/DTO y pruebas dentro de M04 antes de su cierre. No se creó contrato-v1.0
ni se inició M05/M06. El visto bueno técnico de CI no representa aprobación humana
ni prueba del comportamiento contractual todavía inexistente.

## 15. M04-HF01 — auditoría aplicada y materialización

Reporte original M04-AUD01 leído íntegramente;21 secciones confirmadas. No se
versiona el adjunto que contiene una ruta personal. Hallazgos y evidencia completa:
[M04_HF01_TRAZABILIDAD](M04_HF01_TRAZABILIDAD.md), AUD-01..18 sin omisiones.

Inicio verificado: HEAD5eee1c6511bfed7c44dfe6526b4c4950b66df993, base/main
d5c1217dee58279f1a46196ecf36cbd2c3f416f2, rama existente limpia y PR #4 abierto.
Autorización técnica: final de Vehiculo y DT-40 (dataset/carga completos M06,
simulador/consola/integrales M07). No representa aprobación final de E1/E2.

PASS local: core y reactor clean verify,160 pruebas (154 nuevas+6 originales),
0 fallos,0 errores,0 omitidas; dependency:tree sin JavaFX; Enforcer PASS; doclint
PASS; cuatro arreglos con copias probadas en constructor/accesor; firmas y constantes
por reflexión; I1–I11 con negativos; Vehiculo sólo final. No se alteran algoritmos,
Gestor, consola, seis tests anteriores, POM, wrapper ni workflow. Los100000 pasos
reportados por Claude son un arnés temporal externo, no suite versionada del proyecto.

Original-import conserva objeto785c6f46b2bd1ddbb80c594a01852176dbb21391 y destino
5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4; seis blobs y SHA256 revalidados.
No nuevas etiquetas. Publicación HF01 y CI verificadas; detalle al final de esta sección.

El trabajo funcional de AUD-01/02/11/16/17 se implementará en M06; AUD-07 y cursor
real en M07; AUD-12 control ampliado en M05; AUD-15 leyenda visual en M10.
R-12/13 y créditos siguen pendientes. M04 no cerrado; no se inicia otro milestone.

### Publicación HF01 y CI

PR [#4](https://github.com/La-Gallada/DockFlow/pull/4) actualizado, abierto y sin
fusionar. Rama local/remota backend/m04-contrato-integracion publicada mediante
push explícito, sin force-push ni referencias internas.
Commit de resultados: `551686a908dee41f12cbc5bafa503b464b7dfecc`.
[CI 46961766144](https://github.com/La-Gallada/DockFlow/actions/runs/46961766144):
PASS Linux28s y Windows39s; logs verifican160 pruebas/0 fallos/0 errores/0 omitidas
en core independiente y reactor. El commit documental que incorpora esta evidencia
no cambia código/tests/configuración; su CI se contrasta después del push y se
registra en PR/reporte final, sin una autorreferencia imposible en este archivo.

**READY FOR FINAL CONTRACT REVIEW.** Los siete P1 tienen corrección M04 y los18
hallazgos están trazados. M04 no cerrado: faltan aprobación explícita escrita E1/E2
sobre HEAD final, integración y etiqueta autorizadas. R-12/R-13/autoría siguen
pendientes. No se iniciaron M05/M06/M07. No se publicó el adjunto con ruta personal.

## 16. Autorización definitiva M04 — 2026-12-02

Confirmación conjunta del director para HEAD60a31a44142f6fe3ce573ce737b0fde6d473adb3,
sin revisiones individuales inventadas. Véase M04_APROBACION.md. Contrato v1.0
aprobado por el equipo; cierre pendiente de CI del commit documental, merge y etiqueta.
Se autoriza M05 sólo después del cierre verificado. R-12 y créditos siguen pendientes.

## 17. Cierre M04 e implementación M05 — 2026-12-02

M04 cerrado tras CI PASS del commit documental a481f0d, merge14b1990, main sincronizado
y etiqueta anotada verificada. M05: 200 pruebas JUnit PASS (160 existentes+40 nuevas),
180000 operaciones del oráculo por ejecución, seis negativos AST y dos positivos PASS.
Ver M05_EVIDENCIAS.md para semillas, comandos, límites, integridad y publicación.
M06 no iniciado; no se implementaron servicio contractual, simulador, dataset ni UI.

## 18. Publicación y CI M05

PR #5 abierto: https://github.com/La-Gallada/DockFlow/pull/5.
CI46965558368 sobre a28973e2d36f897dd89dbf96afabcf924027f7e1: PASS Linux34s/Windows54s.
Clon independiente de ese commit: PASS reactor200/0/0/0 y control AST/autoprueba.
El último commit sólo registra evidencia y corrige estados documentales; su CI se
verifica antes de finalizar y queda enlazada en el PR/reporte, evitando autorreferencias.
Veredicto: READY FOR REVIEW. No se fusiona M05 ni se inicia M06.

## 19. Cierre M05 e implementación M06 — 2026-12-02

Esta sección prevalece sobre los estados históricos anteriores. PR #5 MERGED:
`b912194051ebb002a77ea6c47594625ea0b830ae`; main local/origin/main sincronizados,
CI46965916485 verificada y etiquetas intactas. M05 cerrado.
M06: Gestor implementa las ocho operaciones; validador interno, historial manual,
reporte, dataset único15 y consolas adaptadas. Core/reactor: PASS401/0/0/0,
200 ejecuciones previas preservadas. AST23 fuentes, self-test6 negativos/2 positivos,
Enforcer, dependencia sin JavaFX, JavaDoc y ambas consolas PASS.

Contrato congelado, motor, modelo, DTO, POM y wrapper sin cambios. API heredada
retirada. M06 pendiente de publicación/revisión; estado final en M06_EVIDENCIAS.md.
M07 sólo tiene brief preparado, sin implementación. No se modifica ninguna etiqueta.
R-12/R-13, créditos nominales y DT-33 siguen pendientes. No se inventa aprobación docente.

## 20. Publicación M06

PR #6 abierto hacia main: https://github.com/La-Gallada/DockFlow/pull/6.
Clon independiente ea2c1e335abb364993bf2cde0dcac84b361c55fb PASS401/0/0/0,
AST y autoprueba. CI46970651365 PASS Linux28s/Windows39s, core y reactor401/0/0/0
por sistema. Evidencia detallada en M06_EVIDENCIAS.md. Rama publicada exclusivamente,
contrato y etiquetas intactos. El commit documental de evidencia se verifica en CI
antes de entregar; su referencia final se registra en PR/reporte.
M06 listo para revisión técnica, sin fusionar; no se inicia M07. Historial auxiliar
pendiente de aceptación docente; créditos nominales todavía pendientes.

## 21. Cierre efectivo M06 e inicio autorizado M07

PR #6 MERGED mediante 1f5fba085374755ece069510a31e4df0b2ff3346, tras verificar
HEAD5215bc57491533717ea057f7e84eb318218b75c0, baseb912194, CI46970980701 PASS
Windows/Linux, árbol limpio y ambas etiquetas intactas. main local/origin/main
sincronizados y original-import alcanzable. M06 cerrado por autorización del director.
Rama backend/m07-simulacion-pruebas-integrales creada desde ese merge.

## 22. Implementación M07

Simulador por pasos y ConsolaDemo implementados; M06 cerrado. PASS local core/reactor
429/0/0/0 (401 anteriores+28 nuevas); AUD-07 y reinicios independientes. Oráculo M05
180000 operaciones intacto;20 escenarios M07 contrastan6000 intentos con Random
separado y servicio manual. AST25 fuentes, self-test6 negativos/2 positivos PASS.
No se modifica contrato ni etiquetas. Publicación y CI finales en M07_EVIDENCIAS.md.
M08_AUDIT_BRIEF preparado únicamente; M08 no iniciado, no backend-v1.0, no GUI.

## 23. Publicación M07

PR #7 abierto: https://github.com/La-Gallada/DockFlow/pull/7.
Clon4fb08554ea6cab6c264eb5f3289bcd977822ce88 PASS429/0/0/0 y AST/autoprueba.
CI46974668132 PASS Windows43s/Linux42s,429/0/0/0 en core y reactor por SO.
Ver M07_EVIDENCIAS.md. El HEAD documental final se comprueba también en CI y se
registra en el PR/reporte. M07 listo para revisión, sin fusionar. M08 no iniciado;
no se declara BACKEND READY ni se crea backend-v1.0. Pendientes humanos conservados.

## 24. Cierre M07 y preparación de traspaso M08-B

M07 integrado mediante927b5477e07f92ccb9fb863041d8d5ca627f8ef3, main sincronizado,
429/0/0/0 sobre el merge y CI46976108160 PASS Windows/Linux. Auditoría M08-AUD01
recibida del director: condiciones documentales,0 P0/P1; evidencia externa atribuida
sin publicar rutas privadas ni incorporarla al conteo JUnit.
M08-01 JavaDoc corregido sólo en comentarios. Seis documentos de integración,
requisitos, pruebas, notas, traspaso y prompt E2 preparados. M08-03/04/05 documentados.
M08-06 aceptación real E2 PENDIENTE: vista mínima, commit, arranque, resultados,
confirmación y autorización posterior del director sin completar artificialmente.
No se inicia M09, no UI, no release ni backend-v1.0. Detalle en TRASPASO_BACKEND.md.

Validación M08-B: core/reactor PASS, 429/0/0/0; AST/autoprueba/Enforcer PASS;
ejemplo de integración y ConsolaDemo PASS. Doclint completo genera 52 advertencias
(exit 0; -Werror FAIL); criterio 7 parcial. CI final y PR se registran en el PR de la rama.

## 25. M08-HF01 — criterio 7 satisfecho

Base del hotfix: 8190212d069b23cc918e6530c87b278f8adaf0d2, misma rama y PR #8.
JavaDoc completo -Xdoclint:all -Werror: de 52 advertencias a cero, salida 0.
Core/reactor: 429/0/0/0; Enforcer, AST y autoprueba PASS.
Dieciséis fuentes documentadas; excepción expresa del director para declarar
dos constructores públicos vacíos de consola, equivalentes a los implícitos.
Comparación léxica con sólo esa excepción y 26 clases idénticas con -g:none.
Criterios 1–8 PASS; 9 revisión de notas pendiente, 10 aceptación real E2 pendiente.
Evidencias y CI final en TRASPASO_BACKEND y PR #8. Sin cierre de M08 ni etiqueta.
## Estado vigente M14-HF01 (2026-12-03)

Prevalece sobre los estados históricos de este archivo. M12 integrado; M13 PR #15
abierto al iniciar esta corrección. M14-AUD01 emitió FINAL AUDIT APPROVED WITH
CONDITIONS sobre 530ac9b; no es aceptación académica. Rama de corrección desde ese
candidato, sin merge propio. Alcance: JavaDoc UI, preparación nativa del foco,
recorte lateral, guía de pruebas, auditoría y equipo de tres integrantes.

Consultar AUDITORIA_FINAL.md para resultados actuales y límites. Se conservan
core, contrato, dependencias, recursos e historia de Val. M15 no iniciado; no hay
release ni cierre humano de M08. Los créditos públicos nominales fueron autorizados
expresamente para CREDITOS.md y Acerca; documentos universitarios nominales privados.
