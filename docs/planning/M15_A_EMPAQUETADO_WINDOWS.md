# M15-A — Distribución portable Windows

Fecha: 2026-12-03. **M15-A READY WITH CONDITIONS**.
No constituye entrega académica aprobada, release ni autorización de merge.

## Base y cambios

Los PR #15 y #16 permanecían abiertos al verificar sus referencias. Se creó
`release/m15-empaquetado-windows` desde el candidato auditado
`416b0cc7c9f609682bde0cb4fdc8a84a642ccfd4`, sin modificar sus bases ni fusionarlos.
Main seguía en `46fd63064e2fd6a9267f5d227778b7778d11d57b`.

- `37a61b8`: datos académicos confirmados en créditos, documento técnico y Acerca.
- `9c858ec`: scripts y guía de empaquetado; concreta DT-32.
- Candidato empaquetado: `9c858ec01d79a750380703204f42b973dd74d2e9`, árbol limpio.
  El commit posterior de este informe sólo documenta las verificaciones.

No se añade launcher auxiliar. El único cambio de UI es el texto académico de
Acerca; no cambian funcionalidades, CSS, assets, core, contrato ni dependencias.
La contribución original de Val y la historia se conservan.

## Herramientas y distribución

Windows x64, versión del sistema 10.0.26300.0; Oracle JDK 21.0.12.1, jpackage y
jlink de ese JDK, Maven Wrapper existente y JavaFX 21.0.13. El script comprueba
Windows x64 y acepta los nombres de arquitectura `amd64` y `x86_64`.

[Proceso reproducible](../../tools/package/README.md) y
[guía de uso](../../tools/package/LEEME.txt). Se genera `--type app-image`:
`DockFlow/DockFlow.exe`, `app/`, `runtime/` y `LEEME.txt`, dentro del ZIP privado.
No distribuir únicamente el EXE. Versión de archivo del lanzador: 1.0.0.
No se crea una etiqueta Git con ese nombre.

El runtime incluye los módulos JDK requeridos por JavaFX, sin compilador ni
comandos de desarrollo. Los JAR Windows oficiales de JavaFX contienen sus DLL.
Core y UI conservan el classpath; JavaFX se resuelve desde `$APPDIR/modules`.
CSS, ilustraciones, textura y los siete tamaños de icono Stage están en el JAR UI.
Se usa el ICO existente para el lanzador; no se generan imágenes nuevas.

| Medición | Bytes |
|---|---:|
| Aplicación, JAR, lanzador y guía | 12 907 692 |
| Runtime | 74 436 896 |
| Total descomprimido, 143 archivos | 87 344 588 |
| ZIP privado | 37 040 533 |
| 32 PNG + CSS, sin cambios | 3 063 428 |
| ICO existente | 15 568 |

SHA-256 de `DockFlow-1.0.0-windows-x64.zip`:
`ef22f6771d699cceb11869700a642fe7da1b03dff3c2565009b5586466a3d138`.
El manifiesto privado registra tamaño y SHA-256 de cada archivo, JDK y commit.
El runtime conserva sus avisos legales. No se certifica firma comercial.

## Verificación local, separada de CI

| Comprobación | Resultado real |
|---|---|
| Core independiente `clean verify` | 429 pruebas, 0 fallos, 0 errores, 0 omitidas |
| Reactor `clean verify`, incluido el build del paquete final | Las mismas 429 aprobadas; Enforcer aprobado |
| AST y autopruebas | 25 fuentes; seis negativos detectados y dos positivos aceptados |
| JavaDoc core/UI `-protected -Xdoclint:all -Werror` | Ambos con salida 0 y sin avisos |
| ConsolaDemo | Salida 0 |
| Sonda gráfica vigente | 297 PASS, 0 FAIL; conserva CP-01–04 y seis vistas × cuatro tamaños |
| Cierre pendiente de `javafx:run` de M14 | Director cerró la ventana; Maven terminó `BUILD SUCCESS`, salida 0 |
| Construcción de imagen | jlink y jpackage con salida 0; EXE realmente ejecutado |

No se suman JUnit, repeticiones por resolución y pruebas nativas como pruebas
equivalentes. La sonda crea su propia ejecución JavaFX; no es una sonda del EXE.
La primera preparación del script detectó la diferencia `x86_64`/`amd64`; se
corrigió el guard. El siguiente intento sin acceso a escritura en la caché Maven
falló por su archivo de bloqueo; se repitió con acceso autorizado. No fueron
fallos JUnit ni se borraron de los registros privados.

## Ejecución nativa observada

Se usaron controles de la aplicación arrancada mediante `DockFlow.exe`, con
clics, entrada accesible y teclado del sistema. No se inyectó lógica de negocio.

| Escenario | Observación |
|---|---|
| Arranque | Ventana real, recursos visibles e icono en título |
| Registro inválido | Cinco campos vacíos: DATOS_INVALIDOS, patio intacto |
| Registro válido | QA-001, Transportes Prueba, Cajas, 08:00, M-01; KPI actualizado |
| Consulta y atención | Consulta sin extracción; atención registra el vehículo |
| Historial | Registro con índice físico liberado y texto contractual |
| Copia | Control real muestra confirmación de copia; exactitud del portapapeles cubierta separadamente por la sonda |
| Exportación | FileChooser nativo; archivo de 89 bytes, UTF-8 sin BOM, idéntico al reporte esperado |
| Configuración | Cambio de 8 a 3 mediante confirmación real, cola e historial vacíos |
| CP-01 | QA-001/002/003 aceptadas; QA-004 rechazada por COLA_LLENA; formulario conservado |
| CP-02 | Sale QA-001; QA-004 ocupa índice 0, QA-002/003 permanecen en 1/2; FIFO B,C,D |
| CP-03 | Atenciones A,B,C,D; índices liberados 0,1,2,0; cola vacía |
| CP-04 | Tres ciclos adicionales sin reiniciar, tres llegadas y tres salidas por ciclo; DF-001 a DF-009, 18 operaciones exitosas; total de 13 atenciones contando CP-03 |
| Automático | Inicio explícito, ejecución, pausa por COLA_VACIA y pausa explícita |
| Navegación | Seis rutas observadas; capturas del candidato final extraído |
| Créditos | Datos confirmados visibles en Acerca, sin atribuciones inventadas |
| Cierre normal | Ventana cerrada y procesos DockFlow terminados |
| Cierre activo | Estado Activa a 5 s por paso, Alt+F4, desaparición de ventana y procesos |

Las pruebas CP nativas se realizaron primero sobre la imagen experimental con
los cambios pendientes de commit. Se compararon todos los nombres y contenidos
descomprimidos de ambos JAR core/UI: son idénticos a los del candidato final.
Se distingue esa procedencia de las capturas `final-*`, tomadas del ZIP final.
El destino del FileChooser cambió durante la interacción nativa: se localizó el
archivo realmente guardado y se compararon sus bytes, sin atribuirlo a la ruta
inicialmente prevista. Su SHA-256 es
`9726af229d4afe8136d7ef5c5cbb0bbea7e0bd6ebc4495dc16853f5ee7b92fea`.

## Portabilidad e identidad

El ZIP final se extrajo fuera del repositorio en una ruta con espacios y «ñ».
El doble clic en el Explorador abrió la aplicación. Otra ejecución inició desde
el directorio de Windows con JAVA_HOME y MAVEN_HOME inválidos y PATH limitado a
Windows; los cambios de entorno fueron exclusivos de ese proceso. Se comprobó
que `jvm.dll` procedía del `runtime/bin/server` incluido en la distribución.
No requirió Maven ni Java externo, ni privilegios administrativos para la app.

El icono geométrico se observó en Explorador y barra de título. **Pendientes de
evidencia:** barra de tareas y Alt+Tab. No se dispone de verificación en una
máquina Windows limpia ni de una ejecución con red físicamente desconectada.
La prueba aislada local no se presenta como certificación en máquina limpia.
No se desactivaron SmartScreen, antivirus ni otras protecciones.

## Documento académico y M14-01

Se incorporan los datos definitivos suministrados por el director. El grupo se
omite porque no está confirmado y el enunciado no lo exige. DOCX y PDF privados
se regeneraron desde Markdown, abrieron/exportaron con Word y conservaron
**exactamente cinco páginas**. Se renderizaron y revisaron las cinco: sin recortes
ni tablas partidas, y sin marcadores `[completar]`. Se conservan los resultados
históricos M12 en el documento; no se sustituyen sus hashes por el candidato M15.

M14-01 queda atendido respecto de los datos académicos y la paginación. Permanecen
pendientes atribuciones detalladas y aceptaciones humanas; completar datos no
equivale a aprobación del docente ni aceptación personal de Val.

## Evidencias y condiciones

El paquete privado de evidencias separa registros de build, sonda, capturas
nativas, documentos y manifiestos con SHA-256. No se publican ZIP, runtime,
ejecutable, documentos privados ni capturas del escritorio. Las capturas reales
no son mockups y algunas muestran el viewport con desplazamiento de la prueba.

Se observaron encabezados de tabla estrechos/truncados en la ejecución nativa;
se conserva el alcance congelado y el detalle accesible de filas. No se realiza
otro rediseño ni se declara aceptación visual integral nueva.

Condiciones abiertas: prueba en equipo limpio, evidencia de barra de tareas y
Alt+Tab, firma comercial ausente, R-12/R-13, atribuciones, aceptación personal de
Val, cierre formal M08, DT-33, admisión de complementos y revisión visual humana.
No hay certificación GUI Linux. CI Windows/Linux se informa separadamente en el
PR; no prueba el lanzador ni reemplaza las comprobaciones nativas.

La intervención se detiene en M15-A. No se inicia ZIP académico definitivo,
presentación, defensa, release ni etiquetado.
