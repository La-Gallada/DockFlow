# DockFlow · Continuidad visual Premium

PREMIUM-00 aprobado; implementación posterior por autorización de fase. La marca,
paleta, formularios y comportamiento originales pertenecen al trabajo de Val.
Los seis mockups V07 fueron revisados individualmente como referencias visuales.
No se incorporan como fondos, capturas reales ni especificación de datos.

## Pantallas y contrato

| Pantalla / referencia | Distribución aprobada | Reutilización y recursos | Operación / aceptación |
|---|---|---|---|
| 01 Registro y espera | Encabezado ilustrado, KPI, formulario y estado, FIFO inferior | card, field, primary-button; registro, camión lateral y4 KPI | registrarVehiculo/obtenerEstado;5 textos crudos, errores íntegros, entrada conservada en rechazo |
| 02 Arreglo circular | Métricas e índices, círculo, búsqueda/atención, detalle lineal | physical-cell*, inline-status; carretera, almacén y camión cenital | EstadoPatio/CeldaArreglo, buscarPorPlaca, consultarFrente, llamarSiguiente; capacidades1/3/8/20 legibles |
| 03 Simulación | Controles manuales/automáticos, semilla/velocidad, eventos y snapshot | secondary-button, simulation-status; llegada/salida, play/pause/random | pasoLlegada/pasoSalida/pasoAleatorio; un tick=un intento, candidato/código reales, pausa explícita |
| 04 Historial y reportes | Tabla estructurada y texto contractual, copiar | vehicle-table, report-area; reutilizar iconos existentes | generarReporte().registros()/textoPlano(); orden, placa, transportista, mercancía, llegada, muelle, índice liberado |
| 05 Turnos y atención | Próximo vehículo, acción, FIFO, índices, últimas atenciones | card, vehicle-table; camión/muelle existentes | consultarFrente/llamarSiguiente; no inventar estado «en atención» ni tiempos |
| 06 Configuración | Capacidad actual/selector1–20, semilla, reinicios diferenciados | field, secondary-button, danger-button, confirmación | reiniciar(int), reiniciarSemilla(long); cancelar preserva, semilla no vacía patio, patio no cambia semilla |

## Navegación

Sidebar único con seis destinos operativos; icono blanco y texto nativo, selección
persistente y foco visible. Configuración es una ruta; Información es un diálogo.
Encabezado cambia con la ruta. Aviso permanente «Simulación académica».
Al introducir esta navegación en M09 se retiran las pestañas equivalentes para
evitar dos selecciones activas diferentes. No crear rutas ficticias durante HF01.

## Reglas académicas que prevalecen sobre la referencia

FRENTE es próxima extracción; FIN siguiente inserción; ÚLTIMO última posición
lógica ocupada. Los tres pueden coincidir. Frente==fin no distingue lleno/vacío:
usar cantidad/capacidad y banderas del snapshot. Índices físicos y posiciones
lógicas se rotulan por separado; extraer no mueve físicamente otros vehículos.
La carretera es decorativa: posiciones dinámicas, no8 lugares dibujados fijos.
Capacidad20 combina círculo compacto y detalle lineal con etiquetas completas.

Dataset15 candidatos, no1200 vehículos. No tiempos medios, fechas de atención,
porcentaje de liberación ni métricas ausentes del backend. Ilustraciones de
ocupación/velocidad no son mediciones. No listas cerradas de transportistas o
mercancías. No segundo RNG. Timeline se pausa ante COLA_LLENA, COLA_VACIA y
llegada con dataset agotado; reanudación explícita y cierre lo detiene.

## UI-AUD01 y alcance

| Hallazgo | Tipo | Tratamiento |
|---|---|---|
| UI-01 resultado/resaltado obsoleto | Defecto funcional | HF01 invalida ambos sólo tras mutación exitosa; preserva ante rechazo |
| UI-02 resultado encerrado en Registro | Defecto funcional/visual | HF01 zona global persistente y envolvente, contexto/código/mensaje/éxito |
| UI-03 evidencia/integración | Proceso | Evidencia nueva separada, PR y CI; aceptación E2 pendiente |
| UI-04 indicadores incompletos/placeholders | Requisito pendiente | M09–M10 capacidad, lleno/vacío e índices; sin métricas inventadas |
| UI-05 contraste/foco | Accesibilidad | HF01 acciones y mensajes; revisión completa M12 |
| UI-06 CSS/recortes/desplazamiento | Visual/funcional localizado | HF01 quita letter-spacing no soportado, foco inicial, envoltura y apilado |

Las cifras de pruebas históricas de Claude son evidencia externa, no pruebas
nuevas de Astra ni aceptación humana. El reporte privado no se publica.

## Criterios visuales de aceptación

Comparar capturas reales del mismo commit con cada referencia: composición,
jerarquía, verde/crema/terracota, tarjetas y uso moderado de ilustraciones.
La coincidencia no exige copiar datos ficticios ni posiciones que contradigan
el contrato. Verificar estados vacío/lleno/error/selección, hover/pressed/foco,
Tab/Enter/Escape y confirmaciones; texto normal objetivo4.5:1, sin recortes de
mensajes. Inspeccionar tamaños900×620,1120×720,1366×768,1920×1080.

Cada fase entrega capturas con datos ficticios, SHA-256, código ejecutado,
acciones, resultado esperado/observado y limitaciones. Los mockups no cuentan
como evidencia. No cerrar milestones sin aceptación del director y responsables.

## Desviaciones deliberadas de V07 en M09

Se conserva la composición de encabezado logístico, cuatro KPI, formulario junto
al resumen y FIFO inferior. Se usa la ilustración de almacén disponible, de menor
tamaño, sin convertir el mockup en fondo ni añadir otra imagen. El camión del
resumen funciona como acento, sin carretera decorativa que anticipe M10.

La navegación lateral reemplaza las pestañas de la referencia por solicitud del
director. Los campos son libres, no combos ficticios. No se imita el mensaje
«Datos válidos» previo al servicio. LLENA/VACÍA aparecen como dos booleanos reales
coherentes, no como badges contradictorios asignados a cada índice. Consulta del
frente muestra el vehículo contractual sin extraerlo. La tabla sólo permite FIFO.

Ventanas pequeñas priorizan texto: ocultan ilustraciones, apilan tarjetas y
permiten desplazamiento vertical. El estado global siempre queda fuera del
ScrollPane. No se copian gradientes, brillos ni la barra de título ficticia; la
decoración de ventana pertenece al sistema operativo. Aceptación visual final
del director pendiente: las capturas reales permiten evaluar estas diferencias.

## Excepción visual autorizada M09-VP01

VP01 autoriza degradados discretos para profundidad lateral, selección y botones;
esto sustituye la exclusión general de gradientes del párrafo anterior. No introduce
brillos intensos ni una paleta distinta. Mantiene la autoría original de Val.

La comparación con V07 recupera protagonismo gráfico de KPI y campos, botón
terracota con camión blanco y flecha, profundidad de tarjetas y señalización del
primer vehículo. Los encuadres usan ilustraciones independientes originales;
ningún mockup se incorpora como fondo o recurso de ejecución.

Desviaciones deliberadas: navegación única, estado local veraz, sin validación
anticipada ni catálogos restrictivos. En1366×768 el botón comparte la última fila
del formulario para dejar visible una primera fila FIFO completa. En tarjetas
amplias conserva el ancho completo de la referencia. Consulta detallada y errores
pueden requerir desplazamiento; no se ocultan para imitar una captura. La
ilustración inferior desaparece en ventanas bajas antes de recortar navegación.

## M10 frente al mockup circular

Se conserva el shell aprobado, KPI compartidos, barra de acciones, circuito como
protagonista y leyenda lateral. La composición apila leyenda/capacidad por debajo
de1000 px de contenido. El lienzo mantiene580 px de altura para no volver ilegibles
sus índices; en ventanas bajas se desplaza verticalmente.

Se corrigen las contradicciones de la referencia: FIN es siguiente inserción,
ÚLTIMO es la última posición lógica ocupada, y los vehículos restantes no avanzan
físicamente al atender. Las coordenadas pertenecen a las posiciones del arreglo.
La carretera top-down y el almacén individuales difieren de la ilustración del
mockup, pero se usan sin deformación ni arte generado. No se incorpora la escena
con camiones fijos ni se duplica navegación mediante pestañas.

Las celdas completas usan120×128 px (capacidad1:160 px de alto para tres banderas).
Las compactas usan42×54 px sin sombra para evitar invasión entre marcadores.
El índice tiene15 px, placa13 px y banderas11 px; su texto completo permanece en
detalle físico, tooltip y nombre accesible. Las banderas de capacidad1 se comprueban
también en el texto realmente renderizado, no sólo en los datos del control.

## M11 — operación

Las referencias 03/04/05 de V07 se reconstruyen con controles reales y la familia
visual M09/M10. Se conservan sidebar, encabezado, KPI y mensajes globales.
Simulación usa cinco derivados seleccionados; Turnos reutiliza el camión lateral;
Historial prioriza tabla y texto contractual. No se incorporan métricas ni etapas
ficticias de los mockups. La configuración definitiva permanece en M12.
Véase [comparación y límites M11](../planning/ACEPTACION_GRAFICA_M11.md).

## Continuidad M12

Las seis rutas son funcionales. Configuración interpreta el mockup 06 con tarjetas
claras y jerarquía compartida: sólo preferencias con efecto real y confirmaciones
obligatorias. Se descartan rango ilustrativo 4–100, tema decorativo e interruptores
para omitir confirmaciones. Contrato: capacidad 1–20; recomendada 8.

Registro, Arreglo, Simulación, Turnos e Historial conservan sus composiciones
aprobadas. La mejora transversal es foco/diálogos y detalle completo de filas largas.
El isotipo de aplicación deriva de la marca geométrica existente y conserva la
paleta de Val. No se reemplazó su identidad ni se eliminaron sus contribuciones.

Las capturas M12 son privadas; revisión humana y riesgos docentes siguen pendientes.
Ver ACEPTACION_GRAFICA_M12 y M14_AUDIT_BRIEF; su preparación no ejecuta M14.

La revisión adicional del director elimina el recorte vertical del header y lateral
del sidebar. Se muestra el derivado completo sin alterar originales V07. La altura
compacta del header conserva la primera fila FIFO visible a 1366×768. El foco
punteado interior sustituye el borde blanco continuo que confundía selección.
El paquete privado conserva las 24 combinaciones antes y después del ajuste.

El refinamiento de tablas reutiliza los cinco iconos de campos de V07 y trazos
JavaFX para funciones sin asset equivalente. No aumenta el número ni peso de PNG.
La familia visual se aplica mediante EncabezadoTabla, sin ordenar las filas ni
cambiar el historial o la bitácora. Los iconos se omiten cuando la columna no tiene
ancho suficiente para conservar el título legible.

La textura permanente del sidebar es un adjunto posterior autorizado por el
 director, separado de V07. Se conserva sin pérdida y con encuadre cover. Este
 refinamiento no reemplaza la marca ni cambia navegación: aporta profundidad
 incluso en ventanas donde se oculta la ilustración inferior.
