# M06 — Brief de servicios y validaciones (preparación, NO iniciado)

Depende de M04 cerrado/aprobado y M05 integrado, además de autorización explícita.
Fuente contractual: [candidato v1.0](../CONTRATO_INTEGRACION.md); todavía no vinculante.
No implementar este brief durante M04.

## Diseño a materializar después de aprobación

- Adaptar GestorPatioLogistico para implementar PatioLogisticoService, sin otra
  capa/fábrica. Constructor int 1..20, interfaz recomienda 8; un solo hilo.
- Retirar sobrecarga pública registrarVehiculo(Vehiculo) para evitar ambigüedad
  de null; adaptar consola a SolicitudRegistro y resultados. Retirar acceso público
  al motor desde la API; UI sólo consume la interfaz. Preservar autoría/comentarios.
- Mantener Vehiculo original byte-idéntico respecto a M03. Validar y normalizar
  antes de construirlo, Locale.ROOT y ASCII de placa/muelle; reglas §4.1 completas.
- Implementar un validador interno por campos, sin dependencia JavaFX. Solicitud
  null retorna DATOS_INVALIDOS/errores vacíos. Recoger errores de todos los campos,
  uno por campo y orden estable. Después duplicado en espera, después lleno.
- Registro atómico: ninguna condición de negocio no OK modifica patio/historial.
  Permitir reingreso después de atención. No confundir igualdad por placa con
  equivalencia completa de datos.
- Atender retira frente y registra orden base1 e índice liberado. Historial manual
  independiente, capacidad inicial16, duplicación al crecer; sin colecciones
  prohibidas. Aceptación académica R-12 sigue siendo condición humana pendiente.
- Consultar y buscar no mutan. Búsqueda sólo espera; error de formato PLACA,
  NO_ENCONTRADO si válida ausente; ResultadoBusqueda físico/lógico según M05.
- Reiniciar válido prepara nueva cola e historial antes de sustituir referencias;
  inválido no descarta nada. UI confirma; servicio no pregunta ni toca simulador.
- Estado completo O(c), copias defensivas y sin historial completo en snapshot.
  Reporte O(h), formato exacto §4 y comparación de todos los campos.

## Dependencia de carga masiva con M07

El roadmap sitúa DatosDemostracion y su dataset productivo en M07, pero el contrato
incluye cargarDatosDemostracion en la interfaz del servicio. Esto no autoriza un
stub ni devolver 0/null para simular éxito en M06. Se propone preparar y probar
el algoritmo de selección/carga en M06 con fixtures de prueba y completar la
conexión al dataset fijo en M07. **Esta división de entrega requiere aprobación
expresa al cerrar M04**, porque el criterio general M06 pide todas las operaciones.
Alternativa que debe decidir el director: autorizar únicamente la materialización
del dataset fijo en M06, dejando simulación y pruebas integrales en M07.
No adelantar esa decisión ni declarar M06 completo mientras quede sin resolver.

En cualquiera de las secuencias aprobadas, el comportamiento final es único:
dataset de 15 filas §6, recorrido desde0 en cada llamada, omitir duplicados actuales,
llenar libres; llena inicialmente→COLA_LLENA; cero candidatos por duplicados→
PLACA_DUPLICADA; k>0→OK/Integer k. Preparar selección antes de encolar, snapshot
único al terminar. Costo O(d·n+d+c), sin modificar cursor/semilla del simulador.

## Pruebas obligatorias futuras

| Grupo | Casos exigidos |
|---|---|
| Entrada | null; todos campos inválidos; longitud mínima/máxima y fuera; errores ordenados; sin duplicar ErrorCampo |
| Formatos | 23:59, 24:00, 12:60, 8:05; ASCII/no ASCII; trim; Locale turco; M-00/M-99; control y Unicode mal formado |
| Concurrencia de condiciones | llena+duplicado→PLACA_DUPLICADA; llena+inválido→DATOS_INVALIDOS |
| Códigos | Todos los códigos y rutas de §4, incluidos reporte vacío y Resultado<Void> OK/null |
| Atomicidad | Capturar estado y reporte antes/después de cada no OK; comparar campos completos de Vehiculo, índices/banderas/arreglos/historial/texto |
| Duplicados/reingreso | Rechazar en espera; aceptar tras atención, historial conserva ambas atenciones |
| Reset | 0/21 inválidos conservan todo; 1/20 válidos, misma capacidad también vacía historial |
| Copias | Mutar arreglos de entrada/salida no altera DTO ni servicio; rechazar subclases mutables de Vehiculo según contrato |
| Historial | >16 atenciones con ciclos para provocar crecimiento; orden y campos preservados |
| Carga | Fixtures: llena, parcialmente llena, todos duplicados con espacio, carga repetida, reingreso, número incorporado y ausencia de cambios al fallar |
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
No fusionar sin autorización. No implementar simulador/Timeline/dataset productivo
sin resolver la decisión anterior; no GUI, releases ni inicio de M07 automático.
