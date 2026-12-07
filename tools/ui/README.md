# Regresión gráfica de DockFlow (Windows)

La sonda `VerificarInterfaz.java` conserva **297 comprobaciones** de HF01 a M12.
No son 297 pruebas JUnit ni 297 condiciones distintas: incluye repeticiones por
resolución y por vuelta circular. M14-HF01 mantiene todas las aserciones y su
conteo; las líneas INFO de preparación de foco no se cuentan como PASS.

## Ejecución

Con JDK 21 completo, Wrapper y dependencias JavaFX Windows de la versión del POM:

```powershell
./tools/ui/verificar_interfaz.ps1 -EvidenceDirectory <directorio-privado-externo> -JavaHome <JDK21>
```

El runner compila el reactor y la sonda, abre una ventana real y guarda build.log,
run.log, resultados.txt y capturas PNG fuera del repositorio. Código de salida
no cero indica compilación, ejecución o aserciones fallidas. La caché Maven puede
seleccionarse con MavenRepository; no se afirma descarga desde caché vacía.
Mantener una sesión Windows interactiva desbloqueada y evitar otras interacciones
durante Robot. CI Windows/Linux no ejecuta esta sonda ni certifica GUI Linux.

## Cobertura e interacción real

- Seis rutas persistentes, formulario y errores, KPI, FIFO, búsqueda y resaltado.
- CP-01 a CP-04 con capacidad tres; capacidades 1, 3, 8 y 20, punteros y reutilización.
- Simulación manual/Timeline, pausa/reanudación, semilla, intervalos y agotamiento.
- Turnos, historial con reingresos, reporte, copia, exportación y reinicios.
- 24 combinaciones de vista/resolución: 900×620, 1120×720, 1366×768 y 1920×1080.
- Recursos classpath, proporciones, textura, foco, detalle de tablas y estado global.

La automatización usa controles JavaFX reales en el hilo FX: Button.fire(),
ToggleButton.fire(), TextField.setText(), selectores y selección de tablas.
No son pulsaciones manuales ni clics nativos para todas las acciones. Los diálogos
JavaFX se accionan mediante sus botones reales. La sonda no modifica directamente
el servicio ni utiliza una cola de negocio alternativa.

## Foco nativo y sincronización M14-HF01

Para preparar el campo de semilla se centra la ventana a 1366×768, se lleva al
frente, se espera su propiedad focused y dos pulsos JavaFX. Se comprueba que el
campo esté habilitado, visible, enfocable y con el centro dentro de una pantalla.
Robot hace un clic nativo; se espera el evento de foco del campo (límite 3 s).
Si Windows no entrega el foco, se permite **una sola repetición de preparación**
(dos intentos máximo), registrada con ventana activa, disponibilidad y propietario
del foco. No se usa requestFocus sobre el campo para sustituir el clic.

Tab y Shift+Tab se envían una vez cada uno mediante Robot, con listeners instalados
antes de pulsar y retirados al terminar. No se reintentan ni se sustituyen por
requestFocus del destino. Las tres aserciones originales se ejecutan aun si falla
la preparación. Los tiempos límite detectan falta de eventos; no son esperas
arbitrarias que den por hecho el foco. Las capturas conservan su espera histórica
de layout; dicha espera no constituye la prueba de navegación.

## Reflexión, exportación y límites

exportDestination usa getDeclaredField("seleccionarArchivo"), setAccessible(true)
y una Function<Window, File> para inyectar un destino, null (cancelación) o una
ruta no escribible en VistaHistorialReporte. Esto prepara el entorno de prueba:
la acción Exportar sigue siendo el Button real y se comprueban los bytes UTF-8,
la cancelación, el error visible y la confirmación JavaFX de reemplazo.

**Esas comprobaciones no accionan el FileChooser nativo.** La selección nativa de
archivo debe comprobarse separadamente y registrarse como tal; no atribuirla a
los 297 checks. La copia sí utiliza el portapapeles real. Robot se usa para foco
y teclado; otras llamadas requestFocus preparan capturas de estilos y no prueban
Tab. La sonda no certifica WCAG completo, lectores de pantalla, otros DPI ni GUI
Linux. Las capturas son escenas reales, no mockups, pero requieren revisión humana.

Resultados históricos y nuevas corridas M14-HF01 se distinguen en
[la auditoría final](../../docs/planning/AUDITORIA_FINAL.md). No borrar intentos
fallidos ni presentar reintentos como una única corrida exitosa.

## Motion Foundation (M16)

La sonda original conserva las 297 aserciones. Antes de comenzar se prepara el foco
nativo de la ventana y se conserva el foco inicial en el shell; no se modifica el
ScrollPane para obtener un resultado artificial. Ejecutar sondas una por una.

Sonda adicional (14 condiciones, contabilizadas por separado):
`./tools/ui/verificar_motion.ps1 -EvidenceDirectory <directorio-externo> -JavaHome <JDK21>`.
Comprueba sustitución/cancelación de efectos, niveles de movimiento, cierre y
persistencia del formulario y de las vistas. Guarda una captura real de Configuración.

## Living Circular Queue (M17)

`verificar_circular_motion.ps1 -EvidenceDirectory <externo> -JavaHome <JDK21>`
ejecuta 181 comprobaciones adicionales (128 son límites de celdas repetidos en las
16 combinaciones capacidad/resolución). Mantener por separado las 297 originales
y las 14 M16. Acciona controles reales programáticamente; no es una grabación manual.
La sonda guarda cuadros del panel circular con tiempos reales en FULL/REDUCED/OFF.
`python tools/ui/crear_gif_motion.py <evidencia> <salida>` los codifica con Pillow,
sin añadirlo como dependencia de la aplicación. Ejecutar sondas secuencialmente.

## Live Dashboard & Simulation (M18)

`verificar_live_simulation.ps1 -EvidenceDirectory <externo> -JavaHome <JDK21>`
conserva separadas las regresiones 297, M16 (14) y M17 (181). Reutiliza los
helpers de controles reales de M17 sin acceder al servicio de la aplicación.
Comprueba KPI inmediatos, referencia al valor anterior sólo cuando cambia,
ocupación autoritativa, llegadas/salidas/rechazos, niveles y limpieza, selección
con más de 200 eventos, los cinco intervalos reales, cambio de velocidad y cierre.
Incluye 35 segundos a 250 ms con navegación repetida. Las pausas contractuales
se registran y reanudan explícitamente mediante controles de semilla y, si hace
falta, operaciones manuales. No son fallos de rendimiento ni se ocultan.

Las comprobaciones temporales esperan eventos y pulsos reales; el temporizador
de la sonda observa/captura y no sustituye el Timeline productivo. Los límites
inferiores de cadencia detectan dobles ticks, sin prometer tiempo real estricto.
Se miden nodos del árbol visual, no se certifica ausencia de toda fuga de memoria.

Las grabaciones FULL/REDUCED/OFF contienen llegada, salida, carga de demostración,
automático a 0,5 s, cambio a 0,25 s y pausa. Son snapshots de la escena JavaFX
real accionada por la sonda, no interacción humana ni video generado.
`python tools/ui/crear_gif_live.py <evidencia> <salida>` respeta los tiempos
observados y retiene el último cuadro 250 ms. Pillow sólo prepara las evidencias.

Resultado M18 registrado: 80/80 comprobaciones adicionales, separadas de JUnit y de las otras sondas.

## Educational Mode (M19)

`verificar_educational.ps1 -EvidenceDirectory <externo> -JavaHome <JDK21>`:
154 comprobaciones separadas de las 429 JUnit, 297 originales, 14 M16, 181 M17
y 80 M18. Los helpers accionan controles reales programáticamente, no un motor
sustituto. Tres comprobaciones iniciales usan fixtures de análisis: snapshot
válido y copias inconsistentes para demostrar que las invariantes se calculan.
No se inyectan snapshots inválidos en la aplicación ni se modifica el backend.

CP-01–04 contrastan fórmulas, posiciones y FIFO; se incluyen cinco vueltas y
verificaciones de invariantes repetidas (el conteo no equivale a escenarios únicos).
También se prueban rechazo/duplicados/validación, consulta/búsqueda, reinicios,
carga por lote, capacidades 1/20, niveles Motion, preferencia didáctica, doce ticks
a 250 ms y cuatro resoluciones. Sin retirar aserciones de sondas anteriores.

`crear_gif_educational.py <sonda> <salida>` codifica los cuadros reales CP con
Pillow, tiempos observados y un lienzo blanco uniforme para las dos alturas del
panel (sin escalado ni recorte). El último cuadro se retiene 850 ms. Mantener
las evidencias fuera del repositorio y ejecutar todas las sondas secuencialmente.
## M20 — Motion Identity

`verificar_identity.ps1 -EvidenceDirectory <directorio privado externo> -JavaHome <JDK 21>` compila y ejecuta `VerificarIdentity.java` con los controles JavaFX reales. Comprueba tema y conservación de estado, seis vistas persistentes, diálogos/tooltips/selectores, Tab y Shift+Tab nativos nocturnos, contrastes calculados, límites y desactivación de avisos, volumen cero, fallo de dispositivo de audio inyectado, reinicio exclusivo de preferencias, cambios de tema/Motion a 250 ms y cierre durante arranque/automático.

Las sondas anteriores mantienen sus aserciones y conteos. Su preparación ahora espera `DockFlowApplication.ready()` antes de buscar controles: el splash prepara la interfaz de manera asíncrona por grupos reales de trabajo. La copia de la señal no permite completar la inicialización interna desde una prueba.

La nueva sonda captura las 48 combinaciones (seis rutas × dos temas × cuatro resoluciones), además del contenido completo de cada vista y la sección de personalización. Los snapshots del contenido usan el fondo correspondiente al tema para las áreas transparentes; no se recortan controles ni se usan mockups. La compilación, capturas y registros quedan fuera del repositorio.

`crear_gif_identity.py <evidencias M20> <salida privada>` codifica los cuadros JavaFX de splash, cambios de tema y avisos con sus tiempos observados. No ralentiza el programa para alargar el splash. Sólo agrega margen al lienzo si cambia el área cliente durante el arranque y mantiene el último cuadro 600 ms para revisión. Las hojas de contacto son miniaturas de las 48 capturas, no pruebas adicionales.

`generar_audio.py` reproduce cinco WAV PCM originales de 16 bits, mono, 22 050 Hz mediante síntesis sinusoidal y actualiza sus hashes en el manifiesto. Python/Pillow son herramientas de construcción/evidencia, no dependencias de la aplicación. La prueba de fallo de audio no certifica la percepción auditiva humana ni todos los dispositivos.

## M21 — correcciones de cierre

`VerificarCierreMotion.java` se compila junto con los auxiliares `VerificarCircularMotion.java` y `VerificarIdentity.java`, usando el mismo classpath/module-path de `verificar_identity.ps1`. Ejecutar `cr.ulatina.dockflow.ui.VerificarCierreMotion <directorio externo>`. Verifica zona reservada visible de avisos (sin superposición con el área operativa) en claro/nocturno a 900 y 1366, máximo tres avisos, color real aplicado y contraste de celdas ocupadas. No sustituye las 166 comprobaciones M20 ni modifica sus aserciones.

La auditoría M21-A registró un primer intento M20 abortado por Tab nativo Robot y un segundo 166/166. Es una limitación de foco dependiente del entorno; los resultados de nuevas corridas se conservan individualmente. La comprobación directa de Tab/Shift+Tab se registra aparte y no equivale a aceptación humana ni certificación de accesibilidad.
