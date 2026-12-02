# DockFlow

Proyecto académico de Estructuras de Datos de la Universidad Latina de Costa Rica:
simulador de turnos para muelles de carga en un centro de distribución.
La estructura principal es una **cola circular estática**, implementada manualmente
con un arreglo fijo, índices modulares y un contador. No controla equipos físicos,
accesos ni seguridad real.

## Estado actual

M01 está integrado: la etiqueta anotada `original-import` conserva la entrega
original sin modificaciones. M02 prepara el build con Java 21 y Maven Wrapper.
El prototipo actual es de consola; todavía no existe interfaz gráfica, arquitectura
multimódulo ni suite JUnit. Las próximas fases están en [ROADMAP v2.0](docs/planning/ROADMAP.md).

## Requisitos

- JDK **21**: `java -version` y `javac -version` deben corresponder al mismo JDK.
- Git para clonar el repositorio.
- Conexión HTTPS a Maven Central durante la primera ejecución.
- Windows: PowerShell disponible para `mvnw.cmd`.
- Unix: shell POSIX, `curl` o `wget`, `unzip` y `sha256sum` o `shasum`.

No se necesita Maven global. El wrapper descarga Maven **3.10.2** y comprueba el
SHA-256 fijado en sus propiedades. Puede reutilizar la caché local en ejecuciones
posteriores. No modifica el PATH ni JAVA_HOME globales.

## Compilación desde la raíz

Windows PowerShell:

```powershell
java -version
javac -version
.\mvnw.cmd -v
.\mvnw.cmd -B -ntp -f CentroDistribucionColaCircular/pom.xml clean verify
```

Linux/macOS o shell compatible:

```sh
./mvnw -v
./mvnw -B -ntp -f CentroDistribucionColaCircular/pom.xml clean verify
```

El pom todavía reside en `CentroDistribucionColaCircular/`; por eso se indica `-f`.
El JAR de build queda en `CentroDistribucionColaCircular/target/` y no se versiona.
`BUILD SUCCESS` no significa que existan pruebas automatizadas: actualmente
Surefire informa `No tests to run`.

## Ejecución del prototipo

Después de compilar, desde la raíz, en una terminal UTF-8:

```sh
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp CentroDistribucionColaCircular/target/classes alejandro.centrodistribucioncolacircular.CentroDistribucionColaCircular
```

La opción `6` imprime los escenarios de demostración y `0` cierra el programa.
La segunda clase de demostración se ejecuta así:

```sh
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp CentroDistribucionColaCircular/target/classes alejandro.centrodistribucioncolacircular.PruebaConsola
```

En PowerShell, escribir los argumentos `"-Dstdout.encoding=UTF-8"` y
`"-Dstderr.encoding=UTF-8"` entre comillas si la versión del shell los interpreta.
Estas demostraciones imprimen resultados; no contienen aserciones JUnit.

## Estructura actual

```text
.mvn/                         Configuración y versión del wrapper
mvnw / mvnw.cmd               Scripts oficiales de arranque
CentroDistribucionColaCircular/
  pom.xml                     Java 21 y plugins fijados
  src/main/java/alejandro/centrodistribucioncolacircular/
docs/planning/                Planificación y estado del proyecto
docs/BUILD.md                 Integridad y validación del build
CREDITOS.md                   Créditos y confirmaciones pendientes
```

## Créditos y limitaciones

La implementación original fue proporcionada por un compañero del equipo; la
identidad nominal y el consentimiento de atribución formal siguen pendientes.
Se conservan el paquete y groupId originales. Véase [CREDITOS.md](CREDITOS.md).

- La consola original puede fallar ante EOF; finalizar con la opción `0`.
- El escenario CP-04 sólo vuelve a insertar dos vehículos de capacidad tres.
- Persisten las limitaciones de validación y confirmación registradas en M00.
- No hay interfaz gráfica, pruebas automatizadas, CI ni paquete de entrega.
- M03 corresponde a módulos, reorganización y pruebas de caracterización;
  las funcionalidades posteriores requieren autorización separada.

La normalización a LF y el ajuste del pom de trabajo no modifican la etiqueta
histórica. No se ha incorporado una licencia propia al proyecto.

Detalles y resultados: [compilación reproducible](docs/BUILD.md) y
[estado del proyecto](docs/planning/ESTADO_PROYECTO.md).
