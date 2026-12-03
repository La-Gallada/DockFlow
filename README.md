# DockFlow

## Estado actual y documentación académica (M13)

La interfaz Premium de seis pantallas está implementada e integrada mediante PR #14.
Documento técnico y evidencia: [entrega M13](docs/tecnico/README.md) y
[matriz académica](docs/tecnico/MATRIZ_PRUEBAS.md). M08 conserva pendientes de
aceptación humana; M14/M15 no se declaran ejecutados. Los apartados históricos
M02–M08 que siguen describen su estado en aquel momento, no ausencia actual de UI.

Proyecto académico de Estructuras de Datos de la Universidad Latina de Costa Rica:
simulador de turnos para muelles de carga en un centro de distribución.
La estructura principal es una **cola circular estática**, implementada manualmente
con un arreglo fijo, índices modulares y un contador. No controla equipos físicos,
accesos ni seguridad real.

## Estado actual

M01–M07 están integrados. M08-B prepara el traspaso; aceptación real de E2 pendiente. M03 establece la arquitectura Maven multimódulo,
seis pruebas JUnit de caracterización y CI para Windows/Linux con JDK 21.
El prototipo es de consola; `dockflow-ui` contiene únicamente infraestructura Maven
y de recursos, sin aplicación gráfica. `original-import` conserva la entrega
original intacta. Las próximas fases están en [ROADMAP v2.0](docs/planning/ROADMAP.md).

## Inicio rápido para E2

- [Guía de integración](docs/UI_INTEGRATION_GUIDE.md): entorno, doce operaciones y política de simulación.
- [Requisitos gráficos](docs/UI_REQUIREMENTS.md): matriz RF-01..06 y criterios visuales.
- [Pruebas](docs/TESTING.md): comandos y checklist de aceptación.
- [Traspaso pendiente](docs/planning/TRASPASO_BACKEND.md) y [notas del candidato](docs/planning/BACKEND_RELEASE_NOTES.md).
- [Prompt futuro para E2](docs/planning/UI_IMPLEMENTATION_PROMPT.md): requiere autorización del milestone; no ejecutar durante M08-B.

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
.\mvnw.cmd -B -ntp clean verify
.\mvnw.cmd -B -ntp -pl dockflow-core clean verify
```

Linux/macOS o shell compatible:

```sh
./mvnw -v
./mvnw -B -ntp clean verify
./mvnw -B -ntp -pl dockflow-core clean verify
```

El POM padre reside en la raíz. El segundo comando construye y prueba sólo el
núcleo, sin construir la interfaz ni resolver JavaFX para él. Los artefactos quedan
en el `target/` de cada módulo y no se versionan. Surefire ejecuta caracterización, invariantes, contratos y operaciones reales del servicio en
core; UI informa `No tests to run` porque aún no tiene clases.

## Ejecución del prototipo

Después de compilar, desde la raíz, en una terminal UTF-8:

```sh
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.CentroDistribucionColaCircular
```

La opción `6` imprime los escenarios de demostración y `0` cierra el programa.
La segunda clase de demostración se ejecuta así:

```sh
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.PruebaConsola
```

En PowerShell, escribir los argumentos `"-Dstdout.encoding=UTF-8"` y
`"-Dstderr.encoding=UTF-8"` entre comillas si la versión del shell los interpreta.
Estas demostraciones imprimen resultados; no contienen aserciones JUnit.

## Estructura actual

```text
.mvn/                         Configuración y versión del wrapper
mvnw / mvnw.cmd               Scripts oficiales de arranque
pom.xml                      Padre: Java 21, UTF-8, versiones y reproducibilidad
dockflow-core/
  pom.xml                    JUnit 5; prohíbe dependencias JavaFX
  src/main/java/cr/ulatina/dockflow/
    modelo/Vehiculo.java
    estructura/ColaCircularVehiculos.java
    servicio/                Gestor, interfaces, validador e historial internos
    servicio/dto/            Enums y records contractuales
    demo/DatosDemostracion.java
    consola/CentroDistribucionColaCircular.java
    consola/PruebaConsola.java
  src/test/java/             Caracterización, motor, DTO, servicio y consolas
dockflow-ui/
  pom.xml                    Depende de core y JavaFX 21
  src/main/resources/.gitkeep
.github/workflows/verify.yml  CI Windows/Linux
docs/planning/                Planificación y estado del proyecto
docs/BUILD.md                 Integridad y validación del build
docs/ARCHITECTURE.md          Dependencias y responsabilidades E1/E2
CREDITOS.md                   Créditos y confirmaciones pendientes
```

## Créditos y limitaciones

La implementación original fue proporcionada por un compañero del equipo; la
identidad nominal y el consentimiento de atribución formal siguen pendientes.
Los comentarios y atribuciones originales se conservan; sus paquetes históricos
siguen en la etiqueta. Véase [CREDITOS.md](CREDITOS.md).

- Servicio secuencial de un solo hilo; no se promete recuperación ante errores JVM.
- 429 ejecuciones JUnit locales, incluidas las401 anteriores; no equivalen a prueba formal.
- Historial auxiliar manual pendiente de aceptación docente; créditos nominales pendientes.
- Hay simulador por pasos; no hay interfaz gráfica ni paquete de entrega. E2 desarrollará la interfaz.
- M07 cerrado; M08 sigue abierto y no se declara BACKEND READY.

La normalización a LF y el ajuste del pom de trabajo no modifican la etiqueta
histórica. No se ha incorporado una licencia propia al proyecto.

## Infraestructura y futuro arranque gráfico

Secuencia verificada para resolver core y compilar la infraestructura de UI:

```powershell
.\mvnw.cmd -B -ntp -pl dockflow-core -am install
.\mvnw.cmd -B -ntp -pl dockflow-ui compile
```

Cuando E2 implemente `cr.ulatina.dockflow.ui.DockFlowApplication` (o configure
`javafx.mainClass` con su clase), después del primer comando podrá ejecutar:

```powershell
.\mvnw.cmd -pl dockflow-ui javafx:run
```

En Unix se sustituye `.\mvnw.cmd` por `./mvnw`. No usar `-am` en `javafx:run`:
intentaría arrancar también módulos sin aplicación. El arranque gráfico es
**NOT RUN** en M03; la clase no existe y la compilación de infraestructura no
demuestra funcionamiento gráfico. Esta alternativa respeta el alcance autorizado.

Detalles y resultados: [compilación reproducible](docs/BUILD.md) y
[estado del proyecto](docs/planning/ESTADO_PROYECTO.md).

## Contrato v1.0 (materializado en M04-HF01)

Interfaces, tres enums y nueve records disponibles en core, con validación de
constructores y copias defensivas. Vehiculo final y motor M05 permanecen intactos.
GestorPatioLogistico implementa las ocho operaciones; validador interno, historial
manual y quince datos ficticios compartidos por las consolas. SimuladorPatioDeterminista implementa los pasos y reinicio de semilla desde M07. Evidencia de las operaciones reales:
[M06_EVIDENCIAS](docs/planning/M06_EVIDENCIAS.md).

Contrato aprobado: [CONTRATO_INTEGRACION](docs/CONTRATO_INTEGRACION.md).
Aprobación conjunta confirmada por el director; M04 integrado y contrato-v1.0 publicado.

## Consolidación del motor M05

Contrato v1.0 aprobado por confirmación conjunta del director y etiquetado.
M05 agrega consultas del motor y pruebas de invariantes: 200 ejecuciones JUnit,
180000 operaciones del oráculo por suite. Ver [evidencia](docs/planning/M05_EVIDENCIAS.md).
M06 incorpora servicio y dataset; M07 incorpora simulador. La interfaz permanece pendiente.

## Demostración integral M07

```sh
java -Dstdout.encoding=UTF-8 -cp dockflow-core/target/classes cr.ulatina.dockflow.consola.ConsolaDemo
```

Secuencia finita sin entrada interactiva: capacidad3, rechazo y reutilización,
AUD-07 (carga8 y ocho duplicados),20 pasos con semilla42, quince llegadas, agotamiento,
vaciado y reporte. En PowerShell se puede entrecomillar `-Dstdout.encoding=UTF-8`.
Conserva los dos menús/demos anteriores. No sustituye la UI obligatoria ni declara
BACKEND READY; evidencia en [M07_EVIDENCIAS](docs/planning/M07_EVIDENCIAS.md).
