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
