# Matriz de trazabilidad

Estados: **CUMPLE** · **CUMPLE PARCIALMENTE** · **NO CUMPLE** · **NO VERIFICADO**.
Estado ejecutable M03; cobertura contractual candidata M04 (2026-12-02). Las referencias de línea heredadas de M00 describen el original; la ubicación actual está en docs/ARCHITECTURE.md. Contrato M04 aprobado por confirmación conjunta; no equivale a servicio implementado.

## 1. Requisitos funcionales (tabla histórica; estado vigente en §11)

| ID | Requisito oficial | Evidencia actual | Estado actual | Brecha | Milestone | Contrato | Prueba prevista |
|---|---|---|---|---|---|---|---|
| RF-01 | Registrar placa ficticia, transportista, mercancía, hora de llegada y muelle | `Vehiculo.java:18-25` | CUMPLE PARCIALMENTE | sin validación de formato; sin formulario gráfico | M06, M09 | `registrarVehiculo`, `ErrorCampo` | `ValidadorVehiculoTest`, checklist M09 |
| RF-02 | Encolar en arreglo circular de capacidad N; rechazar si está lleno | `ColaCircularVehiculos.java:56-67`; CP-01 PASS (JUnit M03) | CUMPLE | casos límite M05 PASS | M03, M05 | `COLA_LLENA` | `ColaCircularVehiculosTest` |
| RF-03 | Llamar siguiente y liberar espacio; FIFO | `:73-82`; CP-03 PASS (JUnit M03) | CUMPLE | casos límite M05 PASS | M03, M05 | `llamarSiguiente` | `ColaCircularVehiculosTest` |
| RF-04 | Mostrar visualmente frente, fin, ocupación y libres | consola `CentroDistribucionColaCircular.java:103` | NO CUMPLE | no hay interfaz | M10 | `EstadoPatio`, `CeldaArreglo` | checklist M10 |
| RF-05 | Simular llegadas y salidas (reutilización circular) | opción 6 de consola, fija | CUMPLE PARCIALMENTE | no interactiva ni visual | M07, M11 | `SimuladorPatio` | `SimuladorPatioTest`, checklist M11 |
| RF-06 | Reiniciar con confirmación; reporte de atendidos | `:117`; `GestorPatioLogistico.java:64` | CUMPLE PARCIALMENTE | sin confirmación | M06, M11 | `reiniciar`, `generarReporte` | `PatioLogisticoServiceTest`, checklist M11 |

## 2. Requisitos algorítmicos

| ID | Requisito oficial | Evidencia actual | Estado actual | Brecha | Milestone | Prueba prevista |
|---|---|---|---|---|---|---|
| ALG-01 | Arreglo fijo de objetos `Vehiculo` | `:7`, `:18` | CUMPLE | — | M05 | invariante I5 |
| ALG-02 | Índices `frente`, `fin` y contador `cantidad` | `:9-11` | CUMPLE | JavaDoc y pruebas M05 PASS | M05 | invariantes I1–I3 |
| ALG-03 | Operaciones `encolar`, `desencolar`, `consultarFrente`, `estaLlena`, `estaVacia` | presentes | CUMPLE | — | M05 | pruebas por operación |
| ALG-04 | Actualización modular; sin desplazamiento | `:64`, `:79` | CUMPLE | — | M05 | múltiples vueltas |
| ALG-05 | Sin colecciones prohibidas como motor | sólo `Scanner`, `Objects`, `java.time` | CUMPLE | historial auxiliar en zona gris (R-12) | M05, M06 | verificación estática en CI |
| ALG-06 | Justificar invariantes, operaciones y complejidad | JavaDoc y M05_EVIDENCIAS.md | CUMPLE | documento académico final en M13 | M05, M13 | revisión documental |

## 3. Requisitos de interfaz (§5 del documento)

| ID | Requisito | Estado actual | Milestone |
|---|---|---|---|
| UI-01 | Panel ejecutivo con encabezado | NO CUMPLE | M09 |
| UI-02 | Indicadores operativos | NO CUMPLE | M09 |
| UI-03 | Formulario validado | NO CUMPLE | M09 |
| UI-04 | Tabla o vista de elementos | NO CUMPLE | M09 |
| UI-05 | Búsqueda | NO CUMPLE | M10 |
| UI-06 | Controles de operaciones | NO CUMPLE | M09 |
| UI-07 | Panel de visualización de la estructura | NO CUMPLE | M10 |
| UI-08 | Estados diferenciados con etiquetas | NO CUMPLE | M10 |
| UI-09 | Mensajes claros | NO CUMPLE | M09–M12 |
| UI-10 | Confirmación antes de acciones destructivas | NO CUMPLE | M11 |
| UI-11 | Reflejar inmediatamente cada cambio | NO CUMPLE | M09–M12 |

## 4. Datos y pruebas

| ID | Requisito | Evidencia actual | Estado actual | Milestone |
|---|---|---|---|---|
| DAT-01 | ≥ 12 registros ficticios, códigos únicos, estados diversos, casos límite | 15 filas diseñadas; dataset todavía no implementado | NO CUMPLE | M06 dataset; M07 integración |
| DAT-02 | Sin datos personales reales | registros ficticios | CUMPLE | M07 |
| CP-01 | Capacidad 3: A, B, C; cuarto rechazado | JUnit M03 PASS | CUMPLE | M03, M05 |
| CP-02 | Sale A; entra D en espacio reutilizado | JUnit M03 PASS | CUMPLE | M03, M05 |
| CP-03 | Salen B, C, D en orden | JUnit M03 PASS | CUMPLE | M03, M05 |
| CP-04 | Vaciar y volver a llenar sin desbordamiento | JUnit M03 PASS; demo original incompleta preservada | CUMPLE (motor) | M03, M05 |
| CP-X1 | Estructura vacía | arnés PASS | CUMPLE PARCIALMENTE | M05 |
| CP-X2 | Elemento inexistente | arnés PASS | CUMPLE PARCIALMENTE | M05, M06 |
| CP-X3 | Claves duplicadas | arnés PASS | CUMPLE PARCIALMENTE | M06 |
| CP-X4 | Coherencia de contadores y referencias tras operaciones consecutivas | arnés PASS | CUMPLE PARCIALMENTE | M05 |

## 5. Entregables y demostración

| ID | Requisito | Estado actual | Milestone |
|---|---|---|---|
| ENT-01 | Proyecto Java ejecutable organizado por modelo, estructura, servicio e interfaz | CUMPLE PARCIALMENTE (core organizado; UI sólo infraestructura) | M03, M09 |
| ENT-02 | Documento técnico 3–5 páginas | NO CUMPLE | M13 |
| ENT-03 | Capturas, evidencias y matriz esperado/obtenido | NO CUMPLE | M13 |
| ENT-04 | Video o demostración en vivo con reflexión | NO VERIFICADO | M15 |
| DEM-01 | Demostración de 5–8 minutos centrada en la estructura | NO VERIFICADO | M15 |
| PRO-01 | No afirmar control de equipos, accesos o seguridad real | CUMPLE (sin afirmaciones) | M09 (aviso visible) |
| TEC-01 | Java 17+ | CUMPLE (release 21 y Wrapper verificados) | M02, M03 |
| TEC-02 | JavaFX o Swing; interfaz obligatoria | NO CUMPLE | M09 |

## 6. Evidencia M03

Seis pruebas JUnit en dockflow-core: instanciación, encolar/desencolar y CP-01..04.
PASS antes y después de migrar; 0 fallos/errores/omitidas. Reactor y núcleo independiente
aprobados desde clon limpio. Core sin JavaFX; UI no implementada. Ver docs/BUILD.md.

## 7. Cobertura contractual M04 (documental, no aprobación funcional)

Matriz completa operación/DTO/control/éxito/error/aceptación visual:
[Contrato v1.0 §9](../CONTRATO_INTEGRACION.md#9-matriz-académica-y-criterios-de-aceptación-visual).

| ID | Propuesta de contrato | Evidencia de diseño | Implementación pendiente |
|---|---|---|---|
| RF-01 | registrarVehiculo(SolicitudRegistro), errores conjuntos ordenados | §3 y §4.1, formatos y nulos exactos | M06; formulario E2 M09 |
| RF-02 | registrarVehiculo y EstadoPatio | §4 precedencia; §5 lleno/vacío e invariantes | M05/M06 y UI |
| RF-03 | llamarSiguiente, consultarFrente, RegistroAtencion | FIFO, referencia liberada, historial y reingreso | M06; UI |
| RF-04 | obtenerEstado, buscarPorPlaca, CeldaArreglo, ResultadoBusqueda | §5 índices/turnos/etiquetas simultáneas; §9 indicadores/vistas | M05/M06; visualización E2 |
| RF-05 | SimuladorPatio, EventoSimulacion, TipoEvento | §7 cursor, semilla, rechazo, agotamiento y Timeline externo | M07; simulación visual E2 |
| RF-06 | reiniciar(int), Resultado<Void>, generarReporte | §4 atomicidad, confirmación UI, historial/texto | M06; confirmación/reporte E2 |

PASS documental: RF-01..06 tienen operación, tipos y criterio visual. No se modifica
el estado funcional de las tablas anteriores por esta propuesta. Dataset propuesto
15 registros válidos/únicos supera12; no se implementó ni demuestra por sí solo
estados diversos o cobertura de casos límite. Java21 y cero dependencia JavaFX en
core preservados. HF01: DTO y firmas materializados y probados; servicio/simulador NOT RUN, todavía sin implementar.

DT-40 resuelta en HF01: dataset productivo15 y DatosDemostracionTest en M06; M07 consume esa única definición. AUD-15: checklist M10 exige leyenda FRENTE libre en vacío. AUD-07: M07 prueba carga previa8 seguida de8 llegadas duplicadas con candidato visible.

## 8. Evidencia M05

CP-01..04: PASS, seis tests originales intactos. CP-X1 y CP-X4: CUMPLE en motor
con pruebas de límites y oráculo versionado (180000 operaciones); CP-X2: CUMPLE
en búsqueda del motor, servicio pendiente M06. CP-X3 sigue en M06.
ALG-01..06: PASS en alcance motor: arreglo manual, invariantes, FIFO, consultas,
complejidad y control AST de 20 fuentes productivas. RF-04/UI siguen pendientes.
200 ejecuciones JUnit, 0 fallos/errores/omitidas; detalle M05_EVIDENCIAS.md.

## 9. Cobertura funcional M06 (prevalece sobre estados históricos)

| Requisito | Backend implementado y verificado | Pendiente |
|---|---|---|
| RF-01 | Registro, normalización, validación conjunta ordenada, quince datos reales ficticios | Formulario E2 |
| RF-02 | Precedencia, lleno/vacío, duplicados sólo en espera, snapshots | Interfaz E2 |
| RF-03 | Atención FIFO, consulta, historial con índice liberado y reingreso | Interfaz E2 |
| RF-04 | Búsqueda física/lógica y EstadoPatio completo, copias defensivas | Vistas físicas/FIFO E2 |
| RF-05 | Dataset único disponible | Simulador M07 y Timeline/UI E2 |
| RF-06 | Reinicio atómico, historial manual y reporte exacto | Confirmación/presentación E2; aceptación docente historial |

CP-X2 búsqueda: PASS servicio y motor. CP-X3 validación: PASS, todas las ramas
contractuales relevantes probadas. CP-01..04 y200 pruebas anteriores intactas.
AUD-01/02/17 validación cruda/Unicode PASS; AUD-11 API única PASS; AUD-16 ROOT/EOF
PASS; AUD-13 arreglo auxiliar implementado y justificado, aceptación docente pendiente.
401 ejecuciones JUnit/0 fallos/0 errores/0 omisiones;201 nuevas de operaciones reales,
no sustituidas por pruebas de DTO. Evidencia y límites en M06_EVIDENCIAS.md.
No se declara satisfecha la presentación visual ni RF-05 completo.

## 10. Cobertura M07

RF-05 backend: PASS pasos de llegada/salida/aleatorio, semilla y agotamiento;
interfaz de simulación E2 pendiente. AUD-07 PASS carga8/ocho duplicados visibles,
patio sin cambios y cursor consumido. DT-36 implementada; DT-40 dataset único M06
reutilizado. RF-01..04/06 backend preservados por401 pruebas previas sin cambios.
ConsolaDemo ejecuta escenarios circulares e integrales, reporte15 y agotamiento;
GUI académica y traspaso E2 no declarados completos. Ver M07_EVIDENCIAS.md.

## 11. Estado vigente M08-B

Las tablas iniciales conservan la evolución histórica. Backend RF-01/02/03 y
operaciones de RF-04/05/06 implementados y probados; GUI RF-04/05 y confirmación
RF-06 pendientes E2. DAT-01 CUMPLE backend: quince filas válidas únicas, casos
límite en tests separados. CP-01..04/X1..X4 PASS en suites versionadas,429 ejecuciones.
Interfaz §5 todavía NO CUMPLE como producto; especificación verificable en
[UI_REQUIREMENTS](../UI_REQUIREMENTS.md), RF-01..06 con milestones M09–M12.
Criterios M08: 1–6 y 8 con evidencia técnica; 7 PASS tras M08-HF01 con doclint completo y -Werror sin advertencias; 9 notas preparadas para
revisión;10 aceptación E2 PENDIENTE. Ver TRASPASO_BACKEND.md para estados exactos.
No confundir la sonda temporal externa con interfaz productiva ni aceptación gráfica.

## 12. Estado documental M13 (prevalece sobre §11)

M12 integrado implementa las seis vistas y RF-01 a RF-06 con evidencia técnica.
La matriz vigente de implementación, esperado/obtenido, pruebas y límites está en
[docs/tecnico/MATRIZ_PRUEBAS](../tecnico/MATRIZ_PRUEBAS.md). M13 prepara documento
completo de cinco páginas y selección de capturas. No sustituye aceptación docente
ni humana: R-12/R-13 y créditos nominales siguen abiertos. No se declara M08 cerrado
ni M14/M15 ejecutados. Los estados anteriores se conservan como registro histórico.

## M14-HF01 — trazabilidad de correcciones

| Hallazgo | Implementación/evidencia | Estado de aceptación |
|---|---|---|
| M14-01 | CREDITOS.md, Acerca y DOCX/PDF privados con tres integrantes | Datos docentes y atribución detallada pendientes; no cierre académico |
| M14-02 | Constructor y main documentados; JavaDoc -protected de core/UI | Resultado local en AUDITORIA_FINAL; histórico M12 corregido a core |
| M14-03 | Preparación de ventana, pulsos, clic Robot y evento de foco, dos intentos máximo | Tres corridas completas registradas separadamente |
| M14-04 | Padding del botón enfocado compensado; contorno punteado preservado | Capturas antes/después en cuatro tamaños |
| M14-06 | tools/ui/README: 297 comprobaciones, reflexión y límites nativos | Documentación acorde a la sonda |
| M14-05/07/08 | Dígitos Unicode, círculo compacto y contienePlaca heredado | Observaciones aceptadas sin modificar motor/contrato |

Los RF y CP conservan su trazabilidad histórica M12. Las nuevas ejecuciones se
identifican en AUDITORIA_FINAL; no se reetiquetan las capturas antiguas. E1/E2 son
roles históricos, no una afirmación de que el equipo tenga sólo dos integrantes.
