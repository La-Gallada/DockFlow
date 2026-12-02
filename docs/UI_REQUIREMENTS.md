# Requisitos gráficos y aceptación de E2

Fuentes: documento académico `03_Cola_Circular_Centro_Distribucion.docx` §§2–7/10,
[contrato v1.0](CONTRATO_INTEGRACION.md) §§4/5/7/9 y [roadmap](planning/ROADMAP.md).
La interfaz es obligatoria. Esta matriz es una especificación, no evidencia de UI
implementada. E2 decide la identidad visual, distribución y uso opcional de FXML.

D=obligación docente; C=decisión contractual aprobada; R=roadmap; S=sugerencia.
Los criterios siguientes deben registrarse esperado/obtenido con evidencia real
al ejecutar M09–M12. Estado actual de aceptación gráfica: PENDIENTE.

| Elemento | Fuente / RF | API y milestone | Criterio verificable |
|---|---|---|---|
| Encabezado ejecutivo | D §5/10 | M09 | Nombre/contexto y aviso de simulación académica; no afirma controlar equipos físicos, acceso o seguridad |
| Indicadores | D §5, RF-04 | EstadoPatio; M09 | Capacidad, cantidad, libres, frente/fin y total atendidos coinciden con snapshot |
| Formulario | D §5, RF-01; C §4.1 | registrarVehiculo; M09 | Cinco campos; errores juntos junto a campos, un error/campo; conservar entrada al rechazar |
| Encolar | RF-02; C precedencia | Resultado; M09 | Lleno rechaza sin movimiento; duplicado prevalece a lleno y datos inválidos a ambos |
| Tabla de espera | D §5, RF-01/03 | ordenFifo; M09 | Cinco campos y turno base1; próxima atención primero; tabla deriva del backend |
| Atención y consulta | RF-03 | llamarSiguiente/consultarFrente; M09 | Retirar libera espacio, consulta no muta; vacío muestra mensaje claro |
| Búsqueda y resaltado | D §5; C §9 | buscarPorPlaca; M10 | Normalización backend; éxito resalta índice físico y muestra turno lógico+1; ausencia no conserva un resaltado engañoso |
| Arreglo físico | D §5, RF-04 | celdas; M10 | Todas las c celdas visibles con índice0..c-1; espacios libres distinguibles; no dibujar desplazamientos inexistentes |
| Vista FIFO | C §5/9 | ordenFifo; M10 | Orden de atención separado del orden físico; tras circular [D,B,C] físico muestra [B,C,D] FIFO |
| Índices simultáneos | RF-04; C §5 | banderas de celda; M10 | FRENTE/FIN/ÚLTIMO pueden coexistir; FIN rotulado siguiente inserción; capacidad1 llena muestra tres etiquetas |
| Lleno/vacío | D §5; C §5 | llena/vacia; M10 | Texto además de color; frente==fin no basta; vacío no muestra ÚLTIMO; FRENTE puede señalar celda libre |
| Simulación | RF-05; R M11 | SimuladorPatio | Inicio/pausa, manual/aleatorio y velocidad; un tick=un intento; mostrar candidato rechazado sin movimiento ficticio |
| Agotamiento | C §7; M08-03 | EventoSimulacion; M11 | LLEGADA/NO_ENCONTRADO y candidato null explicados; permitir salidas y reinicio explícito |
| Carga de datos | C §6; R M11 | cargarDatosDemostracion | Muestra cantidad incorporada o rechazo; carga previa seguida de duplicados esperada; no reinicia cursor |
| Historial | C RF-06; R M11 | generarReporte.registros | Orden cronológico, cinco campos, índice liberado histórico; reingresos visibles como atenciones distintas |
| Reporte | RF-06 | textoPlano; M11 | Vacío legible; texto determinista/escapes conservados, sin reconstrucción mediante toString; advertir U+2028/U+2029 |
| Reinicio confirmado | RF-06, D §5 | reiniciar; M11 | Cancelación no invoca backend; capacidad inválida conserva todo; válido vacía historia/cola; reinicio semilla separado |
| Mensajes y actualización | D §5; C §9 | Resultado.estado; M09–M12 | Refrescar todos los paneles desde el mismo snapshot inmediatamente, también tras rechazos; usar código, no parsear mensaje |
| Accesibilidad | D §2, R M12 | controles E2 | Operable por teclado, foco visible, etiquetas comprensibles, texto además de color, contraste y tamaño legibles; probar con usuario |

## Sugerencias que no fijan identidad visual

S: distribución en paneles, paleta, iconografía, animaciones breves y tamaño de ventana
son decisiones de E2. No se exige un diseño generado por E1. Evitar que animaciones
impidan observar la circularidad o retrasen la representación del estado real.
La política de pausa recomendada está en [guía](UI_INTEGRATION_GUIDE.md); no cambia
el contrato. JavaFX/Swing era opción académica; JavaFX21 es la decisión técnica del equipo.

## Ejecución por milestone

- M09: encabezado, indicadores, formulario, tabla, encolar/atender/consultar.
- M10: arreglo físico/FIFO, búsqueda, banderas simultáneas y capacidades1/3/20.
- M11: simulación, carga, historial/reporte, confirmaciones y reinicios independientes.
- M12: revisión completa RF-01..06 y §5, accesibilidad y registro manual real.

Cada milestone exige autorización; este documento no inicia ninguno. M08 requiere
primero una vista mínima hecha por E2 y aceptación registrada en
[TRASPASO_BACKEND](planning/TRASPASO_BACKEND.md). No sustituir esa evidencia por CI.
