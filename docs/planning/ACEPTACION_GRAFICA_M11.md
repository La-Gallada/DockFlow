# M11 — Simulación, turnos, historial y reportes

Fecha: 2026-12-03, Costa Rica. Rama `ui/astra-m11-operacion-simulacion`.
Identidad e implementación original de Val preservadas; continuación Premium
con Astra bajo dirección del equipo. No constituye aceptación humana de M08.

## Autorización y Git

El prompt M11 autoriza expresamente esta intervención. El PR #12 ya estaba
fusionado externamente a las 10:48:12 de Costa Rica. La rama se creó con árbol
limpio desde `origin/main`, commit `fa8d1e9ed913e34c4627b9c41029c83f495276f7`,
que contiene el HEAD M10 aprobado `09400cf48f646101767cbae583bd391f6dac8dd0`.
El main local histórico no se reescribió. No se realizaron merges ni etiquetas.
La referencia remota original de Val sigue en `cb844885df35c2325fc5d39f46677c07a0cf4e3d`;
`contrato-v1.0` y `original-import` conservan sus objetos históricos.

Sin cambios en core, contrato, dependencias ni algoritmos. Configuración continúa
deshabilitada y rotulada M12. No se inicia M12 ni se cierra formalmente M08.

## Arquitectura y funcionamiento

| Componente | Responsabilidad |
| --- | --- |
| ControladorSimulacion | Un Timeline final por sesión, pausa, intervalo, semilla aplicada y entrega de eventos observados |
| VistaSimulacion | Controles reales manuales/automáticos, entrada long, estado y tabla de eventos |
| VistaTurnosAtencion | Próximo vehículo, consulta/atención, FIFO, índices y últimas tres atenciones |
| VistaHistorialReporte | Reporte exacto, portapapeles, FileChooser, escritura UTF-8 y confirmación de reemplazo |
| TablaAtendidos | Siete columnas del RegistroAtencion; sin ordenar ni deduplicar |
| ComponentesOperacion | Composición adaptable, tarjetas, etiquetas y columnas de presentación |
| DockFlowApplication / AppShell | Única pareja servicio/simulador, actualización común y control global de pausa |

Las vistas se conservan al navegar. El controlador no crea un servicio ni un
generador aleatorio. Todas las llamadas contractuales y ticks ocurren en el hilo
JavaFX. El historial proviene de `generarReporte().registros()`; las listas de
TableView son exclusivamente copias de presentación. El frente visible se obtiene
del snapshot; los botones llaman `consultarFrente()` y `llamarSiguiente()` reales.

### Timeline y reinicios

- Intervalos efectivos: 0,25; 0,5; 1; 2 y 5 segundos por paso. Inicio/reanudación
  esperan un intervalo completo. Cambiar intervalo reconstruye el KeyFrame del
  mismo Timeline y reinicia el intervalo, sin ejecutar un paso adicional.
- Cada tick llama una vez `pasoAleatorio()`. Inicio repetido mientras está activo
  no crea otro reloj. La navegación conserva configuración, ejecución y bitácora.
- Pausa automática por COLA_LLENA, COLA_VACIA o llegada agotada
  (NO_ENCONTRADO, candidato null). Un duplicado sigue siendo rechazo contractual.
- Antes de operaciones manuales, copia/exportación y confirmaciones destructivas,
  se detiene el automático. Cancelar un diálogo no lo reanuda.
- AppShell muestra ejecución y botón Pausar fuera del ScrollPane mientras está
  activo. El cierre de ventana y `Application.stop()` detienen el Timeline.
- Reiniciar semilla acepta long negativos, restablece cursor/generador y conserva
  patio, historial y bitácora. Errores de conversión son mensajes locales.
- Reiniciar patio/capacidad conserva semilla y cursor; borra cola e historial tras
  confirmación. Reiniciar sesión restaura capacidad 8, semilla 42 y borra bitácora.
- La bitácora conserva los últimos 200 eventos y un contador de intentos observados.
  Ambas condiciones se explican en pantalla. No representa un cursor del backend.
  La carga de demostración no inventa eventos: informa su Resultado global real.

### Reporte y exportación

El TextArea no editable muestra exactamente `textoPlano()`, también en vacío.
Copiar utiliza el portapapeles real. Exportar usa FileChooser y UTF-8, conserva
saltos de línea, no añade cabeceras y confirma reemplazo. Cancelación no cambia
datos; IOException/SecurityException al escribir se informa globalmente.
La sonda inyecta sólo la selección de destino para reproducir cancelación/error/
reemplazo; acciona el botón real y verifica bytes. Por separado se probó el
FileChooser nativo de Windows: guardar y cancelar con la aplicación lanzada por Maven.

## Dirección visual y comparación V07

Se inspeccionaron individualmente `03-simulacion.png`, `04-historial-y-reporte.png`
y `05-turnos-y-atencion.png`. Referencias privadas; no son capturas del programa.

| Referencia | Conservado / implementado | Diferencia justificada |
| --- | --- | --- |
| 03 Simulación | Sidebar, encabezado, cuatro KPI, control automático, acciones ilustradas y bitácora inferior | Sin cifras acumuladas ficticias, velocímetro ni cursor inventado; intervalos efectivos y códigos reales |
| 04 Historial | Tabla estructurada y reporte en dos columnas amplias, acciones reales de copia/exportación | Sin filtros ficticios, fechas de atención, porcentajes ni gráficos sin datos contractuales |
| 05 Turnos | Tarjeta protagonista con camión/placa, acción terracota, resumen de índices, FIFO y recientes | Atención completada inmediata; sin estado «en proceso», tiempos estimados o «atendidos hoy» |

Misma paleta, Segoe UI, tarjetas, sombras y familia de botones de M09-VP01/M10.
Turnos reutiliza el camión lateral ya aprobado. Simulación usa derivados V07 con
alfa recortado y proporción preservada, sin generación de imágenes. Las acciones
de llegada/salida tienen marcos de ilustración iguales. Los textos de estado
acompañan al color. La placa del frente tiene jerarquía de 27 px.

El contenido se apila por debajo de los umbrales de composición (1000 px para
Simulación/Turnos, 1100 para Historial). Se acepta scroll vertical en ventanas bajas;
mensaje global y pausa permanecen accesibles. Las tablas conservan tooltips para
valores largos. El foco usa los bordes de la familia visual existente; selector de
intervalo y campo de semilla incluyen foco explícito. Sin warnings CSS observados.

## Recursos y peso

| Derivado nuevo | Resolución | Bytes |
| --- | --- | ---: |
| random-step.png | 64 × 50 | 6820 |
| simulation-pause.png | 62 × 64 | 7537 |
| simulation-play.png | 60 × 64 | 8403 |
| vehicle-arrival.png | 420 × 148 | 62076 |
| vehicle-departure.png | 420 × 193 | 70957 |

Cinco PNG nuevos: **155793 bytes**. Total: **24 PNG, 1499083 bytes**.
PNG + CSS medidos en el árbol Windows: **1513270 bytes**, aproximadamente 1,44 MiB
(18,04 % del presupuesto de 8 MiB). Incremento frente a M10: 156603 bytes.
El tamaño del CSS puede variar al normalizar CRLF/LF en Git; los hashes PNG no.
`preparar_simulacion.py` verifica SHA del ZIP/original, recorta alfa >8 con margen,
reduce mediante Lanczos y actualiza dimensiones/peso/hash/crop en el manifiesto.
Originales conservados; sin mockups, ZIP, adjuntos privados o imágenes nuevas en runtime.

## Verificación y matriz de resultados

| Verificación | Resultado observado |
| --- | --- |
| Core independiente clean verify | 429 JUnit, 0 fallos, 0 errores, 0 omitidas |
| Reactor completo clean verify | 429 JUnit, 0 fallos, 0 errores, 0 omitidas |
| Maven Enforcer | BannedDependencies aprobado |
| AST | 25 fuentes core sin hallazgos; 6 negativos detectados y 2 positivos aceptados |
| Regresión gráfica | 183 PASS, 0 FAIL: 120 condiciones anteriores + 63 nuevas |
| CP-01 | Cuarto registro rechazado con capacidad 3, sin mutación |
| CP-02 | Índice cero liberado/reutilizado; FIFO B/C/D y posiciones estables |
| CP-03 | Atención exacta B/C/D y todas las celdas libres |
| CP-04 | Cinco vueltas sin desbordamiento ni desplazamiento físico |
| Simulación | Llegada/salida/aleatorio/demo, duplicados, lleno, vacío, 15 candidatos y agotamiento |
| Automático | Inicio, pausa, reanudación, navegación, cambio de intervalo, un evento por tick, cierre activo |
| Confirmaciones | Pausa previa, cancelación sin mutación, independencia patio/semilla/cursor/búsqueda |
| Turnos e historial | Frente sin mutación, FIFO, liberación física, recientes y reingreso legítimo de misma placa |
| Reporte | Copia real exacta; exportación UTF-8 exacta; cancelación, error y reemplazo cancelado |
| Resoluciones | 900×620, 1120×720, 1366×768, 1920×1080; tres vistas y detalle desplazado |
| Arranque/cierre | javafx:run y cierre Alt+F4; BUILD SUCCESS, salida 0 |
| Selector nativo | Guardar y cancelar reales; contenido vacío contractual verificado en archivo |

Las pruebas temporizadas esperan eventos mediante CompletableFuture y listeners;
una PauseTransition verifica ausencia de eventos durante pausa. Los timeouts son
límites de fallo, no tolerancias para validar rendimiento. Las esperas de 180 ms
heredadas sólo estabilizan layout/captura. No se usan para contar ticks.

Las condiciones de navegación futura de M09 se adaptaron a Configuración: Turnos
ya es funcional y tiene su propia comprobación. No se retiró cobertura semántica.
La GUI local y el selector nativo no forman parte de JUnit ni del workflow CI.
CI Windows/Linux del HEAD publicado debe consultarse en el PR correspondiente;
el informe de entrega registra la conclusión real, sin anticipar PASS.

## Evidencias y límites

Capturas reales de escenarios y cuatro tamaños, resultados de sonda, exportación,
manifiesto SHA-256 y escenarios se entregan en un ZIP privado. Los PNG de sonda son
snapshots de Scene: excluyen decoraciones del sistema, por lo que sus dimensiones
son menores que el tamaño solicitado de Stage; el manifiesto registra ambos.
Las capturas nativas incluyen el diálogo real. No se publican automáticamente.

La comparación visual es cualitativa, no una puntuación de similitud inventada.
No se certifica GUI Linux, otro DPI, lector de pantalla ni selección nativa Linux.
La CI verifica build/pruebas, no una sesión gráfica. El TXT se escribe en el hilo FX
con el reporte de esta sesión local; no se incorpora infraestructura de almacenamiento.
La bitácora acotada y los últimos tres atendidos son vistas; el historial contractual
completo continúa disponible. Pendiente revisión humana del director y merge autorizado.

Veredicto técnico/visual local: **M11 OPERATIONAL VISUAL READY**, sujeto a CI del
HEAD publicado y aceptación visual humana. M12 no iniciado.
