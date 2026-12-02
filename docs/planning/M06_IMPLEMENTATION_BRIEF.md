# M06 — Brief de servicios y validaciones (ejecución autorizada)

Depende de M04 cerrado/aprobado y M05 integrado, además de autorización explícita.
Fuente vinculante: [contrato v1.0 congelado](../CONTRATO_INTEGRACION.md), etiqueta contrato-v1.0.
M05 integrado y autorización expresa recibida. No iniciar M07.

## Diseño aprobado para M06

- Adaptar GestorPatioLogistico para implementar PatioLogisticoService, sin otra
  capa/fábrica. Constructor int 1..20, interfaz recomienda 8; un solo hilo.
- Retirar sobrecarga pública registrarVehiculo(Vehiculo) para evitar ambigüedad
  de null; adaptar consola a SolicitudRegistro y resultados. Retirar acceso público
  al motor desde la API; UI sólo consume la interfaz. Preservar autoría/comentarios.
- Mantener Vehiculo original sin cambios adicionales respecto al final autorizado en M04-HF01. Validar y normalizar
  antes de construirlo, Locale.ROOT y ASCII de placa/muelle; reglas §4.1 completas.
- Implementar un validador interno por campos, sin dependencia JavaFX. Solicitud
  null retorna DATOS_INVALIDOS/errores vacíos. Recoger errores de todos los campos,
  uno por campo y orden estable. Después duplicado en espera, después lleno.
- Registro atómico: ninguna condición de negocio no OK modifica patio/historial.
  Permitir reingreso después de atención. No confundir igualdad por placa con
  equivalencia completa de datos.
- Atender retira frente y registra orden base1 e índice liberado. Historial RegistroAtencion[] manual
  independiente, capacidad inicial16, duplicación al crecer; sin colecciones
  prohibidas. Aceptación académica R-12 sigue siendo condición humana pendiente.
- Consultar y buscar no mutan. Búsqueda sólo espera; error de formato PLACA,
  NO_ENCONTRADO si válida ausente; ResultadoBusqueda físico/lógico según M05.
- Reiniciar válido prepara nueva cola e historial antes de sustituir referencias;
  inválido no descarta nada. UI confirma; servicio no pregunta ni toca simulador.
- Estado completo O(c), copias defensivas y sin historial completo en snapshot.
  Reporte O(h), formato exacto §4 y comparación de todos los campos.

## DT-40 resuelta por autorización M04-HF01

M06 implementa las ocho operaciones completas, validaciones, historial, reporte,
carga y el dataset productivo único de quince filas: DatosDemostracion y
DatosDemostracionTest. M07 sólo lo consume para simulador/consola/pruebas integrales.
No datasets duplicados, fixtures sustitutivos ni stubs. No se implementan en HF01.
Carga: seleccionar contra ocupación inicial n₀ sin mutar; después insertar k.
Costo O(d·ℓ+d·n₀+d+k+c), con k≤min(d,c−n₀). Validar dataset con el validador real.
## Pruebas obligatorias de M06

| Grupo | Casos exigidos |
|---|---|
| Entrada | null; todos campos inválidos; longitud mínima/máxima y fuera; errores ordenados; sin duplicar ErrorCampo |
| Formatos | 23:59, 24:00, 12:60, 8:05; ASCII/no ASCII; trim; Locale turco; M-00/M-99; control y Unicode mal formado |
| Concurrencia de condiciones | llena+duplicado→PLACA_DUPLICADA; llena+inválido→DATOS_INVALIDOS |
| Códigos | Todos los códigos y rutas de §4, incluidos reporte vacío y Resultado<Void> OK/null |
| Atomicidad | Capturar estado y reporte antes/después de cada no OK; comparar campos completos de Vehiculo, índices/banderas/arreglos/historial/texto |
| Duplicados/reingreso | Rechazar en espera; aceptar tras atención, historial conserva ambas atenciones |
| Reset | 0/21 inválidos conservan todo; 1/20 válidos, misma capacidad también vacía historial |
| Copias | Mutar arreglos de entrada/salida no altera DTO ni servicio; Vehiculo final; snapshots por campos completos |
| Historial | >16 atenciones con ciclos para provocar crecimiento; orden y campos preservados |
| Carga | Dataset productivo: llena, parcialmente llena, todos duplicados con espacio, carga repetida, reingreso, número incorporado y ausencia de cambios al fallar |
| Snapshot | Resultado.estado coincide por contenido con obtenerEstado; no usar equals de records/arrays como oráculo |

Pruebas de DTO del cierre M04 deben existir antes de comenzar M06. Añadir
PatioLogisticoServiceTest, ValidadorVehiculoTest, HistorialAtencionesTest según
roadmap. Seis pruebas originales continúan pasando. No usar cambios en expectativas
para encubrir defectos; registrar cualquier discrepancia.

## Validación, publicación y exclusiones

Core independiente y reactor con wrapper clean verify; dependency:tree sin JavaFX
en core; CI Windows/Linux; demo adaptada; clon limpio cuando sea posible; privacidad
y original-import intacta. Separar commits de validación, servicio, pruebas y docs.
Actualizar matriz/estado/riesgos, publicar sólo la rama autorizada y abrir PR.
No fusionar sin autorización. No implementar simulador/Timeline; no GUI, releases ni inicio de M07 automático.

## Aceptación adicional de auditoría

- AUD-01/02/17: aplicar literalmente precedencia cruda del contrato §4.1 a cinco
  campos. Casos null/vacío/espacios ASCII, em-space, NBSP, tab, C0/C1/DEL, FORMAT
  U+202E y sustitutos aislados. Controles tienen prioridad sobre blank/longitud/formato.
- AUD-11: retirar o hacer privada toda API pública heredada fuera del contrato:
  registrarVehiculo(Vehiculo), getColaEspera, llamarSiguienteVehiculo,
  verProximoVehiculo, reiniciarSimulacion, generarReporteAtendidos,
  getTotalAtendidos y ResultadoOperacion. Adaptar ambas consolas. Prueba de reflexión
  de métodos públicos propios (excluir Object): sólo las ocho operaciones contractuales.
- Historial RegistroAtencion[], guardando índice liberado y orden antes de avanzar.
- AUD-16: consola usa SolicitudRegistro y normalización Locale.ROOT en servicio;
  probar en locale turco con restauración de locale tras test.
- AUD-13: conservar arreglo auxiliar manual; consultar docente, sin asumir aprobación.
- Añadir DatosDemostracionTest y pruebas reales de carga; fixtures inválidos separados.


## Resultado de implementación

Ocho operaciones y dataset implementados; 401 ejecuciones JUnit locales PASS,
200 previas y201 nuevas. Detalle reproducible en M06_EVIDENCIAS.md.
M06 pendiente de revisión/integración; M07 no iniciado.
