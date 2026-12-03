# Compilación reproducible — evidencia histórica y actualización M06

## Estado vigente de arranque

La UI está implementada; las referencias a ausencia de clase gráfica en M03 son
históricas. M12 verificó arranque real y cierre normal mediante `javafx:run`.
Desde la raíz, instalar core y luego ejecutar UI:

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core -am install
.\mvnw.cmd -pl dockflow-ui javafx:run
```

No añadir `-am` al segundo comando. Resultados actuales y límites en
[ACEPTACION_GRAFICA_M12](planning/ACEPTACION_GRAFICA_M12.md); documentación
académica en [M13](tecnico/README.md).

Validación local: 2026-12-02. M02 está integrado mediante PR #2, merge
`9c3468a8bbbba0fcf573fc28cde751bb3f53eac3`. La versión M02 de este documento
permanece en ese commit. M03 conserva el wrapper y la política de finales de línea.

## Versiones

| Componente | Versión exacta |
|---|---|
| Java / Javac local | Oracle 21.0.12.1 (21.0.12.1+1-LTS-4) |
| Java CI | Temurin 21 (parche resuelto por setup-java) |
| Maven / Wrapper only-script | 3.10.2 / 3.3.4 |
| JUnit Jupiter / Platform | 5.13.4 / 1.13.4 |
| JavaFX controls, graphics, base | 21.0.13 |
| javafx-maven-plugin | 0.0.8 |
| clean / resources / compiler | 3.4.1 / 3.3.1 / 3.14.1 |
| surefire / jar | 3.5.4 / 3.4.2 |
| enforcer / dependency / install | 3.6.2 / 3.8.1 / 3.1.4 |

JUnit 5.13.4 corresponde a la línea JUnit 5 requerida y es compatible con Java 21.
JavaFX 21.0.13 pertenece a la línea 21 requerida; su existencia y artefactos se
contrastaron con Maven Central. Las versiones están centralizadas en el padre.
JUnit sólo se declara en core con scope test; JavaFX únicamente en UI. El padre
mantiene release 21, UTF-8 y outputTimestamp `2026-12-02T00:00:00Z`.

## Comandos desde la raíz

```powershell
java -version
javac -version
.\mvnw.cmd -v
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core -am install
.\mvnw.cmd -B -ntp -pl dockflow-ui compile
.\mvnw.cmd -B -ntp -pl dockflow-core dependency:tree
.\mvnw.cmd -B -ntp -pl dockflow-ui dependency:tree
'6','0' | java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.CentroDistribucionColaCircular
java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.PruebaConsola
```

En Unix: `./mvnw -B -ntp clean verify` y
`./mvnw -B -ntp -pl dockflow-core clean verify`. `verify` incluye las pruebas;
para sólo ejecutarlas: `./mvnw -B -ntp -pl dockflow-core test`.

Instalar core y el padre antes de compilar UI aisladamente permite resolver su
SNAPSHOT. El reactor completo resuelve la dependencia sin una instalación previa.
La secuencia futura de `javafx:run` está en el README; no debe ejecutarse con `-am`.
No existe aún la clase gráfica configurada y no se afirma que el arranque funcione.

## Resultados locales históricos M03

| Validación | Resultado | Evidencia |
|---|---|---|
| Versiones Java/Javac/Wrapper | PASS | Versiones de la tabla |
| Reactor Windows | PASS | Padre, core y UI: BUILD SUCCESS |
| Núcleo independiente | PASS | clean verify sin construir UI; Enforcer aprobado |
| Instalación core + compilación UI | PASS | Resolución intermodular; UI: No sources to compile |
| Reactor con script Unix en Git Bash | PASS | BUILD SUCCESS, seis pruebas |
| Pruebas JUnit migradas | PASS | 6 ejecutadas, 0 fallos, 0 errores, 0 omitidas |
| Mismas pruebas contra fuentes de M02 | PASS | 6/6 mediante Console Launcher temporal |
| Menú original (6, 0) | PASS | Salida idéntica antes/después: 1809 caracteres |
| PruebaConsola | PASS | Salida idéntica antes/después: 1574 caracteres |
| Clon limpio, cachés nuevas | PASS | Primero core, después reactor; 6/6 en ambos |
| JavaFX en core | PASS | Sin imports; árbol sólo JUnit test; Enforcer transitivo |
| Dependencias UI | PASS | core + controls → graphics → base, versión 21.0.13 |
| Colecciones prohibidas como motor | PASS | Arreglo manual preservado; inspección y CI |
| Duplicados y artefactos | PASS | Cinco clases originales únicas; target y bytecode excluidos |
| Comparación de fuentes | PASS | Iguales salvo package e imports propios; comentarios intactos |
| Seguimiento Git de cinco fuentes | PASS | git log --follow alcanza original-import |
| Integridad histórica | PASS | Objeto/destino, seis blobs y SHA-256 originales idénticos |
| Ejecución gráfica / javafx:run | NOT RUN | No existe aplicación gráfica; alcance autorizado |
| CI Windows/Linux | PASS | Run 46951089986: core y reactor, 6/6 en cada SO; detalle en ESTADO_PROYECTO |

Se creó un clon con `git clone --no-local --single-branch --no-tags`, en el commit
`fdc014e73d0eb420b34d52296930b9b8460463d3`, sin compartir objetos. MAVEN_USER_HOME
y `-Dmaven.repo.local` apuntaron a directorios temporales nuevos, sólo para esa
validación. Los cambios posteriores previstos son documentales.

La comparación anterior a la migración se ejecutó fuera del repositorio, con
las fuentes de main de M02 y las mismas seis pruebas, adaptando únicamente su
package/imports. Console Launcher 1.13.4 se verificó contra SHA-256 oficial:
`3fdfc37e29744a9a67dd5365e81467e26fbde0b7aa204e6f8bbe79eeaa7ae892`.
No se versionó el launcher ni la copia de fuentes. Pruebas: instanciación vacía,
encolar/consultar/desencolar, rechazo de cola llena (CP-01), reutilización (CP-02),
FIFO tras reutilización (CP-03), vaciar y llenar de nuevo (CP-04).

Las demostraciones originales imprimen resultados; no son pruebas automatizadas.
Su CP-04 sigue reinsertando dos vehículos de capacidad tres. La prueba JUnit
independiente verifica dos ciclos completos sin modificar esa demostración.

## CI y preservación

GitHub Actions ejecuta core y luego reactor con JDK 21 en Windows y Linux para
PR hacia main y push a main. Permisos: contents: read; sin secretos ni credenciales
persistidas. checkout 7.0.1 y setup-java 6.3.0 están fijados por SHA completo.
No se configura CODEOWNERS ni protección de ramas. La CI comprueba ausencia de
referencias JavaFX y colecciones prohibidas en el motor; Enforcer verifica también
las dependencias transitivas de core.

La política M02 sigue intacta: LF para fuentes y scripts Unix, checkout CRLF para
cmd/bat, mvnw ejecutable 100755. La etiqueta `original-import` mantiene objeto
`785c6f46b2bd1ddbb80c594a01852176dbb21391` y destino
`5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4`. Se verificaron blobs crudos con
`git cat-file`, sin filtros. Las seis referencias completas están en
[M01_IMPLEMENTATION_BRIEF](planning/M01_IMPLEMENTATION_BRIEF.md).
ZIP original SHA-256: `8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971`.

## Límites

M06 corrige EOF y validación del servicio con pruebas contractuales reales. Historial auxiliar pendiente de aceptación docente; no hay GUI. El simulador se incorporó posteriormente en M07.
Se necesita red la primera vez y un JDK 21 instalado. No se fija el parche del
JDK de CI: no se afirma equivalencia binaria entre todos los SO o parches Java.
No se cambió configuración global ni se instaló Maven globalmente.

## Integridad de herramientas

- Distribución: `https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.2/apache-maven-3.10.2-bin.zip`.
- SHA-512 contrastado con el archivo oficial de downloads.apache.org:
  `a24007fbf26eb885de8ba07c54fa05bb12e97082d16bfcd37283708b9db60232768435a0165ef0ed7c1309af843c11bf797f9959b9ca0a7343b055a165d8761c`.
- SHA-256 fijado en distributionSha256Sum:
  `7d69999d218e025cf1c14691ba748a09706e47999bd505009403cef9d757c2df`.
- Scripts comparados byte a byte con el paquete oficial
  `org.apache.maven.wrapper:maven-wrapper-distribution:3.3.4:only-script`.
  Su checksum publicado disponible es SHA-1:
  `640f7c39ee902b630ada7e77086a6ddb9fceae56` (PASS). El endpoint SHA-512 respondió 404.
  SHA-256 calculado del paquete:
  `6cb584c2bc907b849a0b931d8266d3ff3214cdd3127115ed4f49fb7176413d36`.
- La modalidad only-script no usa maven-wrapper.jar; wrapperSha256Sum no aplica.
  Los avisos de licencia de Apache en los scripts se conservan; no se añade una
  licencia propia para el código del proyecto.
- `.mvn/maven.config` activa `--strict-checksums` para descargas de Maven.
- Prueba negativa en copias temporales, con caché vacía y SHA-256 deliberadamente
  incorrecto: ambos scripts rechazaron la distribución con código distinto de cero.

La comprobación del wrapper ocurre al descargar; una distribución ya extraída en
caché se reutiliza. La caché local debe ser de confianza. Se comprobaron checksums
publicados sobre HTTPS, no firmas OpenPGP. No se versionaron distribuciones ni cachés.

## Fuentes oficiales

- [Maven Wrapper](https://maven.apache.org/tools/wrapper/).
- [Builds reproducibles](https://maven.apache.org/guides/mini/guide-reproducible-builds.html).
- [JUnit 5.13.4](https://docs.junit.org/5.13.4/user-guide/).
- [JavaFX con Maven](https://openjfx.io/openjfx-docs/maven).
- [JavaFX 21.0.13 en Central](https://repo.maven.apache.org/maven2/org/openjfx/javafx-controls/21.0.13/).

## Validación actual M04-HF01

La evidencia M03 anterior es histórica. El hotfix añade pruebas de DTO y firmas sin
cambiar POM, dependencias, wrapper ni CI. Comandos actuales: los mismos clean verify
de core y reactor. Resultados de la suite y CI final: [trazabilidad HF01](planning/M04_HF01_TRAZABILIDAD.md).
JavaDoc contractual se verificó con JDK21 y doclint, en un directorio temporal.

## Validación M06

Mismos comandos, POM, wrapper y dependencias. PASS core independiente y reactor:
401 ejecuciones JUnit, 0 fallos/errores/omitidas. Las200 anteriores se conservan.
AST PASS23 fuentes y autoprueba6 negativos/2 positivos. Enforcer y dependency:tree
confirman independencia de JavaFX. Ambas consolas adaptadas pasan, incluido EOF.
JavaDoc de servicio/dataset: JDK21, UTF-8, -private -Xdoclint:all,-missing, salida
temporal. No se cambian PATH ni JAVA_HOME ni se instala Maven globalmente.

Para repetir el control adicional desde la raíz:

```powershell
java tools/VerificarFuentes.java --self-test
java tools/VerificarFuentes.java
```

Detalle de suites, clon independiente y CI en
[M06_EVIDENCIAS](planning/M06_EVIDENCIAS.md). Los resultados históricos anteriores
no se presentan como mediciones nuevas de M06. Arranque gráfico: NOT RUN.

## M07 — comandos y resultados

Mismos clean verify de core/reactor:429/0/0/0 PASS. AST25 fuentes/self-test PASS;
Enforcer y dependencia sin JavaFX conservados. ConsolaDemo no requiere stdin:

```powershell
java '-Dstdout.encoding=UTF-8' -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.ConsolaDemo
```

JavaDoc de las dos clases nuevas con JDK21 y -Xdoclint:all. Clon/CI y limitaciones
en planning/M07_EVIDENCIAS.md. No se cambian versiones ni dependencias.
