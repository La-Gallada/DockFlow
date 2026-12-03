# DockFlow · Componentes e integración gradual

Base: contribución gráfica de Val, `cb844885`; continuación HF01. Las ubicaciones
siguientes son métodos de `DockFlowApplication` en el módulo UI; CSS actual en
`dockflow-ui/src/main/resources/dockflow.css`.

| Componente | Ubicación Java | Clases CSS | Decisión |
|---|---|---|---|
| Escena y superficie | start, crearContenido | app-root, content, content-scroll | Preservar paleta; futuro AppShell |
| Sidebar y marca | crearBarraLateral | sidebar, brand-mark/name/subtitle, sidebar-caption/item/item-active/item-muted/mode/version | Preservar identidad; convertir opciones a navegación real M09 |
| Encabezado | crearContenido | eyebrow, page-title, page-description, connection-pill | Futuro título por ruta y decoración moderada |
| KPI | tarjetaIndicador, mostrarEstado | stat-card/label/value/detail, stat-cyan/violet/orange | Mantener datos snapshot; añadir capacidad M09–M10 |
| Tarjeta | múltiples vistas | card, card-title/help/icon/footnote | Reutilizar contenedor y ritmo |
| Formulario | crearFormulario, agregarCampo, registrar | form-grid, field, field-label, field-error | Entrada cruda al servicio; preservar errores y labelFor |
| Acciones | vistas y formulario | primary-button, secondary-button, danger-button, simulation-button | Controles reales; foco HF01, diseño final M09–M12 |
| Estado global | start, mostrarResultado | global-status, message, message-success/error; id resultado | Fuera del desplazamiento; reutilizar en AppShell |
| Resumen | crearResumen, mostrarEstado | summary-card, location-box/label/value | Layout adaptable HF01; reemplazar placeholder en M09–M10 |
| Pestañas | pestaña, crearContenido | main-tabs | Mantener HF01; sustituir por navegación lateral única M09 |
| Tabla FIFO | crearTablaFifo, configurarTabla, columna | vehicle-table | Conservar fuente snapshot; mejorar columnas/estados vacíos en M09 |
| Arreglo | crearVistaPatio, crearCelda | physical-grid, physical-cell/filled/free/highlight, cell-index/value/flags | Conservar semántica; círculo y vista lineal M10 |
| Búsqueda | buscarVehiculo, invalidarBusqueda | field, secondary-button, inline-status | HF01 corrige vigencia; marcador textual adicional futuro |
| Simulación | crearVistaSimulacion, procesarEvento | simulation-button/status | Un paso por botón; futuro Timeline M11 |
| Historial | crearVistaHistorial, refrescarVistas | report-area | Texto contractual; tabla estructurada futura M11 |
| Confirmación | confirmarReinicio | Alert nativo | Owner HF01; estilos compartidos futuros, cancelar conserva estado |

## Estado y límites actuales

Una pareja PatioLogisticoService/SimuladorPatio por sesión, construida en start.
Los manejadores JavaFX llaman al servicio y refrescan desde Resultado.estado().
Las colecciones de controles y TableView son presentación, no un segundo motor.
Capacidad8 y semilla42 siguen siendo valores iniciales de esta fase.

Vacío: celdas LIBRE y reporte «Aún no hay atenciones registradas».
Lleno: rechazo contractual y8 celdas ocupadas, sin indicador LLENA dedicado aún.
La tabla conserva su placeholder predeterminado: pendiente M09.
Los indicadores frente/fin se muestran juntos y existe el texto fijo «listo»:
pendiente UI-04, no describirlo como resultado contractual.

El reinicio existente vacía cola/historial y restaura semilla42. Se conserva en
HF01, con confirmación. La independencia patio/semilla se implementará en M12;
el diálogo deberá distinguir reiniciar patio, semilla y sesión completa.

## Arquitectura prevista, no implementada

- AppShell: sidebar, encabezado, zona central desplazable, estado global fijo.
- Navegación: una selección entre Registro, Arreglo, Simulación, Historial,
  Turnos y Configuración; Información abre un diálogo académico.
- Coordinador de UI: posee la pareja contractual y distribuye snapshots/resultados.
- Vistas pequeñas: construir controles y mostrar DTO; sin reglas de negocio propias.
- Controlador de simulación: un Timeline, un paso por tick, mismo hilo JavaFX.
- Compartidos: tarjeta, KPI, estado de operación, confirmación, ImageView con
  preserveRatio y caché limitada de recursos utilizados.

Extraer a medida que una responsabilidad lo necesite, sin framework adicional,
bus de eventos, repositorios paralelos ni reescritura completa de golpe.
HF01 mantiene la clase original y prepara puntos claros de extracción.

## Materialización M09 (2026-12-03)

La tabla anterior describe la base Val/HF01. M09 extrae gradualmente:

| Clase | Responsabilidad real |
|---|---|
| DockFlowApplication | Una pareja servicio/simulador y coordinación de operaciones; conserva vistas Arreglo, Simulación e Historial de Val |
| AppShell | Sidebar único, header contextual, vistas persistentes, scroll central y resultado global fijo; sin servicios propios |
| PanelIndicadores | Cantidad, libres, atendidos y capacidad desde un mismo EstadoPatio; GridPane4/2 columnas |
| FormularioRegistro | Textos crudos,5 iconos/etiquetas, errores del servicio, limpieza y foco sólo tras éxito |
| ResumenPatio | Contadores, índices, llena/vacía y resultado de consultarFrente; no infiere ocupación por frente==fin |
| TablaFifo | Fila de presentación con turno explícito del arreglo lógico; ordenación y reordenación desactivadas |
| RecursosUI | Una Image por ruta en caché; ImageView independientes con preserveRatio |

Se retiran las pestañas duplicadas. Las cuatro vistas existentes permanecen
instanciadas; visibilidad/managed cambian al navegar. El formulario y sus errores
no se reconstruyen. Turnos y Configuración se identifican como pendientes M11/M12
y están deshabilitados. Información abre un diálogo real con crédito a Val.
No se implementa Timeline ni otra estructura de negocio.

## Refinamiento VP01 sobre los mismos componentes

AppShell conserva vistas, servicios y navegación. Cambian solamente el encuadre
de las ilustraciones y la composición del encabezado. FormularioRegistro reutiliza
el mismo Button al alternar entre sexta celda y pie de ancho completo: no se
recrean entradas ni errores. PanelIndicadores aumenta el tamaño efectivo de sus
imágenes desde derivados recortados por alfa.

ResumenPatio añade `occupancy-bar` calculada desde el snapshot y presenta un
estado general textual. Los índices mantienen descripciones y valores. La
ilustración lateral es decorativa; el resultado de consultarFrente sigue separado.
TablaFifo añade la pseudoclase `front` a la primera fila lógica, limpiándola cuando
una fila virtualizada deja de representarla. `selected` tiene un tratamiento
distinto; los datos y el orden contractual permanecen intactos.

## M10: arreglo circular

`VistaArregloCircular` es un Pane reutilizable que proyecta `EstadoPatio.celdas()`.
Cada posición es un Button nativo con índice físico estable. La coordenada usa
únicamente índice/capacidad y tamaño del contenedor, en sentido horario desde
arriba. La carretera y el almacén son ImageView decorativos; no contienen datos
operativos. Los vehículos aparecen exclusivamente en celdas ocupadas.

Hasta ocho posiciones se muestran placa y banderas independientes; por encima
se usan marcadores compactos, tooltip, nombre accesible y selección con detalle
textual. La vista física complementaria conserva siempre placa, índice, posición
lógica, turno y todas las banderas. `TablaFifo` se reutiliza con identificador
distinto para separar orden lógico de distribución física, sin otro motor.

`ControlCapacidad` presenta constantes de rango/recomendación y convierte el texto
a entero. El servicio valida el rango mediante `reiniciar(int)`. La coordinación
de DockFlowApplication solicita confirmación y no toca el simulador. El reinicio
completo preexistente en Historial se rotula ahora «Reiniciar sesión» para no
confundirlo con el reinicio independiente del patio.

Clases: `circle-cell`, `circle-occupied`, `circle-free`, `circle-front`,
`circle-found`, `circle-compact`, `circle-index`, `circle-plate`, `circle-flags`,
`circle-center`, `circle-legend`; pseudoclase `selected` para selección de posición.
La selección conserva sólo un índice visual, nunca un estado de negocio paralelo.

## Continuación M11

ControladorSimulacion conserva un único Timeline de sesión. VistaSimulacion,
VistaTurnosAtencion y VistaHistorialReporte se integran en AppShell sin recrear el
servicio. TablaAtendidos muestra copias del reporte, sin lógica de negocio.
ComponentesOperacion reúne tarjetas, columnas y composición adaptable.
Detalles, controles y evidencias: [aceptación M11](../planning/ACEPTACION_GRAFICA_M11.md).

## Componentes compartidos M12

- VistaConfiguracion: capacidad/semilla, ritmo/sesión y administración de reinicios;
  pares en GridPane desde 1000 px disponibles y apilado por debajo.
- ControlCapacidad: borrador StringProperty compartido; capacidad aplicada
  ReadOnlyIntegerProperty. Dos instancias visuales, una sola sesión y operación.
- ControlSemilla: borrador común del controlador, etiqueta aplicada, conversión
  Long.parseLong y mensajes locales. IDs sim-* y config-* conservan la sonda.
- ControlVelocidad: selector bidireccional de cinco intervalos; la igualdad en
  ControladorSimulacion evita reconfiguración recursiva del mismo Timeline.
- DialogosUI: CSS compartido, confirmación explícita y Cancelar predeterminado.
- ComponentesOperacion.detalleTabla: todas las columnas de la fila seleccionada
  en texto ajustable; no es una estructura de negocio ni fuente del historial.
- AppShell.mostrarAcerca: acceso lateral y desde Configuración a datos verificables.

Stage.getIcons carga los siete tamaños PNG de branding. El ICO se empaqueta como
recurso reservado para M15. Cada vista conserva sus controles al navegar; no se
registran listeners por navegación ni se crean motores adicionales.

### Corrección de ilustraciones y navegación M12

AppShell elimina los clips de ambas ilustraciones compartidas. header-ilustracion
usa caja 220×90/140 según ancho, sidebar-ilustracion hasta 224×142 con márgenes
12 px y altura adaptable. Ambos usan el mismo Image cacheado, preserveRatio y
viewport null. No cambian los PNG. Foco punteado interior distingue navegación
por teclado de selección activa. El manifiesto registra las cajas de presentación.

### Encabezados compartidos de tablas M12

EncabezadoTabla aplica iconografía a TablaFifo y a las columnas creadas por
ComponentesOperacion: Registro, Arreglo, Turnos, Atendidos y Eventos. Reutiliza
license-plate, carrier-id, cargo-pallet, arrival-time y loading-dock a 18×18 px
con preserveRatio. Turno/orden/intento usan lista numerada vectorial JavaFX;
evento, código, resultado, mensaje e índice usan trazos nativos verde azulado.
No se crean PNG ni se repiten ilustraciones en las celdas.

Se conserva texto contractual completo en TableColumn y en la etiqueta accesible,
con separación 5 px y ajuste de línea. Si no caben icono y título, se oculta sólo
el icono. No cambia la altura del encabezado, el ancho de columnas, sus datos,
orden ni selección. Fondo verde suave, separadores y primera fila FIFO se conservan.
