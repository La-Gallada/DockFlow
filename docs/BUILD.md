# Compilación reproducible — M02

Validación realizada el 2026-12-02. No constituye una release ni evidencia de una
suite JUnit: actualmente no existe src/test y Surefire informa `No tests to run`.

## Entorno y versiones fijadas

| Componente | Versión |
|---|---|
| Java / Javac | Oracle JDK 21.0.12.1, runtime 21.0.12.1+1-LTS-4 |
| Maven | 3.10.2 |
| Maven Wrapper Plugin / scripts | 3.3.4, only-script |
| maven-clean-plugin | 3.4.1 |
| maven-resources-plugin | 3.3.1 |
| maven-compiler-plugin | 3.14.1, release 21 |
| maven-surefire-plugin | 3.5.4 |
| maven-jar-plugin | 3.4.2 |

Se seleccionó Maven 3.10.2 porque Apache lo publica como versión estable
recomendada, compatible con JDK 21. Se generaron los scripts mediante el plugin
oficial 3.3.4 usando una distribución temporal verificada. No se instaló Maven
globalmente ni se modificaron PATH, JAVA_HOME o la configuración Git.

El pom mantiene groupId, artifactId, versión y paquetes originales. La orden de
M02 autorizó expresamente adelantar el ajuste del pom a Java 21; no adelanta la
arquitectura multimódulo ni las pruebas de M03. Se fijaron los cinco plugins que
intervienen en clean verify, UTF-8 y outputTimestamp `2026-12-02T00:00:00Z`.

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

## Comandos y resultados

Desde la raíz, en PowerShell:

```powershell
java -version
javac -version
.\mvnw.cmd -v
.\mvnw.cmd -B -ntp -f CentroDistribucionColaCircular/pom.xml clean verify
'6','0' | java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp CentroDistribucionColaCircular/target/classes alejandro.centrodistribucioncolacircular.CentroDistribucionColaCircular
java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp CentroDistribucionColaCircular/target/classes alejandro.centrodistribucioncolacircular.PruebaConsola
```

En shell POSIX: `./mvnw -v` y
`./mvnw -B -ntp -f CentroDistribucionColaCircular/pom.xml clean verify`.

| Validación ejecutada | Resultado | Evidencia |
|---|---|---|
| Java y Javac | PASS | Ambos 21.0.12.1 |
| mvnw.cmd -v | PASS | Maven 3.10.2, Java 21 |
| mvnw -v mediante Git Bash | PASS | Maven 3.10.2, Java 21 |
| clean verify local | PASS | Cinco fuentes compiladas con release 21; JAR generado; salida 0 |
| Menú original, entradas 6 y 0 | PASS | CP-01..04 impresos y salida normal |
| PruebaConsola | PASS (demostración) | Rechazo por lleno, reutilización, FIFO, reporte de cuatro atendidos; salida 0 |
| Pruebas JUnit | NOT RUN | No existen; No tests to run |
| Clon independiente y cachés nuevas | PASS | clean verify con repositorio Maven vacío y descarga nueva del wrapper |
| Reproducibilidad del JAR | PASS | Mismo SHA-256 en workspace y clon independiente |
| Rechazo de checksum incorrecto | PASS | Windows y Git Bash; no se ejecutó la distribución alterada |
| Linux/macOS nativos | NOT RUN | Se validó el script POSIX bajo Git Bash en Windows |
| Exclusión de artefactos | PASS | target/, .class y .jar ignorados; ninguno versionado |
| Normalización sin cambios lógicos | PASS | Diff Java contra original-import vacío ignorando CR al final de línea |
| Integridad histórica | PASS | Seis blobs y SHA-256 de la etiqueta coinciden con M01; ZIP intacto |

El clon se creó con `git clone --no-local --single-branch --no-tags` desde el
commit de build `24bd61d96cdc9e09b230bff842413cb0cf07c673`; usa almacenamiento de
objetos independiente. MAVEN_USER_HOME y `-Dmaven.repo.local` apuntaron a directorios
temporales nuevos sólo durante esa validación. Ambos scripts reportaron las
versiones fijadas también desde el clon. Los cambios posteriores son documentales.

SHA-256 del JAR en ambos builds:
`a90c8e1478b2fc987dbe591c7bea589a8ca663ccf0f7bdee515263fc67c1cc3c`.
Esto demuestra reproducción en el mismo SO y JDK, no equivalencia entre todos los
sistemas operativos o actualizaciones de Java.

La primera captura de consola usó la página de códigos de Windows y mostró
acentos incorrectos; la ejecución con stdout/stderr UTF-8 documentada arriba
produjo texto correcto. No se modificó el código Java para ello.

## Finales de línea y preservación

`.gitattributes` aplica LF a texto, Java, XML, Markdown, properties y mvnw;
CRLF al checkout de scripts cmd/bat. mvnw tiene modo ejecutable 100755 en Git.
El índice almacena texto normalizado a LF, incluido mvnw.cmd, cuyo checkout es CRLF.

El commit `b2d387985070944285cf16a900f67be504c17a5f` sólo añade esta política y
normaliza cuatro fuentes. La comparación de archivos preexistentes con
`git diff --ignore-all-space --ignore-cr-at-eol` está vacía. El resto del contenido
Java es idéntico al original; el pom de trabajo sí cambia por autorización expresa.

Etiqueta original-import: objeto `785c6f46b2bd1ddbb80c594a01852176dbb21391`,
destino `5e16c0a41a6338c36adf69f81f44aecc4e9ac2c4`.
La integridad se comprobó sobre los blobs crudos con git cat-file, sin filtros
de checkout. El ZIP original conserva SHA-256
`8bfd2a7b5b631109413d176823e5bac08d46ddf50bebf9ddc5ca805c459a7971`.

Limitaciones originales: CP-04 reinserta sólo dos de tres elementos, consola
vulnerable a EOF, validaciones incompletas y ausencia de GUI/JUnit. No se corrigieron
en M02. La primera ejecución requiere red; las versiones de plugins están fijadas,
pero el JDK 21 debe instalarlo el usuario y no se distribuye con el wrapper.

## Fuentes oficiales

- [Descargas y requisitos Maven](https://maven.apache.org/download.cgi).
- [Maven Wrapper y validación de distribución](https://maven.apache.org/tools/wrapper/).
- [Parámetros del generador 3.3.4](https://maven.apache.org/tools/wrapper/maven-wrapper-plugin/wrapper-mojo.html).
- [Configuración de builds reproducibles](https://maven.apache.org/guides/mini/guide-reproducible-builds.html).
